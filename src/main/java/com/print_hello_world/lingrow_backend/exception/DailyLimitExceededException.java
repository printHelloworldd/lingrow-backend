package com.print_hello_world.lingrow_backend.exception;

public class DailyLimitExceededException extends RuntimeException {

    public DailyLimitExceededException() {
        super("User has reached the daily request limit.");
    }

    public DailyLimitExceededException(String message) {
        super(message);
    }
}
