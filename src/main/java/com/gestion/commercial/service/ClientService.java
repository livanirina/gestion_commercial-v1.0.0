package com.gestion.commercial.service;

import com.gestion.commercial.dto.AuthDTO;
import com.gestion.commercial.dto.ClientDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClientService {
    Page<ClientDTO.Response> findAll(Pageable pageable);
    Page<ClientDTO.Response> findActifs(Pageable pageable);
    ClientDTO.Response findById(Long id);
    ClientDTO.Response create(ClientDTO.Request request);
    ClientDTO.Response update(Long id, ClientDTO.Request request);
    void delete(Long id);
    void desactiver(Long id);
    Page<ClientDTO.Response> rechercher(String search, Pageable pageable);
}
