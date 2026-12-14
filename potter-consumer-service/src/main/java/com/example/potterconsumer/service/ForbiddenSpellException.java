package com.example.potterconsumer.service;

public class ForbiddenSpellException extends RuntimeException {
    public ForbiddenSpellException(String message) {
        super(message);
    }
}
