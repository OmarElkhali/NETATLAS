package com.netatlas.model;

import java.util.Date;

/**
 * Classe représentant un avertissement donné par un modérateur à un membre
 */
public class Avertissement {
    private int id;
    private Membre membre;
    private Membre moderateur;
    private Publication publication;
    private String motif;
    private Date dateAvertissement;

    public Avertissement() {
        this.dateAvertissement = new Date();
    }

    public Avertissement(Membre membre, Membre moderateur, Publication publication, String motif) {
        this();
        this.membre = membre;
        this.moderateur = moderateur;
        this.publication = publication;
        this.motif = motif;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Membre getMembre() {
        return membre;
    }

    public void setMembre(Membre membre) {
        this.membre = membre;
    }

    public Membre getModerateur() {
        return moderateur;
    }

    public void setModerateur(Membre moderateur) {
        this.moderateur = moderateur;
    }

    public Publication getPublication() {
        return publication;
    }

    public void setPublication(Publication publication) {
        this.publication = publication;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public Date getDateAvertissement() {
        return dateAvertissement;
    }

    public void setDateAvertissement(Date dateAvertissement) {
        this.dateAvertissement = dateAvertissement;
    }

    @Override
    public String toString() {
        return "Avertissement{" +
                "id=" + id +
                ", membre=" + membre.getPrenom() + " " + membre.getNom() +
                ", moderateur=" + moderateur.getPrenom() + " " + moderateur.getNom() +
                ", motif='" + motif + '\'' +
                ", dateAvertissement=" + dateAvertissement +
                '}';
    }
}
