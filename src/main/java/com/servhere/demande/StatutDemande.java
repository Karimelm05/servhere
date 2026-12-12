package com.servhere.demande;

public enum StatutDemande {
    EN_ATTENTE("En attente"),
    ACCEPTEE("Acceptée"),
    REFUSEE("Refusée"),
    TERMINEE("Terminée");

    private final String libelle;

    StatutDemande(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }
}
