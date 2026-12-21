package com.talentbridge.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Transforme les exceptions en réponses HTTP propres (au lieu d'une erreur 500).
// Version commune : contient les exceptions de Dounia (M2) et celles du M3.
@RestControllerAdvice(annotations = RestController.class)
public class GlobalExceptionHandler {



    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<String> handleAccessDenied(AccessDeniedException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(exception.getMessage());   // 403
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<String> handleNotFound(ResourceNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());   // 404
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<String> handleBusinessRule(BusinessRuleException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());                    // 400
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleInvalidArgument(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());                    // 400
    }



    // Donnée manquante ou invalide
    @ExceptionHandler(ParameterNotFound.class)
    public ResponseEntity<String> handleParameterNotFound(ParameterNotFound exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());                    // 400
    }

    // Objet introuvable (ou appartenant à une autre organisation)
    @ExceptionHandler(ObjectNotFound.class)
    public ResponseEntity<String> handleObjectNotFound(ObjectNotFound exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());   // 404
    }

    // Action interdite dans l'état actuel (transition invalide, créneau déjà pris...)
    @ExceptionHandler(ActionNotAllowed.class)
    public ResponseEntity<String> handleActionNotAllowed(ActionNotAllowed exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());    // 409
    }
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<String> handleEmailExists(EmailAlreadyExistsException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }
}
