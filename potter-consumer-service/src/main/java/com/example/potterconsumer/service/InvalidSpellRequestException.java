package com.example.potterconsumer.service;

/** Thrown when a request for a spell is missing required input. */
public class InvalidSpellRequestException extends RuntimeException {
    public InvalidSpellRequestException(String message) {
        super(message);
    }
}
