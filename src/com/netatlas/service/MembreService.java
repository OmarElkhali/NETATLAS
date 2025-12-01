package com.netatlas.service;

import com.netatlas.dao.MembreDAO;
import com.netatlas.model.Membre;

import java.util.List;

/**
 * Service pour la gestion des membres
 */
public class MembreService {
    
    private MembreDAO membreDAO;
    
    public MembreService() {
        this.membreDAO = new MembreDAO();
    }
    
    /**
     * Inscrire un nouveau membre
     */
    public boolean inscrire(String email, String nom, String prenom, String motDePasse) {
        // Vérifier si l'email existe déjà
        if (membreDAO.trouverParEmail(email) != null) {
            System.out.println("Erreur: Un compte avec cet email existe déjà.");
            return false;
        }
        
        Membre membre = new Membre(email, nom, prenom, motDePasse);
        if (membreDAO.creer(membre)) {
            System.out.println("Inscription réussie! En attente de validation par l'administrateur.");
            return true;
        }
        return false;
    }
    
    /**
     * Connecter un membre
     */
    public Membre connecter(String email, String motDePasse) {
        Membre membre = membreDAO.authentifier(email, motDePasse);
        
        if (membre == null) {
            // Vérifier si le compte existe mais n'est pas validé
            Membre membreNonValide = membreDAO.trouverParEmail(email);
            if (membreNonValide != null && !membreNonValide.isEstValide()) {
                System.out.println("Votre compte est en attente de validation par l'administrateur.");
            } else {
                System.out.println("Email ou mot de passe incorrect.");
            }
            return null;
        }
        
        System.out.println("Connexion réussie! Bienvenue " + membre.getPrenom() + " " + membre.getNom());
        return membre;
    }
    
    /**
     * Rechercher des membres
     */
    public List<Membre> rechercherMembres(String recherche) {
        return membreDAO.rechercherMembres(recherche);
    }
    
    /**
     * Obtenir un membre par son ID
     */
    public Membre getMembreParId(int id) {
        return membreDAO.trouverParId(id);
    }
    
    /**
     * Mettre à jour le profil d'un membre
     */
    public boolean mettreAJourProfil(Membre membre) {
        return membreDAO.mettreAJour(membre);
    }
}
