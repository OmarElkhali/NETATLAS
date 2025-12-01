package com.netatlas.model;

/**
 * Classe représentant un message (type de ressource)
 */
public class Message extends Ressource {
    private String contenu;

    public Message() {
        super();
    }

    public Message(String nom, String contenu) {
        super(nom);
        this.contenu = contenu;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    @Override
    public String getType() {
        return "MESSAGE";
    }

    @Override
    public String toString() {
        return "Message{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", contenu='" + contenu + '\'' +
                '}';
    }
}
