package com.netatlas.service;

import com.netatlas.dao.AmitieDAO;
import com.netatlas.model.Membre;
import com.netatlas.model.TypeAmi;

import java.util.List;

/**
 * Service pour la gestion des relations d'amitié
 */
public class AmitieService {
    
    private AmitieDAO amitieDAO;
    
    public AmitieService() {
        this.amitieDAO = new AmitieDAO();
    }
    
    /**
     * Inviter un membre à devenir ami
     */
    public boolean inviterAmi(int expediteurId, int destinataireId) {
        return inviterAmi(expediteurId, destinataireId, TypeAmi.AMI_NORMAL);
    }
    
    /**
     * Inviter un membre à devenir ami avec un type spécifique
     */
    public boolean inviterAmi(int expediteurId, int destinataireId, TypeAmi typeAmi) {
        // Vérifier qu'ils ne sont pas déjà amis
        if (amitieDAO.sontAmis(expediteurId, destinataireId)) {
            System.out.println("Vous êtes déjà amis avec ce membre.");
            return false;
        }
        
        if (amitieDAO.envoyerInvitation(expediteurId, destinataireId, typeAmi)) {
            System.out.println("Invitation d'amitié envoyée!");
            return true;
        }
        System.out.println("Erreur lors de l'envoi de l'invitation.");
        return false;
    }
    
    /**
     * Accepter une invitation d'amitié
     */
    public boolean accepterInvitation(int invitationId) {
        if (amitieDAO.accepterInvitation(invitationId)) {
            System.out.println("Invitation acceptée! Vous êtes maintenant amis.");
            return true;
        }
        System.out.println("Erreur lors de l'acceptation de l'invitation.");
        return false;
    }
    
    /**
     * Refuser une invitation d'amitié
     */
    public boolean refuserInvitation(int invitationId) {
        if (amitieDAO.refuserInvitation(invitationId)) {
            System.out.println("Invitation refusée.");
            return true;
        }
        System.out.println("Erreur lors du refus de l'invitation.");
        return false;
    }
    
    /**
     * Lister les invitations reçues
     */
    public List<Object[]> listerInvitationsRecues(int membreId) {
        return amitieDAO.listerInvitationsRecues(membreId);
    }
    
    /**
     * Retirer un ami
     */
    public boolean retirerAmi(int membreId, int amiId) {
        if (amitieDAO.retirerAmi(membreId, amiId)) {
            System.out.println("Ami retiré de votre liste.");
            return true;
        }
        System.out.println("Erreur lors du retrait de l'ami.");
        return false;
    }
    
    /**
     * Lister tous les amis d'un membre
     */
    public List<Membre> listerAmis(int membreId) {
        return amitieDAO.listerAmis(membreId);
    }
    
    /**
     * Lister les amis par type
     */
    public List<Membre> listerAmisParType(int membreId, TypeAmi typeAmi) {
        return amitieDAO.listerAmisParType(membreId, typeAmi);
    }
    
    /**
     * Modifier le type d'amitié avec un ami
     */
    public boolean modifierTypeAmitie(int membreId, int amiId, TypeAmi nouveauType) {
        if (amitieDAO.modifierTypeAmitie(membreId, amiId, nouveauType)) {
            System.out.println("Type d'amitié modifié en: " + nouveauType.getLibelle());
            return true;
        }
        System.out.println("Erreur lors de la modification du type d'amitié.");
        return false;
    }
    
    /**
     * Obtenir le type d'amitié avec un ami
     */
    public TypeAmi getTypeAmitie(int membreId, int amiId) {
        return amitieDAO.getTypeAmitie(membreId, amiId);
    }
    
    /**
     * Vérifier si deux membres sont amis
     */
    public boolean sontAmis(int membreId1, int membreId2) {
        return amitieDAO.sontAmis(membreId1, membreId2);
    }
}
