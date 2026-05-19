package com.motionclub.backend.exception;

public class StravaAuthException extends RuntimeException {
    public StravaAuthException(String message) {
        super(message);
    }
    public StravaAuthException(String message, Throwable cause) {super(message, cause);}
}
