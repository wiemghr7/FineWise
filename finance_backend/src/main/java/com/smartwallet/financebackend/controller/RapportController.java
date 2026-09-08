package com.smartwallet.financebackend.controller;

import com.smartwallet.financebackend.service.RapportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/rapport")
@RequiredArgsConstructor
public class RapportController {

    private final RapportService rapportService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getRapport() {
        return ResponseEntity.ok(rapportService.getRapport());
    }
}