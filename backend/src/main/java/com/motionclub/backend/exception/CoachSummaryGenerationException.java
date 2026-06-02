package com.motionclub.backend.exception;

public class CoachSummaryGenerationException extends RuntimeException {
    public CoachSummaryGenerationException(String message) {
        super(message);
    }
    public CoachSummaryGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
