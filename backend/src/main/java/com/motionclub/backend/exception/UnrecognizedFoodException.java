package com.motionclub.backend.exception;

public class UnrecognizedFoodException extends RuntimeException {
    public UnrecognizedFoodException(String message) {
        super(message);
    }
}
