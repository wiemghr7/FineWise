package com.smartwallet.financebackend.repository;

import com.smartwallet.financebackend.entity.Transactiion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactiionRepository extends JpaRepository<Transactiion, Long> {
    List<Transactiion> findByPortefeuilleId(Long portefeuilleId);
    List<Transactiion> findByPortefeuilleIdOrderByDateDescIdDesc(Long portefeuilleId);
    long countByCategorieId(Long categorieId);
}