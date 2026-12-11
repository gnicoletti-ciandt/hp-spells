package com.example.potterconsumer.controller;

import com.example.potterconsumer.client.PotterApiException;
import com.example.potterconsumer.dto.ErrorDto;
import com.example.potterconsumer.service.ForbiddenSpellException;
import com.example.potterconsumer.service.InvalidSpellRequestException;
import com.example.potterconsumer.service.SpellNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(InvalidSpellRequestException.class)
    public ResponseEntity<ErrorDto> badRequest(InvalidSpellRequestException e) {
        return respond(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(ForbiddenSpellException.class)
    public ResponseEntity<ErrorDto> forbidden(ForbiddenSpellException e) {
        return respond(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(SpellNotFoundException.class)
    public ResponseEntity<ErrorDto> notFound(SpellNotFoundException e) {
        return respond(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(PotterApiException.class)
    public ResponseEntity<ErrorDto> badGateway(PotterApiException e) {
        return respond(HttpStatus.BAD_GATEWAY, "upstream potterapi error: " + e.getMessage());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorDto> methodNotAllowed() {
        return respond(HttpStatus.METHOD_NOT_ALLOWED, "method not allowed");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDto> unreadableBody() {
        return respond(HttpStatus.BAD_REQUEST, "request body must be valid JSON");
    }

    private static ResponseEntity<ErrorDto> respond(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorDto(message));
    }
}
