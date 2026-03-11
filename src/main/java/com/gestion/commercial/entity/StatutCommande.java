package com.gestion.commercial.entity;

public enum StatutCommande {
    EN_ATTENTE("En attente"),
    EN_COURS("En cours de traitement"),
    VALIDEE("Validée"),
    EXPEDIEE("Expédiée"),
    LIVREE("Livrée"),
    ANNULEE("Annulée"),
    RETOURNEE("Retournée");

    private final String libelle;

    StatutCommande(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
