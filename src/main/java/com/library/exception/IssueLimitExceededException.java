package com.library.exception;

public class IssueLimitExceededException extends RuntimeException {
    public IssueLimitExceededException() {
        super("Issue limit reached. A student can hold a maximum of 3 books at a time.");
    }
}
