package com.print_hello_world.lingrow_backend.infrastructure.secret;

import org.springframework.stereotype.Component;

import com.print_hello_world.lingrow_backend.config.secret.SecretProvider;

@Component
public class EnvSecretProvider implements SecretProvider {

    @Override
    public String getSecret(String key) {
        String value = System.getenv(key);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Secret not found in ENV: " + key);
        }

        return value;
    }
}
