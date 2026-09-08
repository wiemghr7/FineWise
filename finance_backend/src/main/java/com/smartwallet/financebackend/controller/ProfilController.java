package com.smartwallet.financebackend.controller;

import com.smartwallet.financebackend.dto.MotDePasseRequest;
import com.smartwallet.financebackend.dto.ProfilRequest;
import com.smartwallet.financebackend.entity.Utilisateur;
import com.smartwallet.financebackend.service.ProfilService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profil")
@RequiredArgsConstructor
public class ProfilController {

    private final ProfilService profilService;

    @GetMapping
    public ResponseEntity<Utilisateur> getProfil() {
        return ResponseEntity.ok(profilService.getProfil());
    }

    @PutMapping
    public ResponseEntity<Utilisateur> modifier(@Valid @RequestBody ProfilRequest request) {
        return ResponseEntity.ok(profilService.modifierProfil(request));
    }

    @PutMapping("/mot-de-passe")
    public ResponseEntity<?> changerMotDePasse(@Valid @RequestBody MotDePasseRequest request) {
        profilService.changerMotDePasse(request);
        return ResponseEntity.ok().build();
    }
}