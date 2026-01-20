package com.print_hello_world.lingrow_backend.exception;

public class SecretNotFoundException extends RuntimeException {
    public SecretNotFoundException() {
        super("Secret not found");
    }

    public SecretNotFoundException(String message) {
        super(message);
    }
}
