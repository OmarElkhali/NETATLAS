package com.netatlas.model;

import java.util.Date;

/**
 * Classe représentant une relation d'amitié entre deux membres
 */
public class Amitie {
    private int id;
    private Membre membre1;
    private Membre membre2;
    private TypeAmi typeAmi;
    private boolean acceptee;
    private Date dateCreation;

    public Amitie() {
        this.acceptee = false;
        this.dateCreation = new Date();
        this.typeAmi = TypeAmi.AMI_NORMAL;
    }

    public Amitie(Membre membre1, Membre membre2) {
        this();
        this.membre1 = membre1;
        this.membre2 = membre2;
    }

    public Amitie(Membre membre1, Membre membre2, TypeAmi typeAmi) {
        this(membre1, membre2);
        this.typeAmi = typeAmi;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Membre getMembre1() {
        return membre1;
    }

    public void setMembre1(Membre membre1) {
        this.membre1 = membre1;
    }

    public Membre getMembre2() {
        return membre2;
    }

    public void setMembre2(Membre membre2) {
        this.membre2 = membre2;
    }

    public TypeAmi getTypeAmi() {
        return typeAmi;
    }

    public void setTypeAmi(TypeAmi typeAmi) {
        this.typeAmi = typeAmi;
    }

    public boolean isAcceptee() {
        return acceptee;
    }

    public void setAcceptee(boolean acceptee) {
        this.acceptee = acceptee;
    }

    public Date getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(Date dateCreation) {
        this.dateCreation = dateCreation;
    }

    @Override
    public String toString() {
        return "Amitie{" +
                "id=" + id +
                ", membre1=" + membre1.getPrenom() + " " + membre1.getNom() +
                ", membre2=" + membre2.getPrenom() + " " + membre2.getNom() +
                ", typeAmi=" + typeAmi +
                ", acceptee=" + acceptee +
                ", dateCreation=" + dateCreation +
                '}';
    }
}
