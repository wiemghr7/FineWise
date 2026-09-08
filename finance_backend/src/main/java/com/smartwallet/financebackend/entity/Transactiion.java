package com.smartwallet.financebackend.entity;


import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "transactiion")
@Data
public class Transactiion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Double montant;

    @Column(nullable = false, length = 20)
    private String type;

    @Column(nullable = false)
    private LocalDate date;

    @Column(length = 255)
    private String description;

    @Column(name = "est_recurrente")
    private Boolean estRecurrente = false;

    @ManyToOne
    @JoinColumn(name = "portefeuille_id", nullable = false)
    private Portefeuille portefeuille;

    @ManyToOne
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;
}