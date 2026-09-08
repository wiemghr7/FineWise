package com.smartwallet.financebackend.repository;

import com.smartwallet.financebackend.entity.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {
    List<Categorie> findByEstGlobaleTrue();
    List<Categorie> findByUtilisateurId(Long utilisateurId);
    List<Categorie> findByEstGlobaleTrueAndType(String type);
    List<Categorie> findByUtilisateurIdAndType(Long utilisateurId, String type);
}