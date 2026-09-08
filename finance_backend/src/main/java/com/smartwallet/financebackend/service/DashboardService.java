package com.smartwallet.financebackend.service;

import com.smartwallet.financebackend.dto.DashboardResponse;
import com.smartwallet.financebackend.entity.Portefeuille;
import com.smartwallet.financebackend.entity.Transactiion;
import com.smartwallet.financebackend.entity.Utilisateur;
import com.smartwallet.financebackend.repository.PortefeuilleRepository;
import com.smartwallet.financebackend.repository.TransactiionRepository;
import com.smartwallet.financebackend.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final PortefeuilleRepository portefeuilleRepository;
    private final TransactiionRepository transactiionRepository;
    private final UtilisateurRepository utilisateurRepository;

    private Portefeuille getPortefeuilleConnecte() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Utilisateur user = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        return portefeuilleRepository.findByUtilisateurId(user.getId())
                .orElseThrow(() -> new RuntimeException("Portefeuille introuvable"));
    }

    public DashboardResponse getResume() {
        Portefeuille portefeuille = getPortefeuilleConnecte();

        // Toutes les transactions du portefeuille
        List<Transactiion> toutes = transactiionRepository
                .findByPortefeuilleIdOrderByDateDescIdDesc(portefeuille.getId());

        // Calculer revenus et dépenses du mois en cours
        LocalDate maintenant = LocalDate.now();
        int moisActuel = maintenant.getMonthValue();
        int anneeActuelle = maintenant.getYear();

        double revenusMois = 0;
        double depensesMois = 0;

        for (Transactiion t : toutes) {
            if (t.getDate().getMonthValue() == moisActuel
                    && t.getDate().getYear() == anneeActuelle) {
                if ("REVENU".equals(t.getType())) {
                    revenusMois += t.getMontant();
                } else {
                    depensesMois += t.getMontant();
                }
            }
        }

        return new DashboardResponse(
                portefeuille.getSolde(),
                revenusMois,
                depensesMois
        );
    }
}