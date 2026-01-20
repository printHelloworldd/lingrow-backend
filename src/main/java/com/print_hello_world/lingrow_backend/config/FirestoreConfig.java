package com.print_hello_world.lingrow_backend.config;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

import jakarta.annotation.PostConstruct;

@Configuration
public class FirestoreConfig {
    private final Logger logger = LoggerFactory.getLogger(FirestoreConfig.class);

    @PostConstruct
    public void initialize() {
        try {
            if (FirebaseApp.getApps().isEmpty()) {
                ClassPathResource serviceAccount = new ClassPathResource("serviceAccount.json");

                GoogleCredentials credentials = GoogleCredentials.fromStream(serviceAccount.getInputStream());

                NetHttpTransport httpTransport = new NetHttpTransport.Builder()
                        .build();

                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(credentials).setHttpTransport(httpTransport)
                        .build();

                FirebaseApp.initializeApp(options);
            }
        } catch (IOException e) {
            logger.error("Failed to initialize Firebase", e);
        }
    }

    @Bean
    public Firestore firestore() throws IOException {
        // Use a service account
        ClassPathResource firebaseConfig = new ClassPathResource("serviceAccount.json");

        GoogleCredentials credentials = GoogleCredentials.fromStream(firebaseConfig.getInputStream());

        FirebaseOptions options = new FirebaseOptions.Builder()
                .setCredentials(credentials).setHttpTransport(new NetHttpTransport())
                .build();

        if (FirebaseApp.getApps().isEmpty()) {
            FirebaseApp.initializeApp(options);
        }

        return FirestoreClient.getFirestore();
    }
}
