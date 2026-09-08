package com.smartwallet.financebackend.service;

import com.smartwallet.financebackend.dto.MotDePasseRequest;
import com.smartwallet.financebackend.dto.ProfilRequest;
import com.smartwallet.financebackend.entity.Utilisateur;
import com.smartwallet.financebackend.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ProfilService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    private Utilisateur getUtilisateurConnecte() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
    }

    // Récupérer les infos de l'utilisateur connecté
    public Utilisateur getProfil() {
        return getUtilisateurConnecte();
    }

    // Modifier les infos personnelles
    public Utilisateur modifierProfil(ProfilRequest request) {
        Utilisateur user = getUtilisateurConnecte();

        // Si l'email change, vérifier qu'il n'est pas déjà pris
        if (!user.getEmail().equals(request.getEmail())
                && utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Cet email est déjà utilisé");
        }

        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setEmail(request.getEmail());
        if (request.getRevenuMensuel() != null) {
            user.setRevenuMensuel(request.getRevenuMensuel());
        }
        user.setVille(request.getVille());
        if (request.getDateNaissance() != null && !request.getDateNaissance().isEmpty()) {
            user.setDateNaissance(LocalDate.parse(request.getDateNaissance()));
        }
        if (request.getPhoto() != null) {
            user.setPhoto(request.getPhoto());
        }

        return utilisateurRepository.save(user);
    }

    // Changer le mot de passe
    public void changerMotDePasse(MotDePasseRequest request) {
        Utilisateur user = getUtilisateurConnecte();

        // Vérifier l'ancien mot de passe
        if (!passwordEncoder.matches(request.getAncienMotDePasse(), user.getMotDePasse())) {
            throw new RuntimeException("Le mot de passe actuel est incorrect");
        }

        user.setMotDePasse(passwordEncoder.encode(request.getNouveauMotDePasse()));
        utilisateurRepository.save(user);
    }
}