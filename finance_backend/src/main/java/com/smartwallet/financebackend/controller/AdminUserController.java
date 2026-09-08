package com.smartwallet.financebackend.controller;

import com.smartwallet.financebackend.entity.Utilisateur;
import com.smartwallet.financebackend.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping
    public ResponseEntity<List<Utilisateur>> lister() {
        return ResponseEntity.ok(adminUserService.listerTous());
    }

    @PutMapping("/{id}/statut")
    public ResponseEntity<Utilisateur> basculerStatut(@PathVariable Long id) {
        return ResponseEntity.ok(adminUserService.basculerStatut(id));
    }
}