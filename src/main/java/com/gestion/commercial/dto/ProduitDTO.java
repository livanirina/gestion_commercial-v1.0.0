package com.gestion.commercial.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProduitDTO {

    @Data
    public static class Request {
        @NotBlank
        private String reference;

        @NotBlank @Size(min = 2, max = 200)
        private String nom;

        @Size(max = 1000)
        private String description;

        @NotNull
        @DecimalMin(value = "0.0", inclusive = false)
        private BigDecimal prixUnitaire;

        @NotNull @Min(0)
        private Integer stockDisponible;

        @Min(0)
        private Integer stockMinimum = 0;

        @Size(max = 100)
        private String categorie;

        @DecimalMin("0.0") @DecimalMax("100.0")
        private BigDecimal tauxTva = new BigDecimal("20.00");
    }

    @Data
    public static class Response {
        private Long id;
        private String reference;
        private String nom;
        private String description;
        private BigDecimal prixUnitaire;
        private Integer stockDisponible;
        private Integer stockMinimum;
        private String categorie;
        private boolean actif;
        private BigDecimal tauxTva;
        private boolean stockBas;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    public static class Summary {
        private Long id;
        private String reference;
        private String nom;
        private BigDecimal prixUnitaire;
        private Integer stockDisponible;
        private boolean actif;
    }
}
