package com.smartwallet.financebackend.service;

import com.smartwallet.financebackend.dto.AuthResponse;
import com.smartwallet.financebackend.dto.LoginRequest;
import com.smartwallet.financebackend.dto.RegisterRequest;
import com.smartwallet.financebackend.entity.Administrateur;
import com.smartwallet.financebackend.entity.Portefeuille;
import com.smartwallet.financebackend.entity.Utilisateur;
import com.smartwallet.financebackend.repository.AdministrateurRepository;
import com.smartwallet.financebackend.repository.PortefeuilleRepository;
import com.smartwallet.financebackend.repository.UtilisateurRepository;
import com.smartwallet.financebackend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDate;


import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final AdministrateurRepository administrateurRepository;
    private final PortefeuilleRepository portefeuilleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // ---------- INSCRIPTION ----------
    public AuthResponse inscrire(RegisterRequest request) {

        // 1. Vérifier que l'email n'existe pas déjà
        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Cet email est déjà utilisé");
        }

        // 2. Créer l'utilisateur
        Utilisateur user = new Utilisateur();
        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setEmail(request.getEmail());
        user.setMotDePasse(passwordEncoder.encode(request.getMotDePasse())); // chiffrement
        user.setRevenuMensuel(request.getRevenuMensuel() != null ? request.getRevenuMensuel() : 0.0);
        user.setSoldeInitial(request.getSoldeInitial() != null ? request.getSoldeInitial() : 0.0);
        user.setEstActif(true);
        user.setDateInscription(LocalDate.now());
        user.setVille(request.getVille());
        user.setGenre(request.getGenre());
        if (request.getPhoto() != null) {
            user.setPhoto(request.getPhoto());
        }
        if (request.getDateNaissance() != null && !request.getDateNaissance().isEmpty()) {
            user.setDateNaissance(LocalDate.parse(request.getDateNaissance()));
        }

        Utilisateur saved = utilisateurRepository.save(user);

        // 3. Créer automatiquement son portefeuille unique
        Portefeuille portefeuille = new Portefeuille();
        portefeuille.setNom("Mon portefeuille");
        portefeuille.setType("Principal");
        portefeuille.setSolde(saved.getSoldeInitial());
        portefeuille.setUtilisateur(saved);
        portefeuilleRepository.save(portefeuille);

        // 4. Générer le jeton
        String token = jwtService.genererToken(saved.getEmail(), "USER");

        return new AuthResponse(token, "USER", saved.getNom(), saved.getPrenom(), saved.getEmail());
    }

    // ---------- CONNEXION ----------
    public AuthResponse connecter(LoginRequest request) {

        // 1. Chercher d'abord parmi les administrateurs
        Optional<Administrateur> admin = administrateurRepository.findByEmail(request.getEmail());
        if (admin.isPresent()) {
            if (passwordEncoder.matches(request.getMotDePasse(), admin.get().getMotDePasse())) {
                String token = jwtService.genererToken(admin.get().getEmail(), "ADMIN");
                return new AuthResponse(token, "ADMIN",
                        admin.get().getNom(), admin.get().getPrenom(), admin.get().getEmail());
            }
            throw new RuntimeException("Mot de passe incorrect");
        }

        // 2. Sinon chercher parmi les utilisateurs
        Utilisateur user = utilisateurRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Aucun compte avec cet email"));

        if (!passwordEncoder.matches(request.getMotDePasse(), user.getMotDePasse())) {
            throw new RuntimeException("Mot de passe incorrect");
        }

        if (!user.getEstActif()) {
            throw new RuntimeException("Votre compte a été suspendu");
        }

        String token = jwtService.genererToken(user.getEmail(), "USER");
        return new AuthResponse(token, "USER", user.getNom(), user.getPrenom(), user.getEmail());
    }
}