package com.gestion.commercial.service.impl;

import com.gestion.commercial.dto.ProduitDTO;
import com.gestion.commercial.entity.Produit;
import com.gestion.commercial.exception.BusinessException;
import com.gestion.commercial.exception.ResourceNotFoundException;
import com.gestion.commercial.repository.ProduitRepository;
import com.gestion.commercial.service.HistoriqueService;
import com.gestion.commercial.service.ProduitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProduitServiceImpl implements ProduitService {

    private final ProduitRepository produitRepository;
    private final HistoriqueService historiqueService;

    @Override
    @Transactional(readOnly = true)
    public Page<ProduitDTO.Response> findAll(Pageable pageable) {
        return produitRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProduitDTO.Response> findActifs(Pageable pageable) {
        return produitRepository.findByActif(true, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ProduitDTO.Response findById(Long id) {
        return toResponse(getProduitOrThrow(id));
    }

    @Override
    public ProduitDTO.Response create(ProduitDTO.Request request) {
        if (produitRepository.existsByReference(request.getReference())) {
            throw new BusinessException("La référence '" + request.getReference() + "' existe déjà");
        }
        Produit produit = Produit.builder()
                .reference(request.getReference())
                .nom(request.getNom())
                .description(request.getDescription())
                .prixUnitaire(request.getPrixUnitaire())
                .stockDisponible(request.getStockDisponible())
                .stockMinimum(request.getStockMinimum() != null ? request.getStockMinimum() : 0)
                .categorie(request.getCategorie())
                .tauxTva(request.getTauxTva())
                .build();
        produit = produitRepository.save(produit);
        historiqueService.enregistrer("PRODUIT", produit.getId(), "CREATION", "Création: " + produit.getNom());
        return toResponse(produit);
    }

    @Override
    public ProduitDTO.Response update(Long id, ProduitDTO.Request request) {
        Produit produit = getProduitOrThrow(id);
        if (!produit.getReference().equals(request.getReference()) &&
                produitRepository.existsByReference(request.getReference())) {
            throw new BusinessException("La référence '" + request.getReference() + "' est déjà utilisée");
        }
        produit.setReference(request.getReference());
        produit.setNom(request.getNom());
        produit.setDescription(request.getDescription());
        produit.setPrixUnitaire(request.getPrixUnitaire());
        produit.setStockDisponible(request.getStockDisponible());
        produit.setStockMinimum(request.getStockMinimum() != null ? request.getStockMinimum() : 0);
        produit.setCategorie(request.getCategorie());
        produit.setTauxTva(request.getTauxTva());
        produit = produitRepository.save(produit);
        historiqueService.enregistrer("PRODUIT", id, "MODIFICATION", "Modification du produit");
        return toResponse(produit);
    }

    @Override
    public void delete(Long id) {
        Produit produit = getProduitOrThrow(id);
        long usage = produitRepository.countUsageInCommandes(id);
        if (usage > 0) {
            throw new BusinessException("Impossible de supprimer: ce produit est utilisé dans " + usage + " commande(s)");
        }
        produitRepository.delete(produit);
        historiqueService.enregistrer("PRODUIT", id, "SUPPRESSION", "Suppression: " + produit.getNom());
    }

    @Override
    public void desactiver(Long id) {
        Produit produit = getProduitOrThrow(id);
        produit.setActif(false);
        produitRepository.save(produit);
        historiqueService.enregistrer("PRODUIT", id, "DESACTIVATION", "Désactivation du produit");
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProduitDTO.Response> rechercher(String search, Pageable pageable) {
        return produitRepository.rechercherProduits(search, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProduitDTO.Response> findStockBas() {
        return produitRepository.findProduitsStockBas().stream().map(this::toResponse).toList();
    }

    public Produit getProduitOrThrow(Long id) {
        return produitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit", id));
    }

    private ProduitDTO.Response toResponse(Produit p) {
        ProduitDTO.Response dto = new ProduitDTO.Response();
        dto.setId(p.getId());
        dto.setReference(p.getReference());
        dto.setNom(p.getNom());
        dto.setDescription(p.getDescription());
        dto.setPrixUnitaire(p.getPrixUnitaire());
        dto.setStockDisponible(p.getStockDisponible());
        dto.setStockMinimum(p.getStockMinimum());
        dto.setCategorie(p.getCategorie());
        dto.setActif(p.isActif());
        dto.setTauxTva(p.getTauxTva());
        dto.setStockBas(p.getStockDisponible() <= p.getStockMinimum());
        dto.setCreatedAt(p.getCreatedAt());
        dto.setUpdatedAt(p.getUpdatedAt());
        return dto;
    }
}
