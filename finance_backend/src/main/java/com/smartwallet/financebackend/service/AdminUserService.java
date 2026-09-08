package com.smartwallet.financebackend.service;

import com.smartwallet.financebackend.entity.Utilisateur;
import com.smartwallet.financebackend.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UtilisateurRepository utilisateurRepository;

    // Lister tous les utilisateurs
    public List<Utilisateur> listerTous() {
        return utilisateurRepository.findAll();
    }

    // Activer ou suspendre un utilisateur (bascule)
    public Utilisateur basculerStatut(Long id) {
        Utilisateur user = utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        // Inverse le statut : actif → suspendu, ou suspendu → actif
        boolean actuel = user.getEstActif() != null ? user.getEstActif() : true;
        user.setEstActif(!actuel);

        return utilisateurRepository.save(user);
    }
}