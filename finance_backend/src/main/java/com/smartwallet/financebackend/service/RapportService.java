package com.smartwallet.financebackend.service;

import com.smartwallet.financebackend.entity.*;
import com.smartwallet.financebackend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class RapportService {

    private final UtilisateurRepository utilisateurRepository;
    private final PortefeuilleRepository portefeuilleRepository;
    private final TransactiionRepository transactiionRepository;
    private final BudgetRepository budgetRepository;
    private final ObjectifEpargneRepository objectifRepository;

    private static final String URL_IA = "http://localhost:5000/api/rapport";

    private Utilisateur getUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
    }

    private String moisDe(LocalDate date) {
        return String.format("%04d-%02d", date.getYear(), date.getMonthValue());
    }

    public Map<String, Object> getRapport() {
        Utilisateur user = getUser();
        Portefeuille portefeuille = portefeuilleRepository.findByUtilisateurId(user.getId())
                .orElseThrow(() -> new RuntimeException("Portefeuille introuvable"));

        List<Transactiion> transactions = transactiionRepository.findByPortefeuilleId(portefeuille.getId());

        LocalDate maintenant = LocalDate.now();
        String moisActuel = moisDe(maintenant);
        String moisPrecedent = moisDe(maintenant.minusMonths(1));

        // Revenus et dépenses du mois actuel + dépenses par catégorie
        double revenusMois = 0, depensesMois = 0, depensesMoisPrecedent = 0;
        Map<String, Double> depensesParCategorie = new HashMap<>();

        for (Transactiion t : transactions) {
            String moisT = moisDe(t.getDate());
            if (moisT.equals(moisActuel)) {
                if ("REVENU".equals(t.getType())) {
                    revenusMois += t.getMontant();
                } else {
                    // Exclure les transactions d'épargne (pas de vraies dépenses de consommation)
                    boolean estEpargne = t.getCategorie() != null
                            && t.getCategorie().getNom().startsWith("Épargne : ");
                    if (!estEpargne) {
                        depensesMois += t.getMontant();
                        if (t.getCategorie() != null) {
                            depensesParCategorie.merge(t.getCategorie().getNom(), t.getMontant(), Double::sum);
                        }
                    }
                }
            } else if (moisT.equals(moisPrecedent) && "DEPENSE".equals(t.getType())) {
                boolean estEpargne = t.getCategorie() != null
                        && t.getCategorie().getNom().startsWith("Épargne : ");
                if (!estEpargne) {
                    depensesMoisPrecedent += t.getMontant();
                }
            }
        }

        // Budgets (avec utilisation du mois actuel)
        List<Map<String, Object>> budgetsData = new ArrayList<>();
        for (Budget b : budgetRepository.findByUtilisateurId(user.getId())) {
            double utilise = 0;
            for (Transactiion t : transactions) {
                if (t.getCategorie() != null && b.getCategorie() != null
                        && t.getCategorie().getId().equals(b.getCategorie().getId())
                        && moisDe(t.getDate()).equals(moisActuel)
                        && "DEPENSE".equals(t.getType())) {
                    utilise += t.getMontant();
                }
            }
            Map<String, Object> bd = new HashMap<>();
            bd.put("nom", b.getCategorie() != null ? b.getCategorie().getNom() : "?");
            bd.put("limite", b.getLimiteMensuelle());
            bd.put("utilise", utilise);
            budgetsData.add(bd);
        }

        // Objectifs (avec épargne calculée et jours restants)
        List<Map<String, Object>> objectifsData = new ArrayList<>();
        for (ObjectifEpargne o : objectifRepository.findByUtilisateurId(user.getId())) {
            double epargne = 0;
            String nomCat = "Épargne : " + o.getNom();
            for (Transactiion t : transactions) {
                if (t.getCategorie() != null && nomCat.equals(t.getCategorie().getNom())) {
                    if ("DEPENSE".equals(t.getType())) epargne += t.getMontant();
                    else epargne -= t.getMontant();
                }
            }
            Map<String, Object> od = new HashMap<>();
            od.put("nom", o.getNom());
            od.put("cible", o.getMontantCible());
            od.put("actuel", epargne);
            if (o.getDateLimite() != null) {
                long jours = java.time.temporal.ChronoUnit.DAYS.between(maintenant, o.getDateLimite());
                od.put("joursRestants", jours);
            } else {
                od.put("joursRestants", null);
            }
            objectifsData.add(od);
        }

        // Construire la requête pour le service Python
        Map<String, Object> requete = new HashMap<>();
        requete.put("soldeActuel", portefeuille.getSolde());
        requete.put("revenuMensuel", user.getRevenuMensuel() != null ? user.getRevenuMensuel() : 0);
        requete.put("revenusMois", revenusMois);
        requete.put("depensesMois", depensesMois);
        requete.put("depensesMoisPrecedent", depensesMoisPrecedent);
        requete.put("depensesParCategorie", depensesParCategorie);
        requete.put("budgets", budgetsData);
        requete.put("objectifs", objectifsData);

        // Appeler le service Python
        try {
            RestTemplate restTemplate = new RestTemplate();
            @SuppressWarnings("unchecked")
            Map<String, Object> reponse = restTemplate.postForObject(URL_IA, requete, Map.class);
            return reponse;
        } catch (Exception e) {
            Map<String, Object> erreur = new HashMap<>();
            erreur.put("erreur", true);
            erreur.put("message", "Le service d'analyse IA est indisponible. Vérifiez qu'il est démarré.");
            return erreur;
        }
    }
}