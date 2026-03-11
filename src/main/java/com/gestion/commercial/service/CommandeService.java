package com.gestion.commercial.service;

import com.gestion.commercial.dto.CommandeDTO;
import com.gestion.commercial.entity.StatutCommande;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CommandeService {
    Page<CommandeDTO.Response> findAll(Pageable pageable);
    CommandeDTO.Response findById(Long id);
    Page<CommandeDTO.Response> findByClient(Long clientId, Pageable pageable);
    Page<CommandeDTO.Response> findByStatut(StatutCommande statut, Pageable pageable);
    CommandeDTO.Response create(CommandeDTO.Request request);
    CommandeDTO.Response update(Long id, CommandeDTO.Request request);
    CommandeDTO.Response changerStatut(Long id, CommandeDTO.ChangerStatut request);
    CommandeDTO.Response valider(Long id);
    void annuler(Long id, String raison);
    void delete(Long id);
}
