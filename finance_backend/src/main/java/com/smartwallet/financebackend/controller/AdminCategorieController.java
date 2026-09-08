package com.smartwallet.financebackend.controller;

import com.smartwallet.financebackend.dto.CategorieRequest;
import com.smartwallet.financebackend.entity.Categorie;
import com.smartwallet.financebackend.service.AdminCategorieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class AdminCategorieController {

    private final AdminCategorieService adminCategorieService;

    @GetMapping
    public ResponseEntity<List<Categorie>> lister() {
        return ResponseEntity.ok(adminCategorieService.listerGlobales());
    }

    @PostMapping
    public ResponseEntity<Categorie> creer(@Valid @RequestBody CategorieRequest request) {
        return ResponseEntity.ok(adminCategorieService.creer(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Categorie> modifier(@PathVariable Long id,
                                              @Valid @RequestBody CategorieRequest request) {
        return ResponseEntity.ok(adminCategorieService.modifier(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable Long id) {
        adminCategorieService.supprimer(id);
        return ResponseEntity.ok().build();
    }
}