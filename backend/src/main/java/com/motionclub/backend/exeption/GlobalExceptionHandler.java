package com.motionclub.backend.exeption;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IncompleteDataException.class)
    public ResponseEntity<Map<String, String>> handleIncompleteData(IncompleteDataException e) {

        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", "Incomplete Data");
        errorResponse.put("message", e.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
}
