package com.example.potterconsumer.service;

/** Thrown when no spell matches the requested name. */
public class SpellNotFoundException extends RuntimeException {
    public SpellNotFoundException(String name) {
        super("no spell found for name '" + name + "'");
    }
}
