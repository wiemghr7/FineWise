package com.smartwallet.financebackend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class BudgetRequest {

    @NotNull(message = "La limite est obligatoire")
    @Positive(message = "La limite doit être supérieure à 0")
    private Double limiteMensuelle;

    @NotNull(message = "La catégorie est obligatoire")
    private Long categorieId;

    @NotNull(message = "Le mois est obligatoire")
    private String mois;   // format "2026-08"
}