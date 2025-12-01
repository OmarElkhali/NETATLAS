package com.netatlas.service;

import com.netatlas.dao.AvertissementDAO;
import com.netatlas.dao.MembreDAO;
import com.netatlas.model.Avertissement;
import com.netatlas.model.Membre;
import com.netatlas.model.Publication;

import java.util.List;

/**
 * Service pour les fonctionnalités modérateur
 */
public class ModerateurService {
    
    private AvertissementDAO avertissementDAO;
    private MembreDAO membreDAO;
    private PublicationService publicationService;
    
    public ModerateurService() {
        this.avertissementDAO = new AvertissementDAO();
        this.membreDAO = new MembreDAO();
        this.publicationService = new PublicationService();
    }
    
    /**
     * Consulter toutes les publications
     */
    public List<Publication> consulterPublications() {
        return publicationService.getToutesPublications();
    }
    
    /**
     * Avertir un membre pour contenu non conforme
     */
    public boolean avertirMembre(int membreId, int moderateurId, int publicationId, String motif) {
        if (avertissementDAO.creer(membreId, moderateurId, publicationId, motif)) {
            System.out.println("Avertissement envoyé au membre.");
            
            // Vérifier si le membre doit être supprimé
            if (avertissementDAO.doitEtreSupprime(membreId)) {
                System.out.println("Le membre a atteint 3 avertissements. Le compte sera supprimé.");
                membreDAO.supprimer(membreId);
                System.out.println("Compte du membre supprimé.");
            } else {
                int nbAvertissements = avertissementDAO.compterAvertissements(membreId);
                System.out.println("Nombre d'avertissements du membre: " + nbAvertissements + "/3");
            }
            return true;
        }
        System.out.println("Erreur lors de l'envoi de l'avertissement.");
        return false;
    }
    
    /**
     * Consulter les avertissements d'un membre
     */
    public List<Avertissement> consulterAvertissements(int membreId) {
        return avertissementDAO.listerParMembre(membreId);
    }
    
    /**
     * Supprimer une publication inappropriée
     */
    public boolean supprimerPublication(int publicationId) {
        return publicationService.supprimerPublication(publicationId);
    }
}
