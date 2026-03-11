package com.gestion.commercial.controller;

import com.gestion.commercial.dto.FactureDTO;
import com.gestion.commercial.entity.StatutFacture;
import com.gestion.commercial.service.FactureService;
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
@RequestMapping("/api/factures")
@RequiredArgsConstructor
@Tag(name = "Factures", description = "Gestion des factures")
@SecurityRequirement(name = "bearerAuth")
public class FactureController {

    private final FactureService factureService;

    @GetMapping
    public ResponseEntity<Page<FactureDTO.Response>> findAll(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(factureService.findAll(pageable));
    }

    @GetMapping("/en-retard")
    @Operation(summary = "Factures en retard de paiement")
    public ResponseEntity<List<FactureDTO.Response>> findEnRetard() {
        return ResponseEntity.ok(factureService.findEnRetard());
    }

    @GetMapping("/statut/{statut}")
    public ResponseEntity<Page<FactureDTO.Response>> findByStatut(@PathVariable StatutFacture statut,
                                                                   @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(factureService.findByStatut(statut, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactureDTO.Response> findById(@PathVariable Long id) {
        return ResponseEntity.ok(factureService.findById(id));
    }

    @GetMapping("/commande/{commandeId}")
    public ResponseEntity<FactureDTO.Response> findByCommande(@PathVariable Long commandeId) {
        return ResponseEntity.ok(factureService.findByCommande(commandeId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Générer une facture depuis une commande validée")
    public ResponseEntity<FactureDTO.Response> create(@Valid @RequestBody FactureDTO.Request request) {
        return ResponseEntity.status(201).body(factureService.create(request));
    }

    @PatchMapping("/{id}/emettre")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Émettre une facture brouillon")
    public ResponseEntity<FactureDTO.Response> emettre(@PathVariable Long id) {
        return ResponseEntity.ok(factureService.emettre(id));
    }

    @PatchMapping("/{id}/paiement")
    @Operation(summary = "Enregistrer un paiement")
    public ResponseEntity<FactureDTO.Response> enregistrerPaiement(@PathVariable Long id,
                                                                     @Valid @RequestBody FactureDTO.Paiement paiement) {
        return ResponseEntity.ok(factureService.enregistrerPaiement(id, paiement));
    }

    @PatchMapping("/{id}/annuler")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Annuler une facture")
    public ResponseEntity<Void> annuler(@PathVariable Long id) {
        factureService.annuler(id);
        return ResponseEntity.noContent().build();
    }
}
