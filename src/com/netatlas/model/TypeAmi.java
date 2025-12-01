package com.netatlas.model;

/**
 * Énumération des types d'amis
 */
public enum TypeAmi {
    AMI_NORMAL("Ami normal"),
    AMIS_PROCHES("Amis proches"),
    CONNAISSANCES("Connaissances"),
    FAMILLE("Famille");

    private final String libelle;

    TypeAmi(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
