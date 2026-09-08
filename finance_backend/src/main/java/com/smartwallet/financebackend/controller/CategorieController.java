package com.smartwallet.financebackend.controller;

import com.smartwallet.financebackend.dto.CategorieRequest;
import com.smartwallet.financebackend.entity.Categorie;
import com.smartwallet.financebackend.service.CategorieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategorieController {

    private final CategorieService categorieService;

    @GetMapping
    public ResponseEntity<List<Categorie>> lister() {
        return ResponseEntity.ok(categorieService.lister());
    }

    // Lister par type : /api/categories/type/DEPENSE ou /api/categories/type/REVENU
    @GetMapping("/type/{type}")
    public ResponseEntity<List<Categorie>> listerParType(@PathVariable String type) {
        return ResponseEntity.ok(categorieService.listerParType(type));
    }

    @PostMapping
    public ResponseEntity<Categorie> creer(@Valid @RequestBody CategorieRequest request) {
        return ResponseEntity.ok(categorieService.creer(request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable Long id) {
        categorieService.supprimer(id);
        return ResponseEntity.ok().build();
    }
}