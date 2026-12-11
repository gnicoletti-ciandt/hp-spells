package com.example.potterconsumer.dto;

/** Returned as the JSON body whenever a request cannot be fulfilled. */
public record ErrorDto(String error) {
}
