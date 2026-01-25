package com.print_hello_world.lingrow_backend.controller;

import java.io.IOException;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.google.firebase.auth.FirebaseAuthException;
import com.print_hello_world.lingrow_backend.entity.language.Language;
import com.print_hello_world.lingrow_backend.service.FirestoreService;
import com.print_hello_world.lingrow_backend.service.LanguageService;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;

@RestController
@RequestMapping("api/v1/language")
public class LanguageController {
    private final Logger logger = LoggerFactory.getLogger(LanguageController.class);
    private final Bucket bucket;
    private final FirestoreService firestoreService;
    private final LanguageService languageService;

    public LanguageController(FirestoreService firestoreService, LanguageService languageService) {
        this.firestoreService = firestoreService;
        this.languageService = languageService;
        Bandwidth limit = Bandwidth.classic(20, Refill.greedy(20, Duration.ofMinutes(1)));
        this.bucket = Bucket.builder()
                .addLimit(limit)
                .build();
    }

    @GetMapping("/languages")
    public ResponseEntity<List<Language>> getLanguages(
            @RequestHeader String authorization) {
        if (bucket.tryConsume(1)) {
            try {
                if (authorization == null || !authorization.startsWith("Bearer ")) {
                    return ResponseEntity.status(
                            HttpStatus.UNAUTHORIZED

                    ).build();
                }

                final String token = authorization.substring(7); // length of "Bearer "
                firestoreService.getUIDFromToken(token);

                final List<Language> languages = languageService.getLanguages();

                return ResponseEntity.ok(languages);
            } catch (FirebaseAuthException e) {
                logger.error("Firebase Auth Error - Code: {}, Message: {}, Cause: {}",
                        e.getErrorCode(), e.getMessage(), e.getCause());

                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            } catch (URISyntaxException | IOException e) {
                logger.error(e.getMessage(), e);

                return ResponseEntity.internalServerError().build();
            } catch (InterruptedException e) { // Compliant; the interrupted state is restored
                logger.error("Interrupted!", e);
                /* Clean up whatever needs to be handled before interrupting */
                Thread.currentThread().interrupt();

                return ResponseEntity.internalServerError().build();
            }
        } else {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
    }
}
