package com.gestion.commercial.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "commandes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Commande extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String numero;

    @NotNull(message = "Le client est obligatoire")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(nullable = false)
    @Builder.Default
    private LocalDate dateCommande = LocalDate.now();

    private LocalDate dateLivraisonPrevue;

    private LocalDate dateLivraisonEffective;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatutCommande statut = StatutCommande.EN_ATTENTE;

    @Column(precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal montantHT = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal montantTVA = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal montantTTC = BigDecimal.ZERO;

    @Column(length = 500)
    private String commentaire;

    private String validePar;

    private java.time.LocalDateTime dateValidation;

    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LigneCommande> lignesCommande = new ArrayList<>();

    @OneToOne(mappedBy = "commande", cascade = CascadeType.ALL)
    private Facture facture;

    public void calculerMontants() {
        this.montantHT = lignesCommande.stream()
                .map(LigneCommande::getMontantHT)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.montantTVA = lignesCommande.stream()
                .map(LigneCommande::getMontantTVA)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.montantTTC = montantHT.add(montantTVA);
    }
}
