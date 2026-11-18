package tn.esprit.autoloc.web;

import java.time.LocalDateTime;

public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path
) {
    // Pas de comportement supplémentaire : record immuable à 5 composants
}