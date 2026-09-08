package com.smartwallet.financebackend.service;

import com.smartwallet.financebackend.dto.TransactiionRequest;
import com.smartwallet.financebackend.entity.Categorie;
import com.smartwallet.financebackend.entity.Portefeuille;
import com.smartwallet.financebackend.entity.Transactiion;
import com.smartwallet.financebackend.entity.Utilisateur;
import com.smartwallet.financebackend.repository.CategorieRepository;
import com.smartwallet.financebackend.repository.PortefeuilleRepository;
import com.smartwallet.financebackend.repository.TransactiionRepository;
import com.smartwallet.financebackend.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactiionService {

    private final TransactiionRepository transactiionRepository;
    private final PortefeuilleRepository portefeuilleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final CategorieRepository categorieRepository;

    private Portefeuille getPortefeuilleConnecte() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Utilisateur user = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        return portefeuilleRepository.findByUtilisateurId(user.getId())
                .orElseThrow(() -> new RuntimeException("Portefeuille introuvable"));
    }

    public List<Transactiion> lister() {
        Portefeuille p = getPortefeuilleConnecte();
        return transactiionRepository.findByPortefeuilleIdOrderByDateDescIdDesc(p.getId());
    }

    public Transactiion creer(TransactiionRequest request) {
        Portefeuille portefeuille = getPortefeuilleConnecte();

        // Vérifier le solde si c'est une dépense
        if (request.getType().equals("DEPENSE") && request.getMontant() > portefeuille.getSolde()) {
            throw new RuntimeException("Solde insuffisant : vous avez " + portefeuille.getSolde() + " DT disponibles");
        }

        Transactiion t = new Transactiion();
        t.setMontant(request.getMontant());
        t.setType(request.getType());
        t.setDate(request.getDate());
        t.setDescription(request.getDescription());
        t.setEstRecurrente(false);
        t.setPortefeuille(portefeuille);

        if (request.getCategorieId() != null) {
            Categorie cat = categorieRepository.findById(request.getCategorieId())
                    .orElseThrow(() -> new RuntimeException("Catégorie introuvable"));
            t.setCategorie(cat);
        }

        // Mise à jour du solde
        double solde = portefeuille.getSolde();
        if (request.getType().equals("REVENU")) {
            solde += request.getMontant();
        } else {
            solde -= request.getMontant();
        }
        portefeuille.setSolde(solde);
        portefeuilleRepository.save(portefeuille);

        return transactiionRepository.save(t);
    }

    public Transactiion modifier(Long id, TransactiionRequest request) {
        Portefeuille portefeuille = getPortefeuilleConnecte();

        Transactiion t = transactiionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction introuvable"));

        if (!t.getPortefeuille().getId().equals(portefeuille.getId())) {
            throw new RuntimeException("Accès refusé à cette transaction");
        }
        // Empêcher la modification des transactions d'épargne
        if (t.getCategorie() != null && t.getCategorie().getNom().startsWith("Objectif : ")) {
            throw new RuntimeException("Cette transaction d'épargne se gère depuis la page Objectifs");
        }
        // 1. Annuler l'ancien effet sur le solde
        double solde = portefeuille.getSolde();
        if (t.getType().equals("REVENU")) {
            solde -= t.getMontant();
        } else {
            solde += t.getMontant();
        }

        // 2. Vérifier que le nouveau montant (si dépense) ne dépasse pas le solde disponible
        if (request.getType().equals("DEPENSE") && request.getMontant() > solde) {
            throw new RuntimeException("Solde insuffisant : vous auriez " + solde + " DT disponibles");
        }

        // 3. Appliquer les nouvelles valeurs
        t.setMontant(request.getMontant());
        t.setType(request.getType());
        t.setDate(request.getDate());
        t.setDescription(request.getDescription());

        if (request.getCategorieId() != null) {
            Categorie cat = categorieRepository.findById(request.getCategorieId())
                    .orElseThrow(() -> new RuntimeException("Catégorie introuvable"));
            t.setCategorie(cat);
        } else {
            t.setCategorie(null);
        }

        // 4. Appliquer le nouvel effet sur le solde
        if (request.getType().equals("REVENU")) {
            solde += request.getMontant();
        } else {
            solde -= request.getMontant();
        }
        portefeuille.setSolde(solde);
        portefeuilleRepository.save(portefeuille);

        return transactiionRepository.save(t);
    }

    public void supprimer(Long id) {
        Portefeuille portefeuille = getPortefeuilleConnecte();

        Transactiion t = transactiionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction introuvable"));

        if (!t.getPortefeuille().getId().equals(portefeuille.getId())) {
            throw new RuntimeException("Accès refusé à cette transaction");
        }
        // Empêcher la suppression des transactions d'épargne
        if (t.getCategorie() != null && t.getCategorie().getNom().startsWith("Objectif : ")) {
            throw new RuntimeException("Cette transaction d'épargne se gère depuis la page Objectifs");
        }
        // Annuler l'effet sur le solde
        double solde = portefeuille.getSolde();
        if (t.getType().equals("REVENU")) {
            solde -= t.getMontant();
        } else {
            solde += t.getMontant();
        }
        portefeuille.setSolde(solde);
        portefeuilleRepository.save(portefeuille);

        transactiionRepository.delete(t);
    }
}