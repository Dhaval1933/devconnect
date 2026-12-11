package com.devconnect.DevConnect.service.Impl;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Shared input normalization and blank-field validation helpers for service implementations.
 */
final class ServiceInputHelper {

    private ServiceInputHelper() {}

    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must not be blank");
        }
        return value.trim();
    }

    static String normalizeOptionalUrl(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        return url.trim();
    }
}
