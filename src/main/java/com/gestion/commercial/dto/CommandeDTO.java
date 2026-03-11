package com.gestion.commercial.dto;

import com.gestion.commercial.entity.StatutCommande;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class CommandeDTO {

    @Data
    public static class Request {
        @NotNull(message = "Le client est obligatoire")
        private Long clientId;

        private LocalDate dateLivraisonPrevue;

        @Size(max = 500)
        private String commentaire;

        @NotEmpty(message = "La commande doit avoir au moins une ligne")
        @Valid
        private List<LigneCommandeDTO.Request> lignes;
    }

    @Data
    public static class Response {
        private Long id;
        private String numero;
        private ClientDTO.Summary client;
        private LocalDate dateCommande;
        private LocalDate dateLivraisonPrevue;
        private LocalDate dateLivraisonEffective;
        private StatutCommande statut;
        private String statutLibelle;
        private BigDecimal montantHT;
        private BigDecimal montantTVA;
        private BigDecimal montantTTC;
        private String commentaire;
        private String validePar;
        private LocalDateTime dateValidation;
        private List<LigneCommandeDTO.Response> lignes;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    public static class Summary {
        private Long id;
        private String numero;
        private String clientNom;
        private LocalDate dateCommande;
        private StatutCommande statut;
        private BigDecimal montantTTC;
    }

    @Data
    public static class ChangerStatut {
        @NotNull
        private StatutCommande nouveauStatut;
        private String commentaire;
    }
}
