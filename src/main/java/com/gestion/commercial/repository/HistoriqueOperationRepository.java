package com.gestion.commercial.repository;

import com.gestion.commercial.entity.HistoriqueOperation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HistoriqueOperationRepository extends JpaRepository<HistoriqueOperation, Long> {
    Page<HistoriqueOperation> findByTypeEntiteAndEntiteId(String typeEntite, Long entiteId, Pageable pageable);
    Page<HistoriqueOperation> findByUtilisateur(String utilisateur, Pageable pageable);
}
