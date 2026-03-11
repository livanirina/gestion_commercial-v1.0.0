package com.gestion.commercial.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

public class LigneCommandeDTO {

    @Data
    public static class Request {
        @NotNull
        private Long produitId;

        @NotNull @Min(1)
        private Integer quantite;

        @DecimalMin("0.0") @DecimalMax("100.0")
        private BigDecimal remise = BigDecimal.ZERO;
    }

    @Data
    public static class Response {
        private Long id;
        private ProduitDTO.Summary produit;
        private Integer quantite;
        private BigDecimal prixUnitaire;
        private BigDecimal remise;
        private BigDecimal tauxTva;
        private BigDecimal montantHT;
        private BigDecimal montantTVA;
        private BigDecimal montantTTC;
    }
}
