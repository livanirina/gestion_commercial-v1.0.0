package com.gestion.commercial.repository;

import com.gestion.commercial.entity.Commande;
import com.gestion.commercial.entity.StatutCommande;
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
public interface CommandeRepository extends JpaRepository<Commande, Long> {

    Optional<Commande> findByNumero(String numero);

    boolean existsByNumero(String numero);

    Page<Commande> findByClientId(Long clientId, Pageable pageable);

    Page<Commande> findByStatut(StatutCommande statut, Pageable pageable);

    @Query("SELECT c FROM Commande c WHERE c.dateCommande BETWEEN :debut AND :fin")
    List<Commande> findByPeriode(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);

    @Query("SELECT COUNT(c) FROM Commande c WHERE c.statut = :statut")
    long countByStatut(@Param("statut") StatutCommande statut);

    @Query("SELECT MAX(c.numero) FROM Commande c WHERE c.numero LIKE :prefix%")
    Optional<String> findLastNumero(@Param("prefix") String prefix);
}
