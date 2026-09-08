package com.smartwallet.financebackend.controller;

import com.smartwallet.financebackend.service.InsightsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/insights")
@RequiredArgsConstructor
public class InsightsController {

    private final InsightsService insightsService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAnalyse(
            @RequestParam(required = false) String mois) {
        return ResponseEntity.ok(insightsService.getAnalyse(mois));
    }
}