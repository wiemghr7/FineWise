package com.smartwallet.financebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CategorieRequest {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le type est obligatoire")
    @Pattern(regexp = "REVENU|DEPENSE", message = "Le type doit être REVENU ou DEPENSE")
    private String type;

    private String icone;

    private String couleur;
}