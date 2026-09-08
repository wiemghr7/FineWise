package com.smartwallet.financebackend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Erreurs de validation (@Valid) → renvoie le premier message clair
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> gererValidation(MethodArgumentNotValidException ex) {
        Map<String, String> reponse = new HashMap<>();

        FieldError premiereErreur = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .orElse(null);

        String message = premiereErreur != null
                ? premiereErreur.getDefaultMessage()
                : "Données invalides";

        reponse.put("message", message);
        return ResponseEntity.badRequest().body(reponse);
    }

    // Erreurs métier (email déjà utilisé, mot de passe incorrect...)
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> gererRuntime(RuntimeException ex) {
        Map<String, String> reponse = new HashMap<>();
        reponse.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(reponse);
    }
}