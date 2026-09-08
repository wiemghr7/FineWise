package com.smartwallet.financebackend.service;

import com.smartwallet.financebackend.entity.*;
import com.smartwallet.financebackend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final UtilisateurRepository utilisateurRepository;
    private final PortefeuilleRepository portefeuilleRepository;
    private final TransactiionRepository transactiionRepository;
    private final BudgetRepository budgetRepository;
    private final ObjectifEpargneRepository objectifRepository;

    private Utilisateur getUtilisateurConnecte() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
    }

    public List<Map<String, String>> getNotifications() {
        Utilisateur user = getUtilisateurConnecte();
        Portefeuille portefeuille = portefeuilleRepository.findByUtilisateurId(user.getId())
                .orElseThrow(() -> new RuntimeException("Portefeuille introuvable"));

        List<Map<String, String>> notifications = new ArrayList<>();

        List<Transactiion> transactions = transactiionRepository.findByPortefeuilleId(portefeuille.getId());

        // ===== SOLDE =====
        double solde = portefeuille.getSolde();
        double seuilBas = (user.getRevenuMensuel() != null ? user.getRevenuMensuel() : 0) * 0.10;

        if (solde < 0) {
            notifications.add(notif("danger", "bi-exclamation-octagon",
                    "Solde négatif", "Votre solde est négatif (" + solde + " DT). Attention !"));
        } else if (seuilBas > 0 && solde < seuilBas) {
            notifications.add(notif("warn", "bi-exclamation-triangle",
                    "Solde bas", "Votre solde (" + solde + " DT) est en dessous de 10% de votre revenu."));
        }

        // ===== BUDGETS =====
        LocalDate maintenant = LocalDate.now();
        String moisActuel = moisDe(maintenant);
        List<Budget> budgets = budgetRepository.findByUtilisateurId(user.getId());
        for (Budget b : budgets) {
            double utilise = 0;
            for (Transactiion t : transactions) {
                boolean memeCat = t.getCategorie() != null
                        && t.getCategorie().getId().equals(b.getCategorie().getId());
                boolean memeMois = moisDe(t.getDate()).equals(moisActuel);
                if (memeCat && memeMois && "DEPENSE".equals(t.getType())) {
                    utilise += t.getMontant();
                }
            }
            double pct = b.getLimiteMensuelle() > 0 ? (utilise / b.getLimiteMensuelle()) * 100 : 0;
            String nomCat = b.getCategorie() != null ? b.getCategorie().getNom() : "?";

            if (utilise > b.getLimiteMensuelle()) {
                notifications.add(notif("danger", "bi-graph-up-arrow",
                        "Budget dépassé : " + nomCat,
                        "Vous avez dépassé votre budget " + nomCat + " (" + utilise + " / " + b.getLimiteMensuelle() + " DT)."));
            } else if (Math.abs(utilise - b.getLimiteMensuelle()) < 0.01) {
                notifications.add(notif("warn", "bi-pie-chart-fill",
                        "Budget atteint : " + nomCat,
                        "Vous avez atteint la limite de votre budget " + nomCat + " (" + b.getLimiteMensuelle() + " DT)."));
            } else if (pct >= 80) {
                notifications.add(notif("warn", "bi-pie-chart",
                        "Budget presque atteint : " + nomCat,
                        "Vous avez utilisé " + Math.round(pct) + "% de votre budget " + nomCat + "."));
            }
        }

        // ===== OBJECTIFS =====
        List<ObjectifEpargne> objectifs = objectifRepository.findByUtilisateurId(user.getId());
        for (ObjectifEpargne o : objectifs) {
            // Calculer l'épargne réelle depuis les transactions "Épargne : X"
            double actuel = calculerEpargne(transactions, o.getNom());
            double cible = o.getMontantCible() != null ? o.getMontantCible() : 0;
            double pct = cible > 0 ? (actuel / cible) * 100 : 0;
            boolean atteint = actuel >= cible && cible > 0;

            if (atteint) {
                notifications.add(notif("success", "bi-trophy",
                        "Objectif atteint : " + o.getNom(),
                        "Félicitations ! Vous avez atteint votre objectif « " + o.getNom() + " »."));
            } else {
                // Objectif non atteint : vérifier l'échéance
                if (o.getDateLimite() != null) {
                    long joursRestants = ChronoUnit.DAYS.between(maintenant, o.getDateLimite());

                    if (joursRestants < 0) {
                        // Expiré
                        notifications.add(notif("danger", "bi-clock-history",
                                "Objectif expiré : " + o.getNom(),
                                "La date limite de « " + o.getNom() + " » est dépassée. Il vous manquait "
                                        + Math.round(cible - actuel) + " DT."));
                    } else if (joursRestants <= 30) {
                        // Échéance proche
                        notifications.add(notif("warn", "bi-alarm",
                                "Échéance proche : " + o.getNom(),
                                "Plus que " + joursRestants + " jour(s) pour « " + o.getNom() + " ». Il reste "
                                        + Math.round(cible - actuel) + " DT à épargner."));
                    } else if (pct >= 80) {
                        notifications.add(notif("info", "bi-flag",
                                "Objectif proche : " + o.getNom(),
                                "Plus que " + Math.round(cible - actuel) + " DT pour atteindre « " + o.getNom() + " »."));
                    }
                } else if (pct >= 80) {
                    notifications.add(notif("info", "bi-flag",
                            "Objectif proche : " + o.getNom(),
                            "Plus que " + Math.round(cible - actuel) + " DT pour atteindre « " + o.getNom() + " »."));
                }
            }
        }

        // ===== MESSAGE PAR DÉFAUT =====
        if (notifications.isEmpty()) {
            notifications.add(notif("info", "bi-check-circle",
                    "Tout va bien", "Aucune alerte pour le moment. Vos finances sont sous contrôle !"));
        }

        return notifications;
    }

    // Calcule l'épargne d'un objectif = somme des transactions "Épargne : X"
    private double calculerEpargne(List<Transactiion> transactions, String nomObjectif) {
        String nomCat = "Épargne : " + nomObjectif;
        double total = 0;
        for (Transactiion t : transactions) {
            if (t.getCategorie() != null && nomCat.equals(t.getCategorie().getNom())) {
                if ("DEPENSE".equals(t.getType())) total += t.getMontant();
                else total -= t.getMontant();
            }
        }
        return total;
    }

    private String moisDe(LocalDate date) {
        return String.format("%04d-%02d", date.getYear(), date.getMonthValue());
    }

    private Map<String, String> notif(String type, String icone, String titre, String message) {
        Map<String, String> n = new HashMap<>();
        n.put("type", type);
        n.put("icone", icone);
        n.put("titre", titre);
        n.put("message", message);
        return n;
    }
}