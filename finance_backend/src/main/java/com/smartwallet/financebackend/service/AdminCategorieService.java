package com.smartwallet.financebackend.service;

import com.smartwallet.financebackend.dto.CategorieRequest;
import com.smartwallet.financebackend.entity.Administrateur;
import com.smartwallet.financebackend.entity.Categorie;
import com.smartwallet.financebackend.repository.AdministrateurRepository;
import com.smartwallet.financebackend.repository.CategorieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminCategorieService {

    private final CategorieRepository categorieRepository;
    private final AdministrateurRepository administrateurRepository;

    private Administrateur getAdminConnecte() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return administrateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Administrateur introuvable"));
    }

    public List<Categorie> listerGlobales() {
        return categorieRepository.findByEstGlobaleTrue();
    }

    public Categorie creer(CategorieRequest request) {
        Administrateur admin = getAdminConnecte();

        Categorie cat = new Categorie();
        cat.setNom(request.getNom());
        cat.setType(request.getType());
        cat.setIcone(request.getIcone() != null ? request.getIcone() : "bi-tag");
        cat.setCouleur(request.getCouleur() != null ? request.getCouleur() : "#4a86bd");
        cat.setEstGlobale(true);
        cat.setAdministrateur(admin);

        return categorieRepository.save(cat);
    }

    public Categorie modifier(Long id, CategorieRequest request) {
        Categorie cat = categorieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Catégorie introuvable"));

        if (!Boolean.TRUE.equals(cat.getEstGlobale())) {
            throw new RuntimeException("Cette catégorie n'est pas globale");
        }

        cat.setNom(request.getNom());
        cat.setType(request.getType());
        if (request.getIcone() != null) cat.setIcone(request.getIcone());
        if (request.getCouleur() != null) cat.setCouleur(request.getCouleur());

        return categorieRepository.save(cat);
    }

    public void supprimer(Long id) {
        Categorie cat = categorieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Catégorie introuvable"));

        if (!Boolean.TRUE.equals(cat.getEstGlobale())) {
            throw new RuntimeException("Cette catégorie n'est pas globale");
        }

        categorieRepository.delete(cat);
    }
}