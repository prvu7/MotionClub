package com.motionclub.backend.exception;

public class NutritionLookupException extends RuntimeException {
    public NutritionLookupException(String message) {
        super(message);
    }
    public NutritionLookupException(String message, Throwable cause) {
        super(message, cause);
    }
}
