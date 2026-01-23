package com.print_hello_world.lingrow_backend.service;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutionException;

import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.print_hello_world.lingrow_backend.config.secret.SecretProvider;
import com.print_hello_world.lingrow_backend.entity.firestore.User;
import com.print_hello_world.lingrow_backend.entity.gemini.Content;
import com.print_hello_world.lingrow_backend.entity.gemini.GeminiResponse;
import com.print_hello_world.lingrow_backend.entity.gemini.Part;
import com.print_hello_world.lingrow_backend.entity.gemini.SystemInstruction;
import com.print_hello_world.lingrow_backend.entity.gemini.TextRequest;
import com.print_hello_world.lingrow_backend.entity.revenuecat.Customer;
import com.print_hello_world.lingrow_backend.entity.revenuecat.Entitlement;
import com.print_hello_world.lingrow_backend.exception.DailyLimitExceededException;

@Service
public class GeminiService {
    private SecretProvider secretProvider;
    private RevenuecatService revenuecatService;
    private FirestoreService firestoreService;

    public GeminiService(SecretProvider secretProvider, RevenuecatService revenuecatService,
            FirestoreService firestoreService) {
        this.secretProvider = secretProvider;
        this.revenuecatService = revenuecatService;
        this.firestoreService = firestoreService;
    }

    public GeminiResponse generateText(String language, String level, List<String> words, String appUserId,
            String userId)
            throws URISyntaxException, IOException, InterruptedException, NullPointerException, ExecutionException {
        final Customer customer = revenuecatService.getCustomer(appUserId);

        final Date now = new Date();
        final LocalDate today = LocalDate.now();
        final Date startOfToday = Date.from(today.atStartOfDay(ZoneId.systemDefault()).toInstant());

        final Entitlement lingrowUnlimited = customer.getSubscriber().getEntitlements().get("Lingrow Unlimited");

        boolean isUnlimited = false;

        if (lingrowUnlimited != null) {
            Date expiresDate = lingrowUnlimited.getExpiresDate();
            Date grace = lingrowUnlimited.getGracePeriodExpiresDate();

            isUnlimited = (expiresDate == null || expiresDate.after(now)) ||
                    (grace != null && grace.after(now));
        }

        final User user = firestoreService.getUser(userId);
        Date lastResetDate = user.getLastResetDate();
        Integer usedToday = user.getUsedToday();

        boolean needsReset = (lastResetDate == null || lastResetDate.before(startOfToday));

        if (needsReset) {
            user.setUsedToday(0);
            user.setLastResetDate(now);
            firestoreService.saveUser(user);
            usedToday = 0;
        }

        if (!isUnlimited && usedToday != null && usedToday >= 1) {
            throw new DailyLimitExceededException();
        }

        TextRequest textRequest = new TextRequest();

        final Part instuctionPart = new Part();
        instuctionPart.setText("You are a " + language + " teacher");

        final SystemInstruction systemInstruction = new SystemInstruction();
        systemInstruction.setParts(List.of(instuctionPart));

        String contentText;
        if (!isUnlimited) {
            contentText = "Generate a 100 words story in " + language + "at level " + level + "+";
        } else {
            contentText = "Generate a story in " + language + "at level " + level + "+";
        }
        if (!words.isEmpty()) {
            final String wordsString = String.join(", ", words);
            contentText = contentText + " using these words: " + wordsString;
        }

        final Part contentPart = new Part();
        contentPart.setText(contentText);

        final Content content = new Content();
        content.setParts(List.of(contentPart));

        textRequest.setSystemInstruction(systemInstruction);
        textRequest.setContents(List.of(content));

        Gson gson = new Gson();
        final String jsonRequest = gson.toJson(textRequest);

        final String apiKey = secretProvider.getSecret("GEMINI_API_KEY");

        final HttpRequest postRequest = HttpRequest.newBuilder()
                .uri(new URI(
                        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"))
                .header("x-goog-api-key", apiKey)
                .POST(BodyPublishers.ofString(jsonRequest)).build();

        final HttpClient httpClient = HttpClient.newHttpClient();
        final HttpResponse<String> response = httpClient.send(postRequest, BodyHandlers.ofString());

        // Updates user limit counter
        if (!isUnlimited) {
            user.setUsedToday(user.getUsedToday() + 1);
            firestoreService.saveUser(user);
        }

        return gson.fromJson(response.body(), GeminiResponse.class);
    }
}
