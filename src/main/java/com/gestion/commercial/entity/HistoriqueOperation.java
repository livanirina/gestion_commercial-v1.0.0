package com.gestion.commercial.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "historique_operations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistoriqueOperation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String typeEntite;

    private Long entiteId;

    @Column(nullable = false)
    private String operation;

    @Column(length = 1000)
    private String details;

    private String utilisateur;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime dateOperation = LocalDateTime.now();
}
