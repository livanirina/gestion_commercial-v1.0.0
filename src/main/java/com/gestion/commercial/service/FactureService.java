package com.gestion.commercial.service;

import com.gestion.commercial.dto.FactureDTO;
import com.gestion.commercial.entity.StatutFacture;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FactureService {
    Page<FactureDTO.Response> findAll(Pageable pageable);
    FactureDTO.Response findById(Long id);
    FactureDTO.Response findByCommande(Long commandeId);
    Page<FactureDTO.Response> findByStatut(StatutFacture statut, Pageable pageable);
    FactureDTO.Response create(FactureDTO.Request request);
    FactureDTO.Response enregistrerPaiement(Long id, FactureDTO.Paiement paiement);
    FactureDTO.Response emettre(Long id);
    void annuler(Long id);
    List<FactureDTO.Response> findEnRetard();
}
