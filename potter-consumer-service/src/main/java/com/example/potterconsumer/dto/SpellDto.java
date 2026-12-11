package com.example.potterconsumer.dto;

/**
 * The shape potter-consumer-service exposes to its own consumers (e.g. potter-frontend).
 * {@code forbidden} spells cannot be performed; {@code warning} is the message to show (null otherwise).
 */
public record SpellDto(String name, String description, boolean forbidden, String warning) {
}
