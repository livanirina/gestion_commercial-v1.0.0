package com.gestion.commercial.controller;

import com.gestion.commercial.dto.ProduitDTO;
import com.gestion.commercial.service.ProduitService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produits")
@RequiredArgsConstructor
@Tag(name = "Produits", description = "CRUD des produits")
@SecurityRequirement(name = "bearerAuth")
public class ProduitController {

    private final ProduitService produitService;

    @GetMapping
    @Operation(summary = "Lister tous les produits")
    public ResponseEntity<Page<ProduitDTO.Response>> findAll(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(produitService.findAll(pageable));
    }

    @GetMapping("/actifs")
    @Operation(summary = "Lister les produits actifs")
    public ResponseEntity<Page<ProduitDTO.Response>> findActifs(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(produitService.findActifs(pageable));
    }

    @GetMapping("/stock-bas")
    @Operation(summary = "Produits avec stock bas")
    public ResponseEntity<List<ProduitDTO.Response>> findStockBas() {
        return ResponseEntity.ok(produitService.findStockBas());
    }

    @GetMapping("/rechercher")
    @Operation(summary = "Rechercher des produits")
    public ResponseEntity<Page<ProduitDTO.Response>> rechercher(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(produitService.rechercher(q, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un produit par ID")
    public ResponseEntity<ProduitDTO.Response> findById(@PathVariable Long id) {
        return ResponseEntity.ok(produitService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Créer un produit")
    public ResponseEntity<ProduitDTO.Response> create(@Valid @RequestBody ProduitDTO.Request request) {
        return ResponseEntity.status(201).body(produitService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Modifier un produit")
    public ResponseEntity<ProduitDTO.Response> update(@PathVariable Long id,
                                                       @Valid @RequestBody ProduitDTO.Request request) {
        return ResponseEntity.ok(produitService.update(id, request));
    }

    @PatchMapping("/{id}/desactiver")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Désactiver un produit")
    public ResponseEntity<Void> desactiver(@PathVariable Long id) {
        produitService.desactiver(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un produit (Admin)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        produitService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
