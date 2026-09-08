package com.smartwallet.financebackend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "utilisateur")
@Data
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "mot_de_passe", nullable = false)
    @JsonIgnore
    private String motDePasse;

    @Column(name = "revenu_mensuel")
    private Double revenuMensuel = 0.0;

    @Column(name = "solde_initial")
    private Double soldeInitial = 0.0;

    @Column(name = "est_actif")
    private Boolean estActif = true;

    @Column(name = "date_inscription")
    private LocalDate dateInscription;

    @Column(length = 100)
    private String ville;

    @Column(name = "date_naissance")
    private LocalDate dateNaissance;

    @Column(length = 20)
    private String genre;

    @Column(columnDefinition = "LONGTEXT")
    private String photo;

    @OneToOne(mappedBy = "utilisateur", cascade = CascadeType.ALL)
    @JsonIgnore
    private Portefeuille portefeuille;

    @OneToMany(mappedBy = "utilisateur", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Budget> budgets;

    @OneToMany(mappedBy = "utilisateur", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<ObjectifEpargne> objectifs;
}