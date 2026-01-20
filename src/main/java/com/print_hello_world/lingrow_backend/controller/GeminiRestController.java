package com.print_hello_world.lingrow_backend.controller;

import org.springframework.web.bind.annotation.RestController;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.print_hello_world.lingrow_backend.entity.dto.RequestDto;
import com.print_hello_world.lingrow_backend.entity.gemini.GeminiResponse;
import com.print_hello_world.lingrow_backend.service.GeminiService;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;

import java.io.IOException;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.concurrent.ExecutionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@RestController
@RequestMapping("api/v1/gemini")
public class GeminiRestController {
    private final Logger logger = LoggerFactory.getLogger(GeminiRestController.class);
    private final GeminiService geminiService;
    private final Bucket bucket;

    public GeminiRestController(GeminiService geminiService) {
        this.geminiService = geminiService;
        Bandwidth limit = Bandwidth.classic(20, Refill.greedy(20, Duration.ofMinutes(1)));
        this.bucket = Bucket.builder()
                .addLimit(limit)
                .build();
    }

    @PostMapping("/generateText")
    public ResponseEntity<GeminiResponse> generateText(@RequestBody RequestDto entity,
            @RequestHeader String authorization) {
        if (bucket.tryConsume(1)) {
            try {
                if (authorization == null || !authorization.startsWith("Bearer ")) {
                    return ResponseEntity.status(
                            HttpStatus.UNAUTHORIZED

                    ).build();
                }

                final String token = authorization.substring(7); // length of "Bearer "
                final String uid = getUIDFromToken(token);

                final GeminiResponse response = geminiService.generateText(entity.getLanguage(),
                        entity.getLanguageLvl(), entity.getWords(), entity.getAppUserId(), uid);

                return ResponseEntity.ok(response);
            } catch (InterruptedException e) { // Compliant; the interrupted state is restored
                logger.error("Interrupted!", e);
                /* Clean up whatever needs to be handled before interrupting */
                Thread.currentThread().interrupt();

                return ResponseEntity.internalServerError().build();
            } catch (URISyntaxException | IOException | ExecutionException e) {
                logger.error(e.getMessage(), e);

                return ResponseEntity.internalServerError().build();
            } catch (FirebaseAuthException e) {
                logger.error("Firebase Auth Error - Code: {}, Message: {}, Cause: {}",
                        e.getErrorCode(), e.getMessage(), e.getCause());

                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
        } else {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
    }

    String getUIDFromToken(String token) throws FirebaseAuthException {
        FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(token, false);

        return decodedToken.getUid();
    }
}
