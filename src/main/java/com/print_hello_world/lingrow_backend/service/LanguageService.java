package com.print_hello_world.lingrow_backend.service;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.List;

import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.print_hello_world.lingrow_backend.entity.language.Language;
import com.print_hello_world.lingrow_backend.entity.language.LanguageResponse;

@Service
public class LanguageService {
    public List<Language> getLanguages() throws URISyntaxException, InterruptedException, IOException {
        Gson gson = new Gson();

        HttpRequest getRequest = HttpRequest.newBuilder()
                .uri(new URI("http://languages-microservice:8081/api/v1/languages")).GET().build();

        HttpClient httpClient = HttpClient.newHttpClient();
        HttpResponse<String> response = httpClient.send(getRequest, BodyHandlers.ofString());

        LanguageResponse languagesResponse = gson.fromJson(response.body(), LanguageResponse.class);

        // Map → List<Language>
        return languagesResponse.getData().entrySet().stream()
                .map(e -> new Language(e.getValue(), e.getKey()))
                .toList();
    }
}
