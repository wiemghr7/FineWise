package com.smartwallet.financebackend.repository;

import com.smartwallet.financebackend.entity.ObjectifEpargne;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ObjectifEpargneRepository extends JpaRepository<ObjectifEpargne, Long> {
    List<ObjectifEpargne> findByUtilisateurId(Long utilisateurId);
}