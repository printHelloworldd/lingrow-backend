package com.print_hello_world.lingrow_backend.service;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;

import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.print_hello_world.lingrow_backend.config.secret.SecretProvider;
import com.print_hello_world.lingrow_backend.entity.revenuecat.Customer;

@Service
public class RevenuecatService {
    private SecretProvider secretProvider;

    public RevenuecatService(SecretProvider secretProvider) {
        this.secretProvider = secretProvider;
    }

    public Customer getCustomer(String appUserId) throws URISyntaxException, IOException, InterruptedException {
        final String apiKey = secretProvider.getSecret("REVENUECAT_API_KEY");

        Gson gson = new Gson();

        HttpRequest getRequest = HttpRequest.newBuilder()
                .uri(new URI("https://api.revenuecat.com/v1/subscribers/" + appUserId))
                .header("Authorization", "Bearer " + apiKey).GET().build();

        HttpClient httpClient = HttpClient.newHttpClient();
        HttpResponse<String> response = httpClient.send(getRequest, BodyHandlers.ofString());

        return gson.fromJson(response.body(), Customer.class);
    }
}
