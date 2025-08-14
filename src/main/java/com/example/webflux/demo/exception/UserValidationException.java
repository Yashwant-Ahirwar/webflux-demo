package com.example.webflux.demo.exception;

import org.springframework.validation.BindingResult;

public class UserValidationException extends RuntimeException {

    private final BindingResult errors;

    public UserValidationException(BindingResult errors) {
        super("Validation failed");
        this.errors = errors;
    }

    public BindingResult getErrors() {
        return errors;
    }
}

