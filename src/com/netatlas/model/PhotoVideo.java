package com.netatlas.model;

/**
 * Classe représentant une photo ou vidéo (type de ressource)
 */
public class PhotoVideo extends Ressource {
    private double tailleMo; // Taille en Mégaoctets
    private String cheminFichier;
    private boolean estVideo;

    public PhotoVideo() {
        super();
    }

    public PhotoVideo(String nom, double tailleMo, String cheminFichier, boolean estVideo) {
        super(nom);
        this.tailleMo = tailleMo;
        this.cheminFichier = cheminFichier;
        this.estVideo = estVideo;
    }

    public double getTailleMo() {
        return tailleMo;
    }

    public void setTailleMo(double tailleMo) {
        this.tailleMo = tailleMo;
    }

    public String getCheminFichier() {
        return cheminFichier;
    }

    public void setCheminFichier(String cheminFichier) {
        this.cheminFichier = cheminFichier;
    }

    public boolean isEstVideo() {
        return estVideo;
    }

    public void setEstVideo(boolean estVideo) {
        this.estVideo = estVideo;
    }

    @Override
    public String getType() {
        return estVideo ? "VIDEO" : "PHOTO";
    }

    @Override
    public String toString() {
        return "PhotoVideo{" +
                "id=" + id +
                ", nom='" + nom + '\'' +
                ", tailleMo=" + tailleMo +
                ", cheminFichier='" + cheminFichier + '\'' +
                ", estVideo=" + estVideo +
                '}';
    }
}
