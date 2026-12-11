package com.eshop.exception;

import java.time.Instant;

/**
 * Corps de reponse standardise pour toutes les erreurs de l'API.
 */
public record ApiError(Instant timestamp, int status, String error, String message) {

    public static ApiError of(int status, String error, String message) {
        return new ApiError(Instant.now(), status, error, message);
    }
}
