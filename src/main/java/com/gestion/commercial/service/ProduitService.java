package com.gestion.commercial.service;

import com.gestion.commercial.dto.ProduitDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProduitService {
    Page<ProduitDTO.Response> findAll(Pageable pageable);
    Page<ProduitDTO.Response> findActifs(Pageable pageable);
    ProduitDTO.Response findById(Long id);
    ProduitDTO.Response create(ProduitDTO.Request request);
    ProduitDTO.Response update(Long id, ProduitDTO.Request request);
    void delete(Long id);
    void desactiver(Long id);
    Page<ProduitDTO.Response> rechercher(String search, Pageable pageable);
    List<ProduitDTO.Response> findStockBas();
}
