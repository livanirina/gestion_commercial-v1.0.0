package com.gestion.commercial.dto;

import com.gestion.commercial.entity.StatutFacture;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class FactureDTO {

    @Data
    public static class Request {
        @NotNull
        private Long commandeId;

        @NotNull
        private LocalDate dateEcheance;

        @Size(max = 500)
        private String notes;

        private String modePaiement;
    }

    @Data
    public static class Response {
        private Long id;
        private String numero;
        private CommandeDTO.Summary commande;
        private LocalDate dateFacture;
        private LocalDate dateEcheance;
        private LocalDate datePaiement;
        private StatutFacture statut;
        private String statutLibelle;
        private BigDecimal montantHT;
        private BigDecimal montantTVA;
        private BigDecimal montantTTC;
        private BigDecimal montantPaye;
        private BigDecimal montantRestant;
        private String modePaiement;
        private String notes;
        private LocalDateTime createdAt;
    }

    @Data
    public static class Paiement {
        @NotNull @DecimalMin("0.01")
        private BigDecimal montant;

        @NotBlank
        private String modePaiement;

        private LocalDate datePaiement;
    }
}
