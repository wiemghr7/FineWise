package com.smartwallet.financebackend.controller;

import com.smartwallet.financebackend.dto.BudgetRequest;
import com.smartwallet.financebackend.entity.Budget;
import com.smartwallet.financebackend.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @GetMapping
    public ResponseEntity<List<Budget>> lister() {
        return ResponseEntity.ok(budgetService.lister());
    }

    @PostMapping
    public ResponseEntity<Budget> creer(@Valid @RequestBody BudgetRequest request) {
        return ResponseEntity.ok(budgetService.creer(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Budget> modifier(@PathVariable Long id,
                                           @Valid @RequestBody BudgetRequest request) {
        return ResponseEntity.ok(budgetService.modifier(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable Long id) {
        budgetService.supprimer(id);
        return ResponseEntity.ok().build();
    }
}