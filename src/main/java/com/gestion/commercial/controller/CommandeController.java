package com.gestion.commercial.controller;

import com.gestion.commercial.dto.CommandeDTO;
import com.gestion.commercial.entity.StatutCommande;
import com.gestion.commercial.service.CommandeService;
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

@RestController
@RequestMapping("/api/commandes")
@RequiredArgsConstructor
@Tag(name = "Commandes", description = "Gestion des commandes")
@SecurityRequirement(name = "bearerAuth")
public class CommandeController {

    private final CommandeService commandeService;

    @GetMapping
    public ResponseEntity<Page<CommandeDTO.Response>> findAll(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(commandeService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommandeDTO.Response> findById(@PathVariable Long id) {
        return ResponseEntity.ok(commandeService.findById(id));
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<Page<CommandeDTO.Response>> findByClient(@PathVariable Long clientId,
                                                                    @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(commandeService.findByClient(clientId, pageable));
    }

    @GetMapping("/statut/{statut}")
    public ResponseEntity<Page<CommandeDTO.Response>> findByStatut(@PathVariable StatutCommande statut,
                                                                    @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(commandeService.findByStatut(statut, pageable));
    }

    @PostMapping
    @Operation(summary = "Créer une commande")
    public ResponseEntity<CommandeDTO.Response> create(@Valid @RequestBody CommandeDTO.Request request) {
        return ResponseEntity.status(201).body(commandeService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une commande (EN_ATTENTE seulement)")
    public ResponseEntity<CommandeDTO.Response> update(@PathVariable Long id,
                                                        @Valid @RequestBody CommandeDTO.Request request) {
        return ResponseEntity.ok(commandeService.update(id, request));
    }

    @PatchMapping("/{id}/statut")
    @Operation(summary = "Changer le statut d'une commande")
    public ResponseEntity<CommandeDTO.Response> changerStatut(@PathVariable Long id,
                                                               @Valid @RequestBody CommandeDTO.ChangerStatut request) {
        return ResponseEntity.ok(commandeService.changerStatut(id, request));
    }

    @PatchMapping("/{id}/valider")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Valider une commande (décrémente le stock)")
    public ResponseEntity<CommandeDTO.Response> valider(@PathVariable Long id) {
        return ResponseEntity.ok(commandeService.valider(id));
    }

    @PatchMapping("/{id}/annuler")
    @Operation(summary = "Annuler une commande")
    public ResponseEntity<Void> annuler(@PathVariable Long id, @RequestParam(required = false) String raison) {
        commandeService.annuler(id, raison != null ? raison : "Annulation demandée");
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer une commande (Admin, EN_ATTENTE ou ANNULEE)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        commandeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
