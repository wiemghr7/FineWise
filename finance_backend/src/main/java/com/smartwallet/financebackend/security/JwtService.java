package com.smartwallet.financebackend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {

    // Clé secrète pour signer les jetons (doit rester privée)
    private static final String SECRET = "smartwallet-cle-secrete-tres-longue-pour-signer-les-jetons-jwt-2026";

    // Durée de validité : 24 heures
    private static final long EXPIRATION = 1000 * 60 * 60 * 24;

    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    // Créer un jeton pour un email et un rôle donnés
    public String genererToken(String email, String role) {
        return Jwts.builder()
                .subject(email)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(getKey())
                .compact();
    }

    // Extraire l'email contenu dans un jeton
    public String extraireEmail(String token) {
        return extraireClaim(token, Claims::getSubject);
    }

    // Extraire le rôle contenu dans un jeton
    public String extraireRole(String token) {
        Claims claims = extraireTousLesClaims(token);
        return claims.get("role", String.class);
    }

    // Vérifier qu'un jeton est valide (bonne signature + pas expiré)
    public boolean estValide(String token) {
        try {
            extraireTousLesClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private <T> T extraireClaim(String token, Function<Claims, T> resolver) {
        return resolver.apply(extraireTousLesClaims(token));
    }

    private Claims extraireTousLesClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}