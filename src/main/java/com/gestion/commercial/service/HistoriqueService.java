package com.gestion.commercial.service;

import com.gestion.commercial.entity.HistoriqueOperation;
import com.gestion.commercial.repository.HistoriqueOperationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HistoriqueService {

    private final HistoriqueOperationRepository historiqueRepository;

    public void enregistrer(String typeEntite, Long entiteId, String operation, String details) {
        String utilisateur = getCurrentUsername();
        HistoriqueOperation hist = HistoriqueOperation.builder()
                .typeEntite(typeEntite)
                .entiteId(entiteId)
                .operation(operation)
                .details(details)
                .utilisateur(utilisateur)
                .build();
        historiqueRepository.save(hist);
    }

    private String getCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "system";
    }
}
