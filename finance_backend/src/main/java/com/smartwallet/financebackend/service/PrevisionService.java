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
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PrevisionService {

    private final PortefeuilleRepository portefeuilleRepository;
    private final TransactiionRepository transactiionRepository;
    private final UtilisateurRepository utilisateurRepository;

    // URL du service Python
    private static final String URL_IA = "http://localhost:5000/api/prevision";

    private Portefeuille getPortefeuilleConnecte() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Utilisateur user = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        return portefeuilleRepository.findByUtilisateurId(user.getId())
                .orElseThrow(() -> new RuntimeException("Portefeuille introuvable"));
    }

    public Map<String, Object> getPrevision() {
        Portefeuille portefeuille = getPortefeuilleConnecte();
        List<Transactiion> transactions = transactiionRepository.findByPortefeuilleId(portefeuille.getId());

        // Calculer les dépenses des 3 derniers mois
        LocalDate maintenant = LocalDate.now();
        Map<String, Double> depensesParMois = new LinkedHashMap<>();
        for (int i = 2; i >= 0; i--) {
            LocalDate mois = maintenant.minusMonths(i);
            String cle = String.format("%04d-%02d", mois.getYear(), mois.getMonthValue());
            depensesParMois.put(cle, 0.0);
        }
        for (Transactiion t : transactions) {
            String cle = String.format("%04d-%02d", t.getDate().getYear(), t.getDate().getMonthValue());
            if (depensesParMois.containsKey(cle) && "DEPENSE".equals(t.getType())) {
                depensesParMois.merge(cle, t.getMontant(), Double::sum);
            }
        }

        // Préparer les données pour le service Python
        List<Map<String, Object>> listeDepenses = new ArrayList<>();
        for (Map.Entry<String, Double> entry : depensesParMois.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("mois", entry.getKey());
            item.put("total", entry.getValue());
            listeDepenses.add(item);
        }

        Map<String, Object> requete = new HashMap<>();
        requete.put("soldeActuel", portefeuille.getSolde());
        requete.put("depensesParMois", listeDepenses);

        // Appeler le service Python
        try {
            RestTemplate restTemplate = new RestTemplate();
            @SuppressWarnings("unchecked")
            Map<String, Object> reponse = restTemplate.postForObject(URL_IA, requete, Map.class);
            return reponse;
        } catch (Exception e) {
            Map<String, Object> erreur = new HashMap<>();
            erreur.put("possible", false);
            erreur.put("message", "Le service de prévision est indisponible. Vérifiez qu'il est démarré.");
            return erreur;
        }
    }
}