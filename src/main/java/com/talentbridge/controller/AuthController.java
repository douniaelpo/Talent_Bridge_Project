package com.talentbridge.controller;

import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.talentbridge.dto.InscriptionDTO;
import com.talentbridge.dto.LoginDTO;
import com.talentbridge.service.AuthService;

@RestController
@RequestMapping("/talentbridge/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // INSCRIPTION
    @PostMapping("/register")
    public ResponseEntity<String> inscrire(
            @Valid @RequestBody InscriptionDTO dto) {

        authService.inscrire(dto);

        return ResponseEntity.ok(
                "Inscription effectuée avec succès."
        );
    }

    // CONNEXION
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> connecter(
            @Valid @RequestBody LoginDTO dto) {

        String token = authService.connecter(dto);

        return ResponseEntity.ok(
                Map.of(
                        "token", token,
                        "tokenType", "Bearer"
                )
        );
    }
}