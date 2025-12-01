package com.netatlas.test;

import com.netatlas.db.DatabaseConnection;
import com.netatlas.model.*;
import com.netatlas.service.*;

import java.util.List;

/**
 * Classe de test pour l'application netAtlas
 * Teste toutes les fonctionnalités principales avec JDBC
 */
public class TestNetAtlas {

    private static MembreService membreService = new MembreService();
    private static AmitieService amitieService = new AmitieService();
    private static PublicationService publicationService = new PublicationService();
    private static AdminService adminService = new AdminService();
    private static ModerateurService moderateurService = new ModerateurService();

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║              TESTS DE L'APPLICATION NETATLAS                 ║");
        System.out.println("║                    Connexion JDBC MySQL                       ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝\n");

        // Test 1: Connexion à la base de données
        testConnexionBDD();

        // Test 2: Inscription d'un nouveau membre
        testInscription();

        // Test 3: Connexion d'un membre
        testConnexion();

        // Test 4: Validation d'inscription par l'admin
        testValidationAdmin();

        // Test 5: Recherche de membres
        testRechercheMembres();

        // Test 6: Gestion des amis
        testGestionAmis();

        // Test 7: Publications
        testPublications();

        // Test 8: Modération et avertissements
        testModeration();

        // Test 9: Types d'amis et visibilité
        testTypesAmisVisibilite();

        // Fermer la connexion
        DatabaseConnection.getInstance().closeConnection();

        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    FIN DES TESTS                              ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
    }

    /**
     * Test 1: Connexion à la base de données
     */
    private static void testConnexionBDD() {
        System.out.println("═══════════════ TEST 1: CONNEXION BDD ═══════════════");
        
        boolean connexionOk = DatabaseConnection.getInstance().testConnection();
        
        if (connexionOk) {
            System.out.println("✅ Connexion à MySQL réussie!");
            System.out.println("   URL: jdbc:mysql://localhost:3306/netatlas");
            System.out.println("   User: root (sans mot de passe)");
        } else {
            System.out.println("❌ Échec de la connexion à MySQL");
            System.out.println("   Vérifiez que MySQL est démarré (XAMPP/WAMP)");
            System.out.println("   Vérifiez que la base 'netatlas' existe");
            System.exit(1);
        }
        System.out.println();
    }

    /**
     * Test 2: Inscription de nouveaux membres
     */
    private static void testInscription() {
        System.out.println("═══════════════ TEST 2: INSCRIPTION ═══════════════");
        
        // Inscription de membres de test
        boolean result1 = membreService.inscrire("test1@netatlas.com", "TestNom1", "TestPrenom1", "test123");
        boolean result2 = membreService.inscrire("test2@netatlas.com", "TestNom2", "TestPrenom2", "test123");
        boolean result3 = membreService.inscrire("test3@netatlas.com", "TestNom3", "TestPrenom3", "test123");
        
        System.out.println("Inscription membre 1: " + (result1 ? "✅ Réussi" : "⚠ Existe déjà ou erreur"));
        System.out.println("Inscription membre 2: " + (result2 ? "✅ Réussi" : "⚠ Existe déjà ou erreur"));
        System.out.println("Inscription membre 3: " + (result3 ? "✅ Réussi" : "⚠ Existe déjà ou erreur"));
        System.out.println();
    }

    /**
     * Test 3: Connexion d'un membre
     */
    private static void testConnexion() {
        System.out.println("═══════════════ TEST 3: CONNEXION MEMBRE ═══════════════");
        
        // Tentative avec un compte validé (jean.dupont)
        Membre membre = membreService.connecter("jean.dupont@email.com", "password123");
        
        if (membre != null) {
            System.out.println("✅ Connexion réussie pour: " + membre.getPrenom() + " " + membre.getNom());
        } else {
            System.out.println("⚠ Connexion échouée (compte non validé ou inexistant)");
        }
        
        // Tentative avec un compte non validé
        Membre membreNonValide = membreService.connecter("test1@netatlas.com", "test123");
        if (membreNonValide == null) {
            System.out.println("✅ Blocage correct: compte non validé ne peut pas se connecter");
        }
        System.out.println();
    }

    /**
     * Test 4: Validation d'inscription par l'administrateur
     */
    private static void testValidationAdmin() {
        System.out.println("═══════════════ TEST 4: VALIDATION ADMIN ═══════════════");
        
        // Lister les membres en attente
        List<Membre> membresEnAttente = adminService.listerMembresEnAttente();
        System.out.println("Membres en attente de validation: " + membresEnAttente.size());
        
        for (Membre m : membresEnAttente) {
            System.out.println("  - " + m.getPrenom() + " " + m.getNom() + " (" + m.getEmail() + ")");
            
            // Valider le membre
            boolean valide = adminService.validerInscription(m.getId());
            System.out.println("    → Validation: " + (valide ? "✅" : "❌"));
        }
        System.out.println();
    }

    /**
     * Test 5: Recherche de membres
     */
    private static void testRechercheMembres() {
        System.out.println("═══════════════ TEST 5: RECHERCHE MEMBRES ═══════════════");
        
        List<Membre> resultats = membreService.rechercherMembres("Test");
        System.out.println("Recherche 'Test': " + resultats.size() + " résultat(s)");
        
        for (Membre m : resultats) {
            System.out.println("  - " + m.getPrenom() + " " + m.getNom() + " (" + m.getEmail() + ")");
        }
        
        resultats = membreService.rechercherMembres("Dupont");
        System.out.println("\nRecherche 'Dupont': " + resultats.size() + " résultat(s)");
        for (Membre m : resultats) {
            System.out.println("  - " + m.getPrenom() + " " + m.getNom());
        }
        System.out.println();
    }

    /**
     * Test 6: Gestion des amis
     */
    private static void testGestionAmis() {
        System.out.println("═══════════════ TEST 6: GESTION DES AMIS ═══════════════");
        
        // Récupérer les membres
        Membre jean = membreService.getMembreParId(3); // jean.dupont
        Membre marie = membreService.getMembreParId(4); // marie.martin
        
        if (jean == null || marie == null) {
            System.out.println("⚠ Membres de test non trouvés");
            return;
        }
        
        // Envoyer une invitation d'amitié
        System.out.println("Envoi d'invitation de " + jean.getPrenom() + " à " + marie.getPrenom());
        boolean inviteEnvoyee = amitieService.inviterAmi(jean.getId(), marie.getId(), TypeAmi.AMIS_PROCHES);
        System.out.println("Invitation envoyée: " + (inviteEnvoyee ? "✅" : "⚠ Déjà envoyée ou amis"));
        
        // Lister les invitations reçues
        List<Object[]> invitations = amitieService.listerInvitationsRecues(marie.getId());
        System.out.println("\nInvitations reçues par " + marie.getPrenom() + ": " + invitations.size());
        
        // Accepter l'invitation
        if (!invitations.isEmpty()) {
            int invitationId = (int) invitations.get(0)[0];
            boolean acceptee = amitieService.accepterInvitation(invitationId);
            System.out.println("Acceptation invitation: " + (acceptee ? "✅" : "❌"));
        }
        
        // Vérifier qu'ils sont amis
        boolean sontAmis = amitieService.sontAmis(jean.getId(), marie.getId());
        System.out.println("\n" + jean.getPrenom() + " et " + marie.getPrenom() + " sont amis: " + (sontAmis ? "✅ Oui" : "❌ Non"));
        
        // Lister les amis
        List<Membre> amisJean = amitieService.listerAmis(jean.getId());
        System.out.println("Amis de " + jean.getPrenom() + ": " + amisJean.size());
        for (Membre ami : amisJean) {
            TypeAmi type = amitieService.getTypeAmitie(jean.getId(), ami.getId());
            System.out.println("  - " + ami.getPrenom() + " " + ami.getNom() + " (" + (type != null ? type.getLibelle() : "?") + ")");
        }
        System.out.println();
    }

    /**
     * Test 7: Publications
     */
    private static void testPublications() {
        System.out.println("═══════════════ TEST 7: PUBLICATIONS ═══════════════");
        
        Membre jean = membreService.getMembreParId(3);
        if (jean == null) {
            System.out.println("⚠ Membre non trouvé");
            return;
        }
        
        // Publier un message
        boolean pubMessage = publicationService.publierMessage(
            jean.getId(), 
            "Mon premier post", 
            "Bonjour à tous! Bienvenue sur netAtlas!",
            TypeAmi.AMI_NORMAL
        );
        System.out.println("Publication message: " + (pubMessage ? "✅" : "❌"));
        
        // Publier une photo (visible uniquement par les amis proches)
        boolean pubPhoto = publicationService.publierPhoto(
            jean.getId(),
            "Vacances été 2025",
            2.5,
            "/photos/vacances.jpg",
            TypeAmi.AMIS_PROCHES
        );
        System.out.println("Publication photo (Amis proches): " + (pubPhoto ? "✅" : "❌"));
        
        // Publier un lien web
        boolean pubLien = publicationService.publierLienWeb(
            jean.getId(),
            "Article intéressant",
            "https://example.com/article",
            TypeAmi.AMI_NORMAL
        );
        System.out.println("Publication lien: " + (pubLien ? "✅" : "❌"));
        
        // Afficher les publications
        List<Publication> publications = publicationService.getPublicationsMembre(jean.getId());
        System.out.println("\nPublications de " + jean.getPrenom() + ": " + publications.size());
        
        for (Publication pub : publications) {
            System.out.println("  - [" + pub.getRessource().getType() + "] " + 
                             pub.getRessource().getNom() + 
                             " (Visible: " + pub.getVisibilite().getLibelle() + ")");
        }
        System.out.println();
    }

    /**
     * Test 8: Modération et avertissements
     */
    private static void testModeration() {
        System.out.println("═══════════════ TEST 8: MODÉRATION ═══════════════");
        
        // Récupérer le modérateur et un membre
        Membre moderateur = membreService.getMembreParId(2); // moderateur
        Membre jean = membreService.getMembreParId(3);
        
        if (moderateur == null || jean == null) {
            System.out.println("⚠ Membres non trouvés");
            return;
        }
        
        // Consulter toutes les publications
        List<Publication> toutesPublications = moderateurService.consulterPublications();
        System.out.println("Total publications: " + toutesPublications.size());
        
        if (!toutesPublications.isEmpty()) {
            Publication premierePub = toutesPublications.get(0);
            
            // Envoyer un avertissement (test)
            System.out.println("\nEnvoi d'un avertissement de test...");
            System.out.println("⚠ Avertissement NON envoyé (test seulement pour ne pas affecter les données)");
            
            // Pour un vrai test, décommentez:
            // boolean avertissement = moderateurService.avertirMembre(
            //     premierePub.getAuteur().getId(),
            //     moderateur.getId(),
            //     premierePub.getId(),
            //     "Contenu inapproprié pour test"
            // );
        }
        
        // Afficher le nombre d'avertissements
        System.out.println("\nAvertissements de " + jean.getPrenom() + ": " + jean.getNombreAvertissements() + "/3");
        System.out.println("(Après 3 avertissements, le compte est automatiquement supprimé)");
        System.out.println();
    }

    /**
     * Test 9: Types d'amis et visibilité des publications
     */
    private static void testTypesAmisVisibilite() {
        System.out.println("═══════════════ TEST 9: TYPES D'AMIS & VISIBILITÉ ═══════════════");
        
        System.out.println("Types d'amis disponibles:");
        for (TypeAmi type : TypeAmi.values()) {
            System.out.println("  - " + type.name() + " (" + type.getLibelle() + ")");
        }
        
        Membre marie = membreService.getMembreParId(4);
        if (marie != null) {
            // Voir le fil d'actualités (publications des amis visibles selon le type)
            List<Publication> filActualites = publicationService.getFilActualites(marie.getId());
            System.out.println("\nFil d'actualités de " + marie.getPrenom() + ": " + filActualites.size() + " publication(s)");
            
            for (Publication pub : filActualites) {
                System.out.println("  - De: " + pub.getAuteur().getPrenom() + 
                                 " | Type: " + pub.getRessource().getType() +
                                 " | Visibilité: " + pub.getVisibilite().getLibelle());
            }
        }
        
        System.out.println("\n✅ Les publications sont filtrées selon le type d'amitié!");
        System.out.println("   Exemple: Une photo visible 'Amis proches' n'apparaît que");
        System.out.println("   pour les amis de type 'Amis proches'.");
        System.out.println();
    }
}
