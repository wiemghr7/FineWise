package com.smartwallet.financebackend.service;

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
import java.util.*;

@Service
@RequiredArgsConstructor
public class InsightsService {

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

    // mois au format "2026-08" (si null, on prend le mois en cours)
    public Map<String, Object> getAnalyse(String mois) {
        Portefeuille portefeuille = getPortefeuilleConnecte();
        List<Transactiion> transactions = transactiionRepository.findByPortefeuilleId(portefeuille.getId());

        // Déterminer le mois cible
        LocalDate maintenant = LocalDate.now();
        String moisCible = (mois != null && !mois.isEmpty())
                ? mois
                : String.format("%04d-%02d", maintenant.getYear(), maintenant.getMonthValue());

        Map<String, Object> analyse = new HashMap<>();

        // Filtrer les transactions du mois choisi
        List<Transactiion> transactionsDuMois = new ArrayList<>();
        for (Transactiion t : transactions) {
            String moisTransaction = String.format("%04d-%02d",
                    t.getDate().getYear(), t.getDate().getMonthValue());
            if (moisTransaction.equals(moisCible)) {
                transactionsDuMois.add(t);
            }
        }

        // 1. Dépenses par catégorie (du mois)
        Map<String, Double> depensesParCategorie = new HashMap<>();
        for (Transactiion t : transactionsDuMois) {
            if ("DEPENSE".equals(t.getType()) && t.getCategorie() != null) {
                depensesParCategorie.merge(t.getCategorie().getNom(), t.getMontant(), Double::sum);
            }
        }
        analyse.put("depensesParCategorie", depensesParCategorie);

        // 2. Totaux du mois
        double revenusMois = 0, depensesMois = 0;
        for (Transactiion t : transactionsDuMois) {
            if ("REVENU".equals(t.getType())) revenusMois += t.getMontant();
            else depensesMois += t.getMontant();
        }
        analyse.put("totalRevenus", revenusMois);
        analyse.put("totalDepenses", depensesMois);
        analyse.put("bilan", revenusMois - depensesMois);
        analyse.put("moisCible", moisCible);

        // 3. Évolution sur 6 mois (revenus et dépenses) — reste global pour le contexte
        Map<String, Double> revenusParMois = new LinkedHashMap<>();
        Map<String, Double> depensesParMois = new LinkedHashMap<>();
        for (int i = 5; i >= 0; i--) {
            LocalDate m = maintenant.minusMonths(i);
            String cle = String.format("%04d-%02d", m.getYear(), m.getMonthValue());
            revenusParMois.put(cle, 0.0);
            depensesParMois.put(cle, 0.0);
        }
        for (Transactiion t : transactions) {
            String cle = String.format("%04d-%02d", t.getDate().getYear(), t.getDate().getMonthValue());
            if (revenusParMois.containsKey(cle)) {
                if ("REVENU".equals(t.getType())) {
                    revenusParMois.merge(cle, t.getMontant(), Double::sum);
                } else {
                    depensesParMois.merge(cle, t.getMontant(), Double::sum);
                }
            }
        }
        analyse.put("revenusParMois", revenusParMois);
        analyse.put("depensesParMois", depensesParMois);

        return analyse;
    }
}