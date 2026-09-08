package com.smartwallet.financebackend.controller;

import com.smartwallet.financebackend.dto.ObjectifRequest;
import com.smartwallet.financebackend.entity.ObjectifEpargne;
import com.smartwallet.financebackend.service.ObjectifService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/objectifs")
@RequiredArgsConstructor
public class ObjectifController {

    private final ObjectifService objectifService;

    @GetMapping
    public ResponseEntity<List<ObjectifEpargne>> lister() {
        return ResponseEntity.ok(objectifService.lister());
    }

    @PostMapping
    public ResponseEntity<ObjectifEpargne> creer(@Valid @RequestBody ObjectifRequest request) {
        return ResponseEntity.ok(objectifService.creer(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ObjectifEpargne> modifier(@PathVariable Long id,
                                                    @Valid @RequestBody ObjectifRequest request) {
        return ResponseEntity.ok(objectifService.modifier(id, request));
    }

    @PutMapping("/{id}/prolonger")
    public ResponseEntity<ObjectifEpargne> prolonger(@PathVariable Long id,
                                                     @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(objectifService.prolonger(id, body.get("dateLimite")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable Long id) {
        objectifService.supprimer(id);
        return ResponseEntity.ok().build();
    }
}