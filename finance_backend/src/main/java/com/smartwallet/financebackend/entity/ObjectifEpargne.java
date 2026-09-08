package com.smartwallet.financebackend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "objectif_epargne")
@Data
public class ObjectifEpargne {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(name = "montant_cible", nullable = false)
    private Double montantCible;

    @Column(name = "date_limite")
    private LocalDate dateLimite;

    @ManyToOne
    @JoinColumn(name = "utilisateur_id", nullable = false)
    @JsonIgnore
    private Utilisateur utilisateur;

    // Champs calculés (pas stockés en base) - renvoyés au frontend
    @Transient
    private Double montantActuel = 0.0;

    @Transient
    private Boolean atteint = false;

    @Transient
    private Boolean expire = false;
}