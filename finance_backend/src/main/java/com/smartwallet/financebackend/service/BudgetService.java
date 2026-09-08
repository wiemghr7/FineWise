package com.smartwallet.financebackend.service;

import com.smartwallet.financebackend.dto.BudgetRequest;
import com.smartwallet.financebackend.entity.*;
import com.smartwallet.financebackend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategorieRepository categorieRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PortefeuilleRepository portefeuilleRepository;
    private final TransactiionRepository transactiionRepository;

    private Utilisateur getUtilisateurConnecte() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
    }

    // Lister tous les budgets, avec l'utilisation calculée sur le MOIS EN COURS
    public List<Budget> lister() {
        Utilisateur user = getUtilisateurConnecte();
        List<Budget> budgets = budgetRepository.findByUtilisateurId(user.getId());

        // Mois en cours au format "2026-08"
        LocalDate maintenant = LocalDate.now();
        String moisActuel = String.format("%04d-%02d", maintenant.getYear(), maintenant.getMonthValue());

        Portefeuille portefeuille = portefeuilleRepository.findByUtilisateurId(user.getId())
                .orElseThrow(() -> new RuntimeException("Portefeuille introuvable"));

        List<Transactiion> transactions = transactiionRepository
                .findByPortefeuilleId(portefeuille.getId());

        for (Budget b : budgets) {
            double utilise = 0;
            for (Transactiion t : transactions) {
                boolean memeCategorie = t.getCategorie() != null
                        && t.getCategorie().getId().equals(b.getCategorie().getId());
                // On compte les dépenses du MOIS EN COURS (pas du mois de création du budget)
                boolean moisEnCours = moisDeTransaction(t.getDate()).equals(moisActuel);
                boolean estDepense = "DEPENSE".equals(t.getType());

                if (memeCategorie && moisEnCours && estDepense) {
                    utilise += t.getMontant();
                }
            }
            b.setUtilisationActuelle(utilise);
        }

        return budgets;
    }
    private String moisDeTransaction(LocalDate date) {
        return String.format("%04d-%02d", date.getYear(), date.getMonthValue());
    }

    // Créer un budget
    public Budget creer(BudgetRequest request) {
        Utilisateur user = getUtilisateurConnecte();

        Categorie cat = categorieRepository.findById(request.getCategorieId())
                .orElseThrow(() -> new RuntimeException("Catégorie introuvable"));

        Budget budget = new Budget();
        budget.setLimiteMensuelle(request.getLimiteMensuelle());
        budget.setMois(request.getMois());
        budget.setUtilisationActuelle(0.0);
        budget.setUtilisateur(user);
        budget.setCategorie(cat);

        return budgetRepository.save(budget);
    }

    // Modifier un budget
    public Budget modifier(Long id, BudgetRequest request) {
        Utilisateur user = getUtilisateurConnecte();

        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Budget introuvable"));

        if (!budget.getUtilisateur().getId().equals(user.getId())) {
            throw new RuntimeException("Accès refusé");
        }

        Categorie cat = categorieRepository.findById(request.getCategorieId())
                .orElseThrow(() -> new RuntimeException("Catégorie introuvable"));

        budget.setLimiteMensuelle(request.getLimiteMensuelle());
        budget.setMois(request.getMois());
        budget.setCategorie(cat);

        return budgetRepository.save(budget);
    }

    // Supprimer un budget
    public void supprimer(Long id) {
        Utilisateur user = getUtilisateurConnecte();

        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Budget introuvable"));

        if (!budget.getUtilisateur().getId().equals(user.getId())) {
            throw new RuntimeException("Accès refusé");
        }

        budgetRepository.delete(budget);
    }
}