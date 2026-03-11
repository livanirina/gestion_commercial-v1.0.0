package com.gestion.commercial.repository;

import com.gestion.commercial.entity.Produit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {

    Optional<Produit> findByReference(String reference);

    boolean existsByReference(String reference);

    Page<Produit> findByActif(boolean actif, Pageable pageable);

    Page<Produit> findByCategorie(String categorie, Pageable pageable);

    @Query("SELECT p FROM Produit p WHERE p.stockDisponible <= p.stockMinimum AND p.actif = true")
    java.util.List<Produit> findProduitsStockBas();

    @Query("SELECT p FROM Produit p WHERE " +
           "LOWER(p.nom) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.reference) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Produit> rechercherProduits(@Param("search") String search, Pageable pageable);

    @Query("SELECT COUNT(lc) FROM LigneCommande lc WHERE lc.produit.id = :produitId")
    long countUsageInCommandes(@Param("produitId") Long produitId);
}
