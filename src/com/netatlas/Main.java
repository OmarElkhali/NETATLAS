package com.netatlas;

import com.netatlas.db.DatabaseConnection;
import com.netatlas.model.*;
import com.netatlas.service.*;

import java.util.List;
import java.util.Scanner;

/**
 * Classe principale de l'application netAtlas
 * Interface console pour tester les fonctionnalités
 */
public class Main {
    
    private static Scanner scanner = new Scanner(System.in);
    private static MembreService membreService = new MembreService();
    private static AmitieService amitieService = new AmitieService();
    private static PublicationService publicationService = new PublicationService();
    private static AdminService adminService = new AdminService();
    private static ModerateurService moderateurService = new ModerateurService();
    
    private static Membre membreConnecte = null;
    
    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    Bienvenue sur netAtlas                    ║");
        System.out.println("║              Réseau Social - Version Console                 ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
        
        // Tester la connexion à la base de données
        if (!DatabaseConnection.getInstance().testConnection()) {
            System.out.println("⚠ Impossible de se connecter à la base de données.");
            System.out.println("Vérifiez que MySQL est démarré et que la base 'netatlas' existe.");
            System.out.println("Exécutez le script sql/create_database.sql pour créer la base.");
            return;
        }
        
        boolean continuer = true;
        while (continuer) {
            if (membreConnecte == null) {
                continuer = menuPrincipal();
            } else {
                continuer = menuMembre();
            }
        }
        
        DatabaseConnection.getInstance().closeConnection();
        System.out.println("\nMerci d'avoir utilisé netAtlas. À bientôt!");
    }
    
    private static boolean menuPrincipal() {
        System.out.println("\n═══════════════ MENU PRINCIPAL ═══════════════");
        System.out.println("1. S'inscrire");
        System.out.println("2. Se connecter");
        System.out.println("3. Quitter");
        System.out.print("Votre choix: ");
        
        int choix = lireEntier();
        
        switch (choix) {
            case 1:
                inscription();
                break;
            case 2:
                connexion();
                break;
            case 3:
                return false;
            default:
                System.out.println("Choix invalide.");
        }
        return true;
    }
    
    private static boolean menuMembre() {
        System.out.println("\n═══════════════ MENU MEMBRE ═══════════════");
        System.out.println("Connecté en tant que: " + membreConnecte.getPrenom() + " " + membreConnecte.getNom());
        System.out.println("─────────────────────────────────────────────");
        System.out.println("1. Rechercher un membre");
        System.out.println("2. Gérer mes amis");
        System.out.println("3. Publier du contenu");
        System.out.println("4. Voir mes publications");
        System.out.println("5. Voir le fil d'actualités");
        System.out.println("6. Voir mes invitations");
        System.out.println("7. Administration (si admin)");
        System.out.println("8. Modération (si modérateur)");
        System.out.println("9. Se déconnecter");
        System.out.println("0. Quitter");
        System.out.print("Votre choix: ");
        
        int choix = lireEntier();
        
        switch (choix) {
            case 1:
                rechercherMembre();
                break;
            case 2:
                menuAmis();
                break;
            case 3:
                menuPublication();
                break;
            case 4:
                afficherMesPublications();
                break;
            case 5:
                afficherFilActualites();
                break;
            case 6:
                gererInvitations();
                break;
            case 7:
                menuAdmin();
                break;
            case 8:
                menuModerateur();
                break;
            case 9:
                membreConnecte = null;
                System.out.println("Déconnexion réussie.");
                break;
            case 0:
                return false;
            default:
                System.out.println("Choix invalide.");
        }
        return true;
    }
    
    private static void inscription() {
        System.out.println("\n═══════════════ INSCRIPTION ═══════════════");
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Nom: ");
        String nom = scanner.nextLine();
        System.out.print("Prénom: ");
        String prenom = scanner.nextLine();
        System.out.print("Mot de passe: ");
        String motDePasse = scanner.nextLine();
        
        membreService.inscrire(email, nom, prenom, motDePasse);
    }
    
    private static void connexion() {
        System.out.println("\n═══════════════ CONNEXION ═══════════════");
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Mot de passe: ");
        String motDePasse = scanner.nextLine();
        
        membreConnecte = membreService.connecter(email, motDePasse);
    }
    
    private static void rechercherMembre() {
        System.out.println("\n═══════════════ RECHERCHE DE MEMBRE ═══════════════");
        System.out.print("Entrez le nom, prénom ou email: ");
        String recherche = scanner.nextLine();
        
        List<Membre> resultats = membreService.rechercherMembres(recherche);
        
        if (resultats.isEmpty()) {
            System.out.println("Aucun membre trouvé.");
        } else {
            System.out.println("\nRésultats de la recherche:");
            for (int i = 0; i < resultats.size(); i++) {
                Membre m = resultats.get(i);
                System.out.println((i + 1) + ". " + m.getPrenom() + " " + m.getNom() + " (" + m.getEmail() + ")");
            }
            
            System.out.print("\nVoulez-vous envoyer une invitation d'amitié? (oui/non): ");
            String reponse = scanner.nextLine();
            
            if (reponse.equalsIgnoreCase("oui")) {
                System.out.print("Numéro du membre: ");
                int num = lireEntier();
                if (num > 0 && num <= resultats.size()) {
                    Membre membreChoisi = resultats.get(num - 1);
                    
                    System.out.println("\nChoisir le type d'amitié:");
                    System.out.println("1. Ami normal");
                    System.out.println("2. Amis proches");
                    System.out.println("3. Connaissances");
                    System.out.println("4. Famille");
                    System.out.print("Votre choix: ");
                    int typeChoix = lireEntier();
                    
                    TypeAmi typeAmi = getTypeAmiFromChoix(typeChoix);
                    amitieService.inviterAmi(membreConnecte.getId(), membreChoisi.getId(), typeAmi);
                }
            }
        }
    }
    
    private static void menuAmis() {
        System.out.println("\n═══════════════ GESTION DES AMIS ═══════════════");
        System.out.println("1. Voir ma liste d'amis");
        System.out.println("2. Voir amis par type");
        System.out.println("3. Modifier le type d'un ami");
        System.out.println("4. Retirer un ami");
        System.out.println("5. Retour");
        System.out.print("Votre choix: ");
        
        int choix = lireEntier();
        
        switch (choix) {
            case 1:
                afficherListeAmis();
                break;
            case 2:
                afficherAmisParType();
                break;
            case 3:
                modifierTypeAmi();
                break;
            case 4:
                retirerAmi();
                break;
        }
    }
    
    private static void afficherListeAmis() {
        List<Membre> amis = amitieService.listerAmis(membreConnecte.getId());
        
        if (amis.isEmpty()) {
            System.out.println("Vous n'avez pas encore d'amis.");
        } else {
            System.out.println("\nVos amis:");
            for (int i = 0; i < amis.size(); i++) {
                Membre ami = amis.get(i);
                TypeAmi type = amitieService.getTypeAmitie(membreConnecte.getId(), ami.getId());
                System.out.println((i + 1) + ". " + ami.getPrenom() + " " + ami.getNom() + 
                                 " - Type: " + (type != null ? type.getLibelle() : "Non défini"));
            }
        }
    }
    
    private static void afficherAmisParType() {
        System.out.println("\nChoisir le type d'amis à afficher:");
        System.out.println("1. Ami normal");
        System.out.println("2. Amis proches");
        System.out.println("3. Connaissances");
        System.out.println("4. Famille");
        System.out.print("Votre choix: ");
        int typeChoix = lireEntier();
        
        TypeAmi typeAmi = getTypeAmiFromChoix(typeChoix);
        List<Membre> amis = amitieService.listerAmisParType(membreConnecte.getId(), typeAmi);
        
        if (amis.isEmpty()) {
            System.out.println("Vous n'avez pas d'amis dans cette catégorie.");
        } else {
            System.out.println("\nVos amis de type " + typeAmi.getLibelle() + ":");
            for (Membre ami : amis) {
                System.out.println("- " + ami.getPrenom() + " " + ami.getNom());
            }
        }
    }
    
    private static void modifierTypeAmi() {
        List<Membre> amis = amitieService.listerAmis(membreConnecte.getId());
        
        if (amis.isEmpty()) {
            System.out.println("Vous n'avez pas d'amis.");
            return;
        }
        
        afficherListeAmis();
        System.out.print("\nNuméro de l'ami à modifier: ");
        int num = lireEntier();
        
        if (num > 0 && num <= amis.size()) {
            Membre ami = amis.get(num - 1);
            
            System.out.println("\nNouveau type d'amitié:");
            System.out.println("1. Ami normal");
            System.out.println("2. Amis proches");
            System.out.println("3. Connaissances");
            System.out.println("4. Famille");
            System.out.print("Votre choix: ");
            int typeChoix = lireEntier();
            
            TypeAmi nouveauType = getTypeAmiFromChoix(typeChoix);
            amitieService.modifierTypeAmitie(membreConnecte.getId(), ami.getId(), nouveauType);
        }
    }
    
    private static void retirerAmi() {
        List<Membre> amis = amitieService.listerAmis(membreConnecte.getId());
        
        if (amis.isEmpty()) {
            System.out.println("Vous n'avez pas d'amis.");
            return;
        }
        
        afficherListeAmis();
        System.out.print("\nNuméro de l'ami à retirer: ");
        int num = lireEntier();
        
        if (num > 0 && num <= amis.size()) {
            Membre ami = amis.get(num - 1);
            System.out.print("Êtes-vous sûr de vouloir retirer " + ami.getPrenom() + " " + ami.getNom() + "? (oui/non): ");
            String reponse = scanner.nextLine();
            
            if (reponse.equalsIgnoreCase("oui")) {
                amitieService.retirerAmi(membreConnecte.getId(), ami.getId());
            }
        }
    }
    
    private static void gererInvitations() {
        System.out.println("\n═══════════════ MES INVITATIONS ═══════════════");
        List<Object[]> invitations = amitieService.listerInvitationsRecues(membreConnecte.getId());
        
        if (invitations.isEmpty()) {
            System.out.println("Vous n'avez pas d'invitations en attente.");
            return;
        }
        
        System.out.println("Invitations en attente:");
        for (int i = 0; i < invitations.size(); i++) {
            Object[] inv = invitations.get(i);
            System.out.println((i + 1) + ". De: " + inv[3] + " " + inv[2] + " (" + inv[4] + ") - Type: " + inv[5]);
        }
        
        System.out.print("\nNuméro de l'invitation à traiter (0 pour annuler): ");
        int num = lireEntier();
        
        if (num > 0 && num <= invitations.size()) {
            Object[] inv = invitations.get(num - 1);
            int invitationId = (int) inv[0];
            
            System.out.println("1. Accepter");
            System.out.println("2. Refuser");
            System.out.print("Votre choix: ");
            int action = lireEntier();
            
            if (action == 1) {
                amitieService.accepterInvitation(invitationId);
            } else if (action == 2) {
                amitieService.refuserInvitation(invitationId);
            }
        }
    }
    
    private static void menuPublication() {
        System.out.println("\n═══════════════ PUBLIER DU CONTENU ═══════════════");
        System.out.println("1. Publier un message");
        System.out.println("2. Publier une photo");
        System.out.println("3. Publier une vidéo");
        System.out.println("4. Publier un lien web");
        System.out.println("5. Retour");
        System.out.print("Votre choix: ");
        
        int choix = lireEntier();
        
        if (choix >= 1 && choix <= 4) {
            System.out.println("\nVisibilité de la publication:");
            System.out.println("1. Tous les amis");
            System.out.println("2. Amis proches uniquement");
            System.out.println("3. Connaissances uniquement");
            System.out.println("4. Famille uniquement");
            System.out.print("Votre choix: ");
            int visibiliteChoix = lireEntier();
            TypeAmi visibilite = getTypeAmiFromChoix(visibiliteChoix);
            
            switch (choix) {
                case 1:
                    publierMessage(visibilite);
                    break;
                case 2:
                    publierPhoto(visibilite);
                    break;
                case 3:
                    publierVideo(visibilite);
                    break;
                case 4:
                    publierLienWeb(visibilite);
                    break;
            }
        }
    }
    
    private static void publierMessage(TypeAmi visibilite) {
        System.out.print("Nom/Titre du message: ");
        String nom = scanner.nextLine();
        System.out.print("Contenu du message: ");
        String contenu = scanner.nextLine();
        
        publicationService.publierMessage(membreConnecte.getId(), nom, contenu, visibilite);
    }
    
    private static void publierPhoto(TypeAmi visibilite) {
        System.out.print("Nom de la photo: ");
        String nom = scanner.nextLine();
        System.out.print("Taille en Mo: ");
        double taille = lireDouble();
        System.out.print("Chemin du fichier: ");
        String chemin = scanner.nextLine();
        
        publicationService.publierPhoto(membreConnecte.getId(), nom, taille, chemin, visibilite);
    }
    
    private static void publierVideo(TypeAmi visibilite) {
        System.out.print("Nom de la vidéo: ");
        String nom = scanner.nextLine();
        System.out.print("Taille en Mo: ");
        double taille = lireDouble();
        System.out.print("Chemin du fichier: ");
        String chemin = scanner.nextLine();
        
        publicationService.publierVideo(membreConnecte.getId(), nom, taille, chemin, visibilite);
    }
    
    private static void publierLienWeb(TypeAmi visibilite) {
        System.out.print("Nom/Description du lien: ");
        String nom = scanner.nextLine();
        System.out.print("URL: ");
        String url = scanner.nextLine();
        
        publicationService.publierLienWeb(membreConnecte.getId(), nom, url, visibilite);
    }
    
    private static void afficherMesPublications() {
        System.out.println("\n═══════════════ MES PUBLICATIONS ═══════════════");
        List<Publication> publications = publicationService.getPublicationsMembre(membreConnecte.getId());
        
        if (publications.isEmpty()) {
            System.out.println("Vous n'avez pas encore publié de contenu.");
        } else {
            afficherPublications(publications);
        }
    }
    
    private static void afficherFilActualites() {
        System.out.println("\n═══════════════ FIL D'ACTUALITÉS ═══════════════");
        List<Publication> publications = publicationService.getFilActualites(membreConnecte.getId());
        
        if (publications.isEmpty()) {
            System.out.println("Aucune publication de vos amis pour le moment.");
        } else {
            afficherPublications(publications);
        }
    }
    
    private static void afficherPublications(List<Publication> publications) {
        for (Publication pub : publications) {
            System.out.println("─────────────────────────────────────────────");
            System.out.println("De: " + pub.getAuteur().getPrenom() + " " + pub.getAuteur().getNom());
            System.out.println("Date: " + pub.getDatePublication());
            System.out.println("Visibilité: " + pub.getVisibilite().getLibelle());
            System.out.println("Type: " + pub.getRessource().getType());
            System.out.println("Contenu: " + pub.getRessource().getNom());
            
            if (pub.getRessource() instanceof Message) {
                System.out.println("Message: " + ((Message) pub.getRessource()).getContenu());
            } else if (pub.getRessource() instanceof LienWeb) {
                System.out.println("URL: " + ((LienWeb) pub.getRessource()).getUrl());
            } else if (pub.getRessource() instanceof PhotoVideo) {
                PhotoVideo pv = (PhotoVideo) pub.getRessource();
                System.out.println("Fichier: " + pv.getCheminFichier() + " (" + pv.getTailleMo() + " Mo)");
            }
        }
        System.out.println("─────────────────────────────────────────────");
    }
    
    private static void menuAdmin() {
        System.out.println("\n═══════════════ ADMINISTRATION ═══════════════");
        System.out.println("1. Voir les membres en attente de validation");
        System.out.println("2. Valider une inscription");
        System.out.println("3. Voir tous les membres");
        System.out.println("4. Supprimer un membre");
        System.out.println("5. Retour");
        System.out.print("Votre choix: ");
        
        int choix = lireEntier();
        
        switch (choix) {
            case 1:
                afficherMembresEnAttente();
                break;
            case 2:
                validerInscription();
                break;
            case 3:
                afficherTousMembres();
                break;
            case 4:
                supprimerMembre();
                break;
        }
    }
    
    private static void afficherMembresEnAttente() {
        List<Membre> membres = adminService.listerMembresEnAttente();
        
        if (membres.isEmpty()) {
            System.out.println("Aucun membre en attente de validation.");
        } else {
            System.out.println("\nMembres en attente de validation:");
            for (int i = 0; i < membres.size(); i++) {
                Membre m = membres.get(i);
                System.out.println((i + 1) + ". " + m.getPrenom() + " " + m.getNom() + " (" + m.getEmail() + ")");
            }
        }
    }
    
    private static void validerInscription() {
        List<Membre> membres = adminService.listerMembresEnAttente();
        
        if (membres.isEmpty()) {
            System.out.println("Aucun membre en attente de validation.");
            return;
        }
        
        afficherMembresEnAttente();
        System.out.print("\nNuméro du membre à valider: ");
        int num = lireEntier();
        
        if (num > 0 && num <= membres.size()) {
            Membre membre = membres.get(num - 1);
            adminService.validerInscription(membre.getId());
        }
    }
    
    private static void afficherTousMembres() {
        List<Membre> membres = adminService.listerTousMembres();
        
        System.out.println("\nTous les membres:");
        for (int i = 0; i < membres.size(); i++) {
            Membre m = membres.get(i);
            String statut = m.isEstValide() ? "Validé" : "En attente";
            System.out.println((i + 1) + ". " + m.getPrenom() + " " + m.getNom() + 
                             " (" + m.getEmail() + ") - " + statut + 
                             " - Avertissements: " + m.getNombreAvertissements());
        }
    }
    
    private static void supprimerMembre() {
        List<Membre> membres = adminService.listerTousMembres();
        afficherTousMembres();
        
        System.out.print("\nNuméro du membre à supprimer: ");
        int num = lireEntier();
        
        if (num > 0 && num <= membres.size()) {
            Membre membre = membres.get(num - 1);
            System.out.print("Êtes-vous sûr de vouloir supprimer " + membre.getPrenom() + " " + membre.getNom() + "? (oui/non): ");
            String reponse = scanner.nextLine();
            
            if (reponse.equalsIgnoreCase("oui")) {
                adminService.supprimerMembre(membre.getId());
            }
        }
    }
    
    private static void menuModerateur() {
        System.out.println("\n═══════════════ MODÉRATION ═══════════════");
        System.out.println("1. Voir toutes les publications");
        System.out.println("2. Avertir un membre");
        System.out.println("3. Supprimer une publication");
        System.out.println("4. Retour");
        System.out.print("Votre choix: ");
        
        int choix = lireEntier();
        
        switch (choix) {
            case 1:
                afficherToutesPublications();
                break;
            case 2:
                avertirMembre();
                break;
            case 3:
                supprimerPublicationModerateur();
                break;
        }
    }
    
    private static void afficherToutesPublications() {
        List<Publication> publications = moderateurService.consulterPublications();
        
        if (publications.isEmpty()) {
            System.out.println("Aucune publication.");
        } else {
            for (int i = 0; i < publications.size(); i++) {
                Publication pub = publications.get(i);
                System.out.println("─────────────────────────────────────────────");
                System.out.println("ID: " + pub.getId() + " | De: " + pub.getAuteur().getPrenom() + " " + pub.getAuteur().getNom());
                System.out.println("Date: " + pub.getDatePublication());
                System.out.println("Type: " + pub.getRessource().getType());
                System.out.println("Contenu: " + pub.getRessource().getNom());
            }
            System.out.println("─────────────────────────────────────────────");
        }
    }
    
    private static void avertirMembre() {
        afficherToutesPublications();
        
        System.out.print("\nID de la publication concernée: ");
        int publicationId = lireEntier();
        
        Publication pub = publicationService.getPublicationParId(publicationId);
        if (pub == null) {
            System.out.println("Publication non trouvée.");
            return;
        }
        
        System.out.print("Motif de l'avertissement: ");
        String motif = scanner.nextLine();
        
        moderateurService.avertirMembre(pub.getAuteur().getId(), membreConnecte.getId(), publicationId, motif);
    }
    
    private static void supprimerPublicationModerateur() {
        afficherToutesPublications();
        
        System.out.print("\nID de la publication à supprimer: ");
        int publicationId = lireEntier();
        
        System.out.print("Confirmer la suppression? (oui/non): ");
        String reponse = scanner.nextLine();
        
        if (reponse.equalsIgnoreCase("oui")) {
            moderateurService.supprimerPublication(publicationId);
        }
    }
    
    private static TypeAmi getTypeAmiFromChoix(int choix) {
        switch (choix) {
            case 2: return TypeAmi.AMIS_PROCHES;
            case 3: return TypeAmi.CONNAISSANCES;
            case 4: return TypeAmi.FAMILLE;
            default: return TypeAmi.AMI_NORMAL;
        }
    }
    
    private static int lireEntier() {
        try {
            String ligne = scanner.nextLine();
            return Integer.parseInt(ligne);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    
    private static double lireDouble() {
        try {
            String ligne = scanner.nextLine();
            return Double.parseDouble(ligne);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
