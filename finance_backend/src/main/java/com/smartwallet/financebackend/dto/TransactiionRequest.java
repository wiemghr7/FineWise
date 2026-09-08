package com.smartwallet.financebackend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TransactiionRequest {

    @NotNull(message = "Le montant est obligatoire")
    @Positive(message = "Le montant doit être supérieur à 0")
    private Double montant;

    @NotNull(message = "Le type est obligatoire")
    @Pattern(regexp = "REVENU|DEPENSE", message = "Le type doit être REVENU ou DEPENSE")
    private String type;

    @NotNull(message = "La date est obligatoire")
    @PastOrPresent(message = "La date ne peut pas être dans le futur")
    private LocalDate date;

    private String description;

    private Long categorieId;
}