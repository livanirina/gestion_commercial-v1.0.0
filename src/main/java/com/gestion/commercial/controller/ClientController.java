package com.gestion.commercial.controller;

import com.gestion.commercial.dto.ClientDTO;
import com.gestion.commercial.service.ClientService;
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
@RequestMapping("/api/clients")
@RequiredArgsConstructor
@Tag(name = "Clients", description = "CRUD des clients")
@SecurityRequirement(name = "bearerAuth")
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    @Operation(summary = "Lister tous les clients")
    public ResponseEntity<Page<ClientDTO.Response>> findAll(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(clientService.findAll(pageable));
    }

    @GetMapping("/actifs")
    @Operation(summary = "Lister les clients actifs")
    public ResponseEntity<Page<ClientDTO.Response>> findActifs(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(clientService.findActifs(pageable));
    }

    @GetMapping("/rechercher")
    @Operation(summary = "Rechercher des clients")
    public ResponseEntity<Page<ClientDTO.Response>> rechercher(
            @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(clientService.rechercher(q, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un client par son ID")
    public ResponseEntity<ClientDTO.Response> findById(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Créer un nouveau client")
    public ResponseEntity<ClientDTO.Response> create(@Valid @RequestBody ClientDTO.Request request) {
        return ResponseEntity.status(201).body(clientService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un client")
    public ResponseEntity<ClientDTO.Response> update(@PathVariable Long id,
                                                      @Valid @RequestBody ClientDTO.Request request) {
        return ResponseEntity.ok(clientService.update(id, request));
    }

    @PatchMapping("/{id}/desactiver")
    @Operation(summary = "Désactiver un client")
    public ResponseEntity<Void> desactiver(@PathVariable Long id) {
        clientService.desactiver(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un client (Admin uniquement)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        clientService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
