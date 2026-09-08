package com.smartwallet.financebackend.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
    private String motDePasse;

    @NotNull(message = "Le revenu mensuel est obligatoire")
    @PositiveOrZero(message = "Le revenu mensuel doit être positif")
    private Double revenuMensuel;

    @NotNull(message = "Le solde initial est obligatoire")
    @PositiveOrZero(message = "Le solde initial doit être positif")
    private Double soldeInitial;

    private String ville;

    private String dateNaissance;   // format "2000-05-15"

    private String genre;           // "HOMME", "FEMME", "AUTRE"

    private String photo;
}