package com.pfe.carbontracker.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Intercepte toutes les exceptions non gérées pour retourner un JSON propre
 * et logger le message complet côté serveur (visible dans la console Spring Boot).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleAll(Exception ex) {
        // Logger la stacktrace complète dans la console du serveur
        System.err.println("=== ERREUR 500 ===");
        System.err.println("Type    : " + ex.getClass().getName());
        System.err.println("Message : " + ex.getMessage());
        ex.printStackTrace();
        System.err.println("==================");

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of(
                "error",   "Erreur interne du serveur",
                "message", ex.getMessage() != null ? ex.getMessage() : "null",
                "type",    ex.getClass().getSimpleName()
            ));
    }
}
