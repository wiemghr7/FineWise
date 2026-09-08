package com.smartwallet.financebackend.controller;

import com.smartwallet.financebackend.dto.TransactiionRequest;
import com.smartwallet.financebackend.entity.Transactiion;
import com.smartwallet.financebackend.service.TransactiionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactiionController {

    private final TransactiionService transactiionService;

    // Lister les transactions de l'utilisateur connecté
    @GetMapping
    public ResponseEntity<List<Transactiion>> lister() {
        return ResponseEntity.ok(transactiionService.lister());
    }

    // Créer une transaction
    @PostMapping
    public ResponseEntity<Transactiion> creer(@Valid @RequestBody TransactiionRequest request) {
        return ResponseEntity.ok(transactiionService.creer(request));
    }

    // Supprimer une transaction
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable Long id) {
        transactiionService.supprimer(id);
        return ResponseEntity.ok().build();
    }
    // Modifier une transaction
    @PutMapping("/{id}")
    public ResponseEntity<Transactiion> modifier(@PathVariable Long id,
                                                 @Valid @RequestBody TransactiionRequest request) {
        return ResponseEntity.ok(transactiionService.modifier(id, request));
    }
}