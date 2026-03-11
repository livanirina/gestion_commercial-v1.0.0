package com.gestion.commercial.entity;

public enum StatutFacture {
    BROUILLON("Brouillon"),
    EMISE("Émise"),
    ENVOYEE("Envoyée"),
    PAYEE("Payée"),
    EN_RETARD("En retard"),
    ANNULEE("Annulée");

    private final String libelle;

    StatutFacture(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
