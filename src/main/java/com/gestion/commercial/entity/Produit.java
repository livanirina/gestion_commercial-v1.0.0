package com.gestion.commercial.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "produits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Produit extends BaseEntity {

    @NotBlank(message = "La référence est obligatoire")
    @Column(unique = true, nullable = false)
    private String reference;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(min = 2, max = 200)
    @Column(nullable = false)
    private String nom;

    @Size(max = 1000)
    private String description;

    @NotNull(message = "Le prix unitaire est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false, message = "Le prix doit être positif")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixUnitaire;

    @NotNull(message = "La quantité en stock est obligatoire")
    @Min(value = 0, message = "Le stock ne peut pas être négatif")
    @Column(nullable = false)
    private Integer stockDisponible;

    @Min(value = 0)
    @Column(nullable = false)
    @Builder.Default
    private Integer stockMinimum = 0;

    @Size(max = 100)
    private String categorie;

    @Column(nullable = false)
    @Builder.Default
    private boolean actif = true;

    @DecimalMin(value = "0.0")
    @DecimalMax(value = "100.0")
    @Column(precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal tauxTva = new BigDecimal("20.00");

    @OneToMany(mappedBy = "produit", fetch = FetchType.LAZY)
    @Builder.Default
    private List<LigneCommande> lignesCommande = new ArrayList<>();
}
