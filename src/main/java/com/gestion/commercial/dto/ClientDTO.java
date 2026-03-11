package com.gestion.commercial.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

public class ClientDTO {

    @Data
    public static class Request {
        @NotBlank(message = "Le nom est obligatoire")
        @Size(min = 2, max = 100)
        private String nom;

        @NotBlank(message = "Le prénom est obligatoire")
        @Size(min = 2, max = 100)
        private String prenom;

        @NotBlank(message = "L'email est obligatoire")
        @Email
        private String email;

        @Pattern(regexp = "^[+]?[0-9]{8,15}$", message = "Numéro invalide")
        private String telephone;

        @Size(max = 255)
        private String adresse;

        @Size(max = 100)
        private String ville;

        @Size(max = 20)
        private String codePostal;

        @Size(max = 100)
        private String pays;
    }

    @Data
    public static class Response {
        private Long id;
        private String nom;
        private String prenom;
        private String email;
        private String telephone;
        private String adresse;
        private String ville;
        private String codePostal;
        private String pays;
        private boolean actif;
        private long nombreCommandes;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    public static class Summary {
        private Long id;
        private String nom;
        private String prenom;
        private String email;
        private boolean actif;
    }
}
