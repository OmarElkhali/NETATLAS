package com.netatlas.service;

import com.netatlas.dao.MembreDAO;
import com.netatlas.dao.AvertissementDAO;
import com.netatlas.model.Membre;

import java.util.List;

/**
 * Service pour les fonctionnalités administrateur
 */
public class AdminService {
    
    private MembreDAO membreDAO;
    private AvertissementDAO avertissementDAO;
    
    public AdminService() {
        this.membreDAO = new MembreDAO();
        this.avertissementDAO = new AvertissementDAO();
    }
    
    /**
     * Lister les membres en attente de validation
     */
    public List<Membre> listerMembresEnAttente() {
        return membreDAO.listerMembresEnAttente();
    }
    
    /**
     * Valider l'inscription d'un membre
     */
    public boolean validerInscription(int membreId) {
        if (membreDAO.validerInscription(membreId)) {
            System.out.println("Membre validé avec succès!");
            return true;
        }
        System.out.println("Erreur lors de la validation du membre.");
        return false;
    }
    
    /**
     * Supprimer un membre
     */
    public boolean supprimerMembre(int membreId) {
        if (membreDAO.supprimer(membreId)) {
            System.out.println("Membre supprimé avec succès!");
            return true;
        }
        System.out.println("Erreur lors de la suppression du membre.");
        return false;
    }
    
    /**
     * Lister tous les membres
     */
    public List<Membre> listerTousMembres() {
        return membreDAO.listerTous();
    }
    
    /**
     * Vérifier et supprimer les membres avec 3 avertissements
     */
    public void verifierEtSupprimerMembresAvertis() {
        List<Membre> membres = membreDAO.listerTous();
        for (Membre membre : membres) {
            if (avertissementDAO.doitEtreSupprime(membre.getId())) {
                System.out.println("Le membre " + membre.getPrenom() + " " + membre.getNom() + 
                                 " a atteint 3 avertissements. Suppression du compte...");
                supprimerMembre(membre.getId());
            }
        }
    }
}
