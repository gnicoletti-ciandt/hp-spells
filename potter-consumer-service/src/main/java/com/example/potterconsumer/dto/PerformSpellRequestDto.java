package com.example.potterconsumer.dto;

/** Body of POST /api/spell/perform: the spell as obtained from potterapi. */
public record PerformSpellRequestDto(String name, String description) {
}
