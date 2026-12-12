package com.smartwallet.financebackend.controller;

import com.smartwallet.financebackend.dto.AuthResponse;
import com.smartwallet.financebackend.dto.LoginRequest;
import com.smartwallet.financebackend.dto.RegisterRequest;
import com.smartwallet.financebackend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> inscrire(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.inscrire(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> connecter(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.connecter(request);
        return ResponseEntity.ok(response);
    }



}