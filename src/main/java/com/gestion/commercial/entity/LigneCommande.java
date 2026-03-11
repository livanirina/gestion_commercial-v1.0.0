package com.gestion.commercial.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "lignes_commande")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneCommande extends BaseEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_id", nullable = false)
    private Commande commande;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "produit_id", nullable = false)
    private Produit produit;

    @NotNull
    @Min(value = 1, message = "La quantité doit être au moins 1")
    @Column(nullable = false)
    private Integer quantite;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixUnitaire;

    @DecimalMin(value = "0.0")
    @DecimalMax(value = "100.0")
    @Column(precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal remise = BigDecimal.ZERO;

    @Column(precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal tauxTva = new BigDecimal("20.00");

    public BigDecimal getMontantHT() {
        BigDecimal base = prixUnitaire.multiply(new BigDecimal(quantite));
        if (remise != null && remise.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal coefRemise = BigDecimal.ONE.subtract(remise.divide(new BigDecimal("100")));
            return base.multiply(coefRemise);
        }
        return base;
    }

    public BigDecimal getMontantTVA() {
        return getMontantHT().multiply(tauxTva.divide(new BigDecimal("100")));
    }

    public BigDecimal getMontantTTC() {
        return getMontantHT().add(getMontantTVA());
    }
}
