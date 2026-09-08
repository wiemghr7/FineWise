package com.smartwallet.financebackend.service;

import com.smartwallet.financebackend.dto.CategorieRequest;
import com.smartwallet.financebackend.entity.Categorie;
import com.smartwallet.financebackend.entity.ObjectifEpargne;
import com.smartwallet.financebackend.entity.Portefeuille;
import com.smartwallet.financebackend.entity.Transactiion;
import com.smartwallet.financebackend.entity.Utilisateur;
import com.smartwallet.financebackend.repository.CategorieRepository;
import com.smartwallet.financebackend.repository.ObjectifEpargneRepository;
import com.smartwallet.financebackend.repository.PortefeuilleRepository;
import com.smartwallet.financebackend.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategorieService {

    private final CategorieRepository categorieRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final com.smartwallet.financebackend.repository.TransactiionRepository transactiionRepository;
    private final ObjectifEpargneRepository objectifRepository;
    private final PortefeuilleRepository portefeuilleRepository;

    private Utilisateur getUtilisateurConnecte() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
    }

    // Lister toutes les catégories (globales + privées de l'utilisateur)
    public List<Categorie> lister() {
        Utilisateur user = getUtilisateurConnecte();
        List<Categorie> resultat = new ArrayList<>();
        resultat.addAll(categorieRepository.findByEstGlobaleTrue());
        resultat.addAll(categorieRepository.findByUtilisateurId(user.getId()));
        return resultat;
    }

    // Lister les catégories d'un type donné (globales + privées),
    // en excluant les catégories "Épargne : X" des objectifs atteints ou expirés
    public List<Categorie> listerParType(String type) {
        Utilisateur user = getUtilisateurConnecte();
        List<Categorie> resultat = new ArrayList<>();
        resultat.addAll(categorieRepository.findByEstGlobaleTrueAndType(type));

        List<Categorie> privees = categorieRepository.findByUtilisateurIdAndType(user.getId(), type);

        // Noms des catégories d'épargne à cacher (objectifs atteints ou expirés)
        List<String> categoriesACacher = categoriesEpargneTerminees(user);

        for (Categorie c : privees) {
            if (!categoriesACacher.contains(c.getNom())) {
                resultat.add(c);
            }
        }

        return resultat;
    }

    // Renvoie les noms de catégories "Épargne : X" dont l'objectif est atteint ou expiré
    private List<String> categoriesEpargneTerminees(Utilisateur user) {
        List<String> noms = new ArrayList<>();
        List<ObjectifEpargne> objectifs = objectifRepository.findByUtilisateurId(user.getId());

        Portefeuille portefeuille = portefeuilleRepository.findByUtilisateurId(user.getId()).orElse(null);
        if (portefeuille == null) return noms;

        List<Transactiion> transactions = transactiionRepository.findByPortefeuilleId(portefeuille.getId());
        LocalDate aujourdhui = LocalDate.now();

        for (ObjectifEpargne o : objectifs) {
            String nomCat = "Épargne : " + o.getNom();
            // Calculer l'épargne de cet objectif
            double epargne = 0;
            for (Transactiion t : transactions) {
                if (t.getCategorie() != null && nomCat.equals(t.getCategorie().getNom())) {
                    if ("DEPENSE".equals(t.getType())) epargne += t.getMontant();
                    else epargne -= t.getMontant();
                }
            }
            boolean atteint = epargne >= o.getMontantCible();
            boolean expire = o.getDateLimite() != null && o.getDateLimite().isBefore(aujourdhui) && !atteint;

            if (atteint || expire) {
                noms.add(nomCat);
            }
        }
        return noms;
    }

    // Créer une catégorie privée
    public Categorie creer(CategorieRequest request) {
        Utilisateur user = getUtilisateurConnecte();

        Categorie cat = new Categorie();
        cat.setNom(request.getNom());
        cat.setType(request.getType());
        cat.setIcone(request.getIcone() != null ? request.getIcone() : "bi-tag");
        cat.setCouleur(request.getCouleur() != null ? request.getCouleur() : "#4a86bd");
        cat.setEstGlobale(false);
        cat.setUtilisateur(user);

        return categorieRepository.save(cat);
    }

    // Supprimer une catégorie privée
    public void supprimer(Long id) {
        Utilisateur user = getUtilisateurConnecte();

        Categorie cat = categorieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Catégorie introuvable"));

        if (Boolean.TRUE.equals(cat.getEstGlobale())) {
            throw new RuntimeException("Impossible de supprimer une catégorie globale");
        }
        if (cat.getUtilisateur() == null || !cat.getUtilisateur().getId().equals(user.getId())) {
            throw new RuntimeException("Accès refusé à cette catégorie");
        }

        long nbTransactions = transactiionRepository.countByCategorieId(id);
        if (nbTransactions > 0) {
            throw new RuntimeException("Cette catégorie est utilisée dans " + nbTransactions + " transaction(s). Impossible de la supprimer.");
        }

        categorieRepository.delete(cat);
    }
}