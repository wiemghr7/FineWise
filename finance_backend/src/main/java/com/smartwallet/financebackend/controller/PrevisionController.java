package com.smartwallet.financebackend.controller;

import com.smartwallet.financebackend.service.PrevisionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/prevision")
@RequiredArgsConstructor
public class PrevisionController {

    private final PrevisionService previsionService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getPrevision() {
        return ResponseEntity.ok(previsionService.getPrevision());
    }
}