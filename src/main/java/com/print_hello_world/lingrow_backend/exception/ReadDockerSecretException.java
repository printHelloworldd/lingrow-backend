package com.print_hello_world.lingrow_backend.exception;

public class ReadDockerSecretException extends RuntimeException {
    public ReadDockerSecretException() {
        super("Could not read docker secret file");
    }

    public ReadDockerSecretException(String message) {
        super(message);
    }
}
