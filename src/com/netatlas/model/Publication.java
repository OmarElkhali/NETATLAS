package com.netatlas.model;

import java.util.Date;

/**
 * Classe représentant une publication de contenu par un membre
 */
public class Publication {
    private int id;
    private Membre auteur;
    private Ressource ressource;
    private Date datePublication;
    private TypeAmi visibilite; // Type d'amis autorisés à voir cette publication

    public Publication() {
        this.datePublication = new Date();
        this.visibilite = TypeAmi.AMI_NORMAL; // Visible par tous les amis par défaut
    }

    public Publication(Membre auteur, Ressource ressource) {
        this();
        this.auteur = auteur;
        this.ressource = ressource;
    }

    public Publication(Membre auteur, Ressource ressource, TypeAmi visibilite) {
        this(auteur, ressource);
        this.visibilite = visibilite;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Membre getAuteur() {
        return auteur;
    }

    public void setAuteur(Membre auteur) {
        this.auteur = auteur;
    }

    public Ressource getRessource() {
        return ressource;
    }

    public void setRessource(Ressource ressource) {
        this.ressource = ressource;
    }

    public Date getDatePublication() {
        return datePublication;
    }

    public void setDatePublication(Date datePublication) {
        this.datePublication = datePublication;
    }

    public TypeAmi getVisibilite() {
        return visibilite;
    }

    public void setVisibilite(TypeAmi visibilite) {
        this.visibilite = visibilite;
    }

    @Override
    public String toString() {
        return "Publication{" +
                "id=" + id +
                ", auteur=" + auteur.getPrenom() + " " + auteur.getNom() +
                ", ressource=" + ressource +
                ", datePublication=" + datePublication +
                ", visibilite=" + visibilite +
                '}';
    }
}
