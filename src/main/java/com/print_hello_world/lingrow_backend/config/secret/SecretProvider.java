package com.print_hello_world.lingrow_backend.config.secret;

public interface SecretProvider {
    String getSecret(String key);
}
