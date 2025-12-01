package com.netatlas.dao;

import com.netatlas.db.DatabaseConnection;
import com.netatlas.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object pour la gestion des publications
 */
public class PublicationDAO {
    
    private RessourceDAO ressourceDAO;
    private MembreDAO membreDAO;
    
    public PublicationDAO() {
        this.ressourceDAO = new RessourceDAO();
        this.membreDAO = new MembreDAO();
    }
    
    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }
    
    /**
     * Créer une publication avec un message
     */
    public boolean publierMessage(int auteurId, String nomRessource, String contenu, TypeAmi visibilite) {
        Message message = new Message(nomRessource, contenu);
        int ressourceId = ressourceDAO.creerMessage(message);
        
        if (ressourceId > 0) {
            return creerPublication(auteurId, ressourceId, visibilite);
        }
        return false;
    }
    
    /**
     * Créer une publication avec une photo/vidéo
     */
    public boolean publierPhotoVideo(int auteurId, String nom, double tailleMo, String cheminFichier, boolean estVideo, TypeAmi visibilite) {
        PhotoVideo photoVideo = new PhotoVideo(nom, tailleMo, cheminFichier, estVideo);
        int ressourceId = ressourceDAO.creerPhotoVideo(photoVideo);
        
        if (ressourceId > 0) {
            return creerPublication(auteurId, ressourceId, visibilite);
        }
        return false;
    }
    
    /**
     * Créer une publication avec un lien web
     */
    public boolean publierLienWeb(int auteurId, String nom, String url, TypeAmi visibilite) {
        LienWeb lienWeb = new LienWeb(nom, url);
        int ressourceId = ressourceDAO.creerLienWeb(lienWeb);
        
        if (ressourceId > 0) {
            return creerPublication(auteurId, ressourceId, visibilite);
        }
        return false;
    }
    
    /**
     * Créer une publication
     */
    private boolean creerPublication(int auteurId, int ressourceId, TypeAmi visibilite) {
        String sql = "INSERT INTO publication (auteur_id, ressource_id, visibilite_type_ami_id) VALUES (?, ?, ?)";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, auteurId);
            stmt.setInt(2, ressourceId);
            stmt.setInt(3, getTypeAmiId(visibilite));
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la création de la publication: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Trouver une publication par son ID
     */
    public Publication trouverParId(int id) {
        String sql = "SELECT p.*, ta.libelle as type_ami_libelle FROM publication p " +
                     "JOIN type_ami ta ON p.visibilite_type_ami_id = ta.id WHERE p.id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extrairePublication(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche de la publication: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Lister les publications d'un membre
     */
    public List<Publication> listerPublicationsMembre(int membreId) {
        List<Publication> publications = new ArrayList<>();
        String sql = "SELECT p.*, ta.libelle as type_ami_libelle FROM publication p " +
                     "JOIN type_ami ta ON p.visibilite_type_ami_id = ta.id " +
                     "WHERE p.auteur_id = ? ORDER BY p.date_publication DESC";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, membreId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                publications.add(extrairePublication(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des publications: " + e.getMessage());
            e.printStackTrace();
        }
        return publications;
    }
    
    /**
     * Lister les publications visibles par un membre (de ses amis)
     */
    public List<Publication> listerPublicationsVisibles(int membreId) {
        List<Publication> publications = new ArrayList<>();
        String sql = "SELECT DISTINCT p.*, ta.libelle as type_ami_libelle FROM publication p " +
                     "JOIN type_ami ta ON p.visibilite_type_ami_id = ta.id " +
                     "JOIN amitie a ON (a.membre1_id = p.auteur_id OR a.membre2_id = p.auteur_id) " +
                     "WHERE (a.membre1_id = ? OR a.membre2_id = ?) " +
                     "AND p.auteur_id != ? " +
                     "AND a.acceptee = TRUE " +
                     "AND (p.visibilite_type_ami_id = 1 OR p.visibilite_type_ami_id = a.type_ami_id) " +
                     "ORDER BY p.date_publication DESC";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, membreId);
            stmt.setInt(2, membreId);
            stmt.setInt(3, membreId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                publications.add(extrairePublication(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des publications visibles: " + e.getMessage());
            e.printStackTrace();
        }
        return publications;
    }
    
    /**
     * Lister toutes les publications (pour le modérateur)
     */
    public List<Publication> listerToutesPublications() {
        List<Publication> publications = new ArrayList<>();
        String sql = "SELECT p.*, ta.libelle as type_ami_libelle FROM publication p " +
                     "JOIN type_ami ta ON p.visibilite_type_ami_id = ta.id " +
                     "ORDER BY p.date_publication DESC";
        
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                publications.add(extrairePublication(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération de toutes les publications: " + e.getMessage());
            e.printStackTrace();
        }
        return publications;
    }
    
    /**
     * Supprimer une publication
     */
    public boolean supprimer(int publicationId) {
        // D'abord récupérer l'ID de la ressource
        String sqlSelect = "SELECT ressource_id FROM publication WHERE id = ?";
        String sqlDelete = "DELETE FROM publication WHERE id = ?";
        
        try {
            int ressourceId = -1;
            try (PreparedStatement stmtSelect = getConnection().prepareStatement(sqlSelect)) {
                stmtSelect.setInt(1, publicationId);
                ResultSet rs = stmtSelect.executeQuery();
                if (rs.next()) {
                    ressourceId = rs.getInt("ressource_id");
                }
            }
            
            try (PreparedStatement stmtDelete = getConnection().prepareStatement(sqlDelete)) {
                stmtDelete.setInt(1, publicationId);
                if (stmtDelete.executeUpdate() > 0) {
                    // Supprimer également la ressource
                    if (ressourceId > 0) {
                        ressourceDAO.supprimer(ressourceId);
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression de la publication: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    private Publication extrairePublication(ResultSet rs) throws SQLException {
        Publication publication = new Publication();
        publication.setId(rs.getInt("id"));
        publication.setDatePublication(rs.getTimestamp("date_publication"));
        
        // Charger l'auteur
        int auteurId = rs.getInt("auteur_id");
        Membre auteur = membreDAO.trouverParId(auteurId);
        publication.setAuteur(auteur);
        
        // Charger la ressource
        int ressourceId = rs.getInt("ressource_id");
        Ressource ressource = ressourceDAO.trouverParId(ressourceId);
        publication.setRessource(ressource);
        
        // Charger la visibilité
        String typeAmiLibelle = rs.getString("type_ami_libelle");
        publication.setVisibilite(getTypeAmiFromLibelle(typeAmiLibelle));
        
        return publication;
    }
    
    private int getTypeAmiId(TypeAmi typeAmi) {
        switch (typeAmi) {
            case AMI_NORMAL: return 1;
            case AMIS_PROCHES: return 2;
            case CONNAISSANCES: return 3;
            case FAMILLE: return 4;
            default: return 1;
        }
    }
    
    private TypeAmi getTypeAmiFromLibelle(String libelle) {
        switch (libelle) {
            case "Ami normal": return TypeAmi.AMI_NORMAL;
            case "Amis proches": return TypeAmi.AMIS_PROCHES;
            case "Connaissances": return TypeAmi.CONNAISSANCES;
            case "Famille": return TypeAmi.FAMILLE;
            default: return TypeAmi.AMI_NORMAL;
        }
    }
}
