package com.smartwallet.financebackend.service;

import com.smartwallet.financebackend.dto.ObjectifRequest;
import com.smartwallet.financebackend.entity.*;
import com.smartwallet.financebackend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ObjectifService {

    private final ObjectifEpargneRepository objectifRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PortefeuilleRepository portefeuilleRepository;
    private final CategorieRepository categorieRepository;
    private final TransactiionRepository transactiionRepository;

    private Utilisateur getUtilisateurConnecte() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
    }

    private Portefeuille getPortefeuille(Utilisateur user) {
        return portefeuilleRepository.findByUtilisateurId(user.getId())
                .orElseThrow(() -> new RuntimeException("Portefeuille introuvable"));
    }

    // Nom de la catégorie liée à un objectif
    private String nomCategorie(String nomObjectif) {
        return "Épargne : " + nomObjectif;
    }

    // Trouve ou crée la catégorie "Épargne : nom"
    private Categorie getOuCreerCategorie(Utilisateur user, String nomObjectif) {
        String nomCat = nomCategorie(nomObjectif);
        List<Categorie> privees = categorieRepository.findByUtilisateurId(user.getId());
        for (Categorie c : privees) {
            if (c.getNom().equals(nomCat)) {
                return c;
            }
        }
        Categorie cat = new Categorie();
        cat.setNom(nomCat);
        cat.setType("DEPENSE");
        cat.setIcone("bi-piggy-bank");
        cat.setCouleur("#3d8b72");
        cat.setEstGlobale(false);
        cat.setUtilisateur(user);
        return categorieRepository.save(cat);
    }

    // Calcule le montant épargné = somme des transactions de la catégorie "Épargne : X"
    private double calculerEpargne(Utilisateur user, String nomObjectif) {
        Portefeuille portefeuille = getPortefeuille(user);
        List<Transactiion> transactions = transactiionRepository.findByPortefeuilleId(portefeuille.getId());
        String nomCat = nomCategorie(nomObjectif);

        double total = 0;
        for (Transactiion t : transactions) {
            if (t.getCategorie() != null && nomCat.equals(t.getCategorie().getNom())) {
                if ("DEPENSE".equals(t.getType())) {
                    total += t.getMontant();   // épargne ajoutée
                } else {
                    total -= t.getMontant();   // retrait d'épargne
                }
            }
        }
        return total;
    }

    public List<ObjectifEpargne> lister() {
        Utilisateur user = getUtilisateurConnecte();
        List<ObjectifEpargne> objectifs = objectifRepository.findByUtilisateurId(user.getId());

        LocalDate aujourdhui = LocalDate.now();
        for (ObjectifEpargne o : objectifs) {
            // Calculer le montant épargné depuis les transactions
            double epargne = calculerEpargne(user, o.getNom());
            o.setMontantActuel(epargne);
            // Atteint ?
            o.setAtteint(epargne >= o.getMontantCible());
            // Expiré ? (date dépassée ET non atteint)
            boolean dateDepassee = o.getDateLimite() != null && o.getDateLimite().isBefore(aujourdhui);
            o.setExpire(dateDepassee && !o.getAtteint());
        }
        return objectifs;
    }

    // Créer un objectif : juste nom, cible, date limite. Crée la catégorie associée.
    public ObjectifEpargne creer(ObjectifRequest request) {
        Utilisateur user = getUtilisateurConnecte();

        ObjectifEpargne objectif = new ObjectifEpargne();
        objectif.setNom(request.getNom());
        objectif.setMontantCible(request.getMontantCible());
        if (request.getDateLimite() != null && !request.getDateLimite().isEmpty()) {
            objectif.setDateLimite(LocalDate.parse(request.getDateLimite()));
        }
        objectif.setUtilisateur(user);
        objectifRepository.save(objectif);

        // Créer la catégorie "Épargne : X" pour que l'utilisateur puisse épargner via transactions
        getOuCreerCategorie(user, objectif.getNom());

        return objectif;
    }

    // Modifier : nom, cible, date limite (pas de montant manuel)
    public ObjectifEpargne modifier(Long id, ObjectifRequest request) {
        Utilisateur user = getUtilisateurConnecte();

        ObjectifEpargne objectif = objectifRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Objectif introuvable"));

        if (!objectif.getUtilisateur().getId().equals(user.getId())) {
            throw new RuntimeException("Accès refusé");
        }

        // Si le nom change, renommer aussi la catégorie associée
        String ancienNom = objectif.getNom();
        String nouveauNom = request.getNom();
        if (!ancienNom.equals(nouveauNom)) {
            List<Categorie> privees = categorieRepository.findByUtilisateurId(user.getId());
            for (Categorie c : privees) {
                if (c.getNom().equals(nomCategorie(ancienNom))) {
                    c.setNom(nomCategorie(nouveauNom));
                    categorieRepository.save(c);
                }
            }
        }

        objectif.setNom(nouveauNom);
        objectif.setMontantCible(request.getMontantCible());
        if (request.getDateLimite() != null && !request.getDateLimite().isEmpty()) {
            objectif.setDateLimite(LocalDate.parse(request.getDateLimite()));
        } else {
            objectif.setDateLimite(null);
        }
        objectifRepository.save(objectif);

        // S'assurer que la catégorie existe
        getOuCreerCategorie(user, nouveauNom);

        return objectif;
    }

    // Prolonger la date limite d'un objectif expiré
    public ObjectifEpargne prolonger(Long id, String nouvelleDate) {
        Utilisateur user = getUtilisateurConnecte();

        ObjectifEpargne objectif = objectifRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Objectif introuvable"));

        if (!objectif.getUtilisateur().getId().equals(user.getId())) {
            throw new RuntimeException("Accès refusé");
        }

        if (nouvelleDate != null && !nouvelleDate.isEmpty()) {
            objectif.setDateLimite(LocalDate.parse(nouvelleDate));
        } else {
            objectif.setDateLimite(null);
        }
        objectifRepository.save(objectif);
        return objectif;
    }

    // Supprimer : rendre toute l'épargne au solde, supprimer transactions + catégorie
    public void supprimer(Long id) {
        Utilisateur user = getUtilisateurConnecte();
        Portefeuille portefeuille = getPortefeuille(user);

        ObjectifEpargne objectif = objectifRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Objectif introuvable"));

        if (!objectif.getUtilisateur().getId().equals(user.getId())) {
            throw new RuntimeException("Accès refusé");
        }

        // Calculer l'épargne à rendre
        double epargne = calculerEpargne(user, objectif.getNom());

        // Supprimer les transactions liées à cet objectif
        String nomCat = nomCategorie(objectif.getNom());
        List<Transactiion> transactions = transactiionRepository.findByPortefeuilleId(portefeuille.getId());
        for (Transactiion t : transactions) {
            if (t.getCategorie() != null && nomCat.equals(t.getCategorie().getNom())) {
                transactiionRepository.delete(t);
            }
        }

        // Rendre l'épargne au solde
        if (epargne > 0) {
            portefeuille.setSolde(portefeuille.getSolde() + epargne);
            portefeuilleRepository.save(portefeuille);
        }

        // Supprimer la catégorie "Épargne : X"
        List<Categorie> privees = categorieRepository.findByUtilisateurId(user.getId());
        for (Categorie c : privees) {
            if (c.getNom().equals(nomCat)) {
                categorieRepository.delete(c);
            }
        }

        objectifRepository.delete(objectif);
    }
}