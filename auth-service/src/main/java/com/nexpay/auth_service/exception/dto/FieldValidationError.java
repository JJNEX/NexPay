package com.nexpay.auth_service.exception.dto;

public record FieldValidationError(
        String field,
        String message
) {}