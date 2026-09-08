package com.smartwallet.financebackend.repository;

import com.smartwallet.financebackend.entity.Portefeuille;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PortefeuilleRepository extends JpaRepository<Portefeuille, Long> {
    Optional<Portefeuille> findByUtilisateurId(Long utilisateurId);
}