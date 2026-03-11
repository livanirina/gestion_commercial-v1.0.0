package com.gestion.commercial.repository;

import com.gestion.commercial.entity.Facture;
import com.gestion.commercial.entity.StatutFacture;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FactureRepository extends JpaRepository<Facture, Long> {

    Optional<Facture> findByNumero(String numero);

    Optional<Facture> findByCommandeId(Long commandeId);

    boolean existsByCommandeId(Long commandeId);

    Page<Facture> findByStatut(StatutFacture statut, Pageable pageable);

    @Query("SELECT f FROM Facture f WHERE f.dateEcheance < :aujourd_hui AND f.statut NOT IN ('PAYEE', 'ANNULEE')")
    List<Facture> findFacturesEnRetard(@Param("aujourd_hui") LocalDate aujourd_hui);

    @Query("SELECT MAX(f.numero) FROM Facture f WHERE f.numero LIKE :prefix%")
    Optional<String> findLastNumero(@Param("prefix") String prefix);
}
