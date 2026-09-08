package com.smartwallet.financebackend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Entity
@Table(name = "portefeuille")
@Data
public class Portefeuille {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100)
    private String nom;

    @Column(length = 50)
    private String type;

    private Double solde = 0.0;

    @OneToOne
    @JoinColumn(name = "utilisateur_id", nullable = false, unique = true)
    @JsonIgnore
    private Utilisateur utilisateur;

    @OneToMany(mappedBy = "portefeuille", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Transactiion> transactions;
}