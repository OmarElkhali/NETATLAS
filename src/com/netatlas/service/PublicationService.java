package com.netatlas.service;

import com.netatlas.dao.PublicationDAO;
import com.netatlas.model.Publication;
import com.netatlas.model.TypeAmi;

import java.util.List;

/**
 * Service pour la gestion des publications
 */
public class PublicationService {
    
    private PublicationDAO publicationDAO;
    
    public PublicationService() {
        this.publicationDAO = new PublicationDAO();
    }
    
    /**
     * Publier un message
     */
    public boolean publierMessage(int auteurId, String nom, String contenu) {
        return publierMessage(auteurId, nom, contenu, TypeAmi.AMI_NORMAL);
    }
    
    /**
     * Publier un message avec une visibilité spécifique
     */
    public boolean publierMessage(int auteurId, String nom, String contenu, TypeAmi visibilite) {
        if (publicationDAO.publierMessage(auteurId, nom, contenu, visibilite)) {
            System.out.println("Message publié avec succès! Visible par: " + visibilite.getLibelle());
            return true;
        }
        System.out.println("Erreur lors de la publication du message.");
        return false;
    }
    
    /**
     * Publier une photo
     */
    public boolean publierPhoto(int auteurId, String nom, double tailleMo, String cheminFichier) {
        return publierPhoto(auteurId, nom, tailleMo, cheminFichier, TypeAmi.AMI_NORMAL);
    }
    
    /**
     * Publier une photo avec une visibilité spécifique
     */
    public boolean publierPhoto(int auteurId, String nom, double tailleMo, String cheminFichier, TypeAmi visibilite) {
        if (publicationDAO.publierPhotoVideo(auteurId, nom, tailleMo, cheminFichier, false, visibilite)) {
            System.out.println("Photo publiée avec succès! Visible par: " + visibilite.getLibelle());
            return true;
        }
        System.out.println("Erreur lors de la publication de la photo.");
        return false;
    }
    
    /**
     * Publier une vidéo
     */
    public boolean publierVideo(int auteurId, String nom, double tailleMo, String cheminFichier) {
        return publierVideo(auteurId, nom, tailleMo, cheminFichier, TypeAmi.AMI_NORMAL);
    }
    
    /**
     * Publier une vidéo avec une visibilité spécifique
     */
    public boolean publierVideo(int auteurId, String nom, double tailleMo, String cheminFichier, TypeAmi visibilite) {
        if (publicationDAO.publierPhotoVideo(auteurId, nom, tailleMo, cheminFichier, true, visibilite)) {
            System.out.println("Vidéo publiée avec succès! Visible par: " + visibilite.getLibelle());
            return true;
        }
        System.out.println("Erreur lors de la publication de la vidéo.");
        return false;
    }
    
    /**
     * Publier un lien web
     */
    public boolean publierLienWeb(int auteurId, String nom, String url) {
        return publierLienWeb(auteurId, nom, url, TypeAmi.AMI_NORMAL);
    }
    
    /**
     * Publier un lien web avec une visibilité spécifique
     */
    public boolean publierLienWeb(int auteurId, String nom, String url, TypeAmi visibilite) {
        if (publicationDAO.publierLienWeb(auteurId, nom, url, visibilite)) {
            System.out.println("Lien web publié avec succès! Visible par: " + visibilite.getLibelle());
            return true;
        }
        System.out.println("Erreur lors de la publication du lien web.");
        return false;
    }
    
    /**
     * Obtenir les publications d'un membre
     */
    public List<Publication> getPublicationsMembre(int membreId) {
        return publicationDAO.listerPublicationsMembre(membreId);
    }
    
    /**
     * Obtenir le fil d'actualités (publications des amis)
     */
    public List<Publication> getFilActualites(int membreId) {
        return publicationDAO.listerPublicationsVisibles(membreId);
    }
    
    /**
     * Obtenir toutes les publications (pour modérateur)
     */
    public List<Publication> getToutesPublications() {
        return publicationDAO.listerToutesPublications();
    }
    
    /**
     * Obtenir une publication par son ID
     */
    public Publication getPublicationParId(int id) {
        return publicationDAO.trouverParId(id);
    }
    
    /**
     * Supprimer une publication
     */
    public boolean supprimerPublication(int publicationId) {
        if (publicationDAO.supprimer(publicationId)) {
            System.out.println("Publication supprimée.");
            return true;
        }
        System.out.println("Erreur lors de la suppression de la publication.");
        return false;
    }
}
