package com.netatlas.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe représentant un membre du réseau social netAtlas
 */
public class Membre {
    private int id;
    private String email;
    private String nom;
    private String prenom;
    private String motDePasse;
    private boolean estValide; // Validé par l'administrateur
    private int nombreAvertissements;
    private List<Membre> amis;

    public Membre() {
        this.amis = new ArrayList<>();
        this.estValide = false;
        this.nombreAvertissements = 0;
    }

    public Membre(String email, String nom, String prenom, String motDePasse) {
        this();
        this.email = email;
        this.nom = nom;
        this.prenom = prenom;
        this.motDePasse = motDePasse;
    }

    public Membre(int id, String email, String nom, String prenom, String motDePasse, boolean estValide, int nombreAvertissements) {
        this(email, nom, prenom, motDePasse);
        this.id = id;
        this.estValide = estValide;
        this.nombreAvertissements = nombreAvertissements;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public boolean isEstValide() {
        return estValide;
    }

    public void setEstValide(boolean estValide) {
        this.estValide = estValide;
    }

    public int getNombreAvertissements() {
        return nombreAvertissements;
    }

    public void setNombreAvertissements(int nombreAvertissements) {
        this.nombreAvertissements = nombreAvertissements;
    }

    public List<Membre> getAmis() {
        return amis;
    }

    public void setAmis(List<Membre> amis) {
        this.amis = amis;
    }

    public void ajouterAmi(Membre ami) {
        if (!this.amis.contains(ami)) {
            this.amis.add(ami);
        }
    }

    public void retirerAmi(Membre ami) {
        this.amis.remove(ami);
    }

    public void incrementerAvertissement() {
        this.nombreAvertissements++;
    }

    @Override
    public String toString() {
        return "Membre{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", estValide=" + estValide +
                ", nombreAvertissements=" + nombreAvertissements +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Membre membre = (Membre) obj;
        return id == membre.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
