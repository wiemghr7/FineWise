package com.smartwallet.financebackend.service;

import com.smartwallet.financebackend.entity.Transactiion;
import com.smartwallet.financebackend.entity.Utilisateur;
import com.smartwallet.financebackend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminStatsService {

    private final UtilisateurRepository utilisateurRepository;
    private final TransactiionRepository transactiionRepository;
    private final CategorieRepository categorieRepository;
    private final BudgetRepository budgetRepository;

    public Map<String, Object> getStatistiques() {
        Map<String, Object> stats = new HashMap<>();

        // Utilisateurs
        long totalUsers = utilisateurRepository.count();
        List<Utilisateur> tousUsers = utilisateurRepository.findAll();
        long usersActifs = tousUsers.stream()
                .filter(u -> u.getEstActif() != null && u.getEstActif())
                .count();

        // Transactions
        List<Transactiion> toutesTransactions = transactiionRepository.findAll();
        long totalTransactions = toutesTransactions.size();

        double totalRevenus = 0;
        double totalDepenses = 0;
        for (Transactiion t : toutesTransactions) {
            if ("REVENU".equals(t.getType())) {
                totalRevenus += t.getMontant();
            } else {
                totalDepenses += t.getMontant();
            }
        }

        long totalCategories = categorieRepository.findByEstGlobaleTrue().size();
        long totalBudgets = budgetRepository.count();

        stats.put("totalUtilisateurs", totalUsers);
        stats.put("utilisateursActifs", usersActifs);
        stats.put("utilisateursSuspendus", totalUsers - usersActifs);
        stats.put("totalTransactions", totalTransactions);
        stats.put("totalRevenus", totalRevenus);
        stats.put("totalDepenses", totalDepenses);
        stats.put("totalCategories", totalCategories);
        stats.put("totalBudgets", totalBudgets);

        // ===== CROISSANCE DES INSCRIPTIONS PAR MOIS (6 derniers mois) =====
        Map<String, Long> inscriptionsParMois = new LinkedHashMap<>();
        LocalDate maintenant = LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            LocalDate mois = maintenant.minusMonths(i);
            String cle = String.format("%04d-%02d", mois.getYear(), mois.getMonthValue());
            inscriptionsParMois.put(cle, 0L);
        }
        for (Utilisateur u : tousUsers) {
            if (u.getDateInscription() != null) {
                String cle = String.format("%04d-%02d",
                        u.getDateInscription().getYear(),
                        u.getDateInscription().getMonthValue());
                if (inscriptionsParMois.containsKey(cle)) {
                    inscriptionsParMois.merge(cle, 1L, Long::sum);
                }
            }
        }
        stats.put("inscriptionsParMois", inscriptionsParMois);

        // ===== RÉPARTITION PAR VILLE =====
        Map<String, Long> parVille = new HashMap<>();
        for (Utilisateur u : tousUsers) {
            if (u.getVille() != null && !u.getVille().isEmpty()) {
                parVille.merge(u.getVille(), 1L, Long::sum);
            }
        }
        stats.put("parVille", parVille);

        // ===== RÉPARTITION PAR GENRE =====
        Map<String, Long> parGenre = new HashMap<>();
        for (Utilisateur u : tousUsers) {
            if (u.getGenre() != null && !u.getGenre().isEmpty()) {
                parGenre.merge(u.getGenre(), 1L, Long::sum);
            }
        }
        stats.put("parGenre", parGenre);

        // ===== RÉPARTITION PAR TRANCHE D'ÂGE =====
        Map<String, Long> parTrancheAge = new LinkedHashMap<>();
        parTrancheAge.put("18-25", 0L);
        parTrancheAge.put("26-35", 0L);
        parTrancheAge.put("36-45", 0L);
        parTrancheAge.put("46-60", 0L);
        parTrancheAge.put("60+", 0L);

        LocalDate aujourdhui = LocalDate.now();
        for (Utilisateur u : tousUsers) {
            if (u.getDateNaissance() != null) {
                int age = aujourdhui.getYear() - u.getDateNaissance().getYear();
                if (u.getDateNaissance().plusYears(age).isAfter(aujourdhui)) {
                    age--;
                }
                if (age >= 18 && age <= 25) parTrancheAge.merge("18-25", 1L, Long::sum);
                else if (age <= 35) parTrancheAge.merge("26-35", 1L, Long::sum);
                else if (age <= 45) parTrancheAge.merge("36-45", 1L, Long::sum);
                else if (age <= 60) parTrancheAge.merge("46-60", 1L, Long::sum);
                else if (age > 60) parTrancheAge.merge("60+", 1L, Long::sum);
            }
        }
        stats.put("parTrancheAge", parTrancheAge);

        return stats;
    }
}