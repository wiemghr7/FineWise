package com.smartwallet.financebackend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "categorie")
@Data
public class Categorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(length = 20)
    private String type;   // "REVENU" ou "DEPENSE"

    @Column(length = 100)
    private String icone;

    @Column(length = 20)
    private String couleur;

    @Column(name = "est_globale")
    private Boolean estGlobale = false;

    @ManyToOne
    @JoinColumn(name = "administrateur_id")
    @JsonIgnore
    private Administrateur administrateur;

    @ManyToOne
    @JoinColumn(name = "utilisateur_id")
    @JsonIgnore
    private Utilisateur utilisateur;
}