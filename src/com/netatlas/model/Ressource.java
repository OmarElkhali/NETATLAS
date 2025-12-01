package com.netatlas.model;

/**
 * Classe abstraite représentant une ressource
 */
public abstract class Ressource {
    protected int id;
    protected String nom;

    public Ressource() {
    }

    public Ressource(String nom) {
        this.nom = nom;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public abstract String getType();

    @Override
    public String toString() {
        return "Ressource{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                '}';
    }
}
