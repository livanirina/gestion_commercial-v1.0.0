package com.gestion.commercial.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "factures")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Facture extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String numero;

    @NotNull
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "commande_id", nullable = false, unique = true)
    private Commande commande;

    @Column(nullable = false)
    @Builder.Default
    private LocalDate dateFacture = LocalDate.now();

    @Column(nullable = false)
    private LocalDate dateEcheance;

    private LocalDate datePaiement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatutFacture statut = StatutFacture.BROUILLON;

    @Column(precision = 10, scale = 2)
    private BigDecimal montantHT;

    @Column(precision = 10, scale = 2)
    private BigDecimal montantTVA;

    @Column(precision = 10, scale = 2)
    private BigDecimal montantTTC;

    @Column(precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal montantPaye = BigDecimal.ZERO;

    private String modePaiement;

    @Column(length = 500)
    private String notes;

    public BigDecimal getMontantRestant() {
        if (montantTTC == null) return BigDecimal.ZERO;
        return montantTTC.subtract(montantPaye != null ? montantPaye : BigDecimal.ZERO);
    }
}
