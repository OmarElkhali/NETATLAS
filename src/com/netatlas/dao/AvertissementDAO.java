package com.netatlas.dao;

import com.netatlas.db.DatabaseConnection;
import com.netatlas.model.Avertissement;
import com.netatlas.model.Membre;
import com.netatlas.model.Publication;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object pour la gestion des avertissements
 */
public class AvertissementDAO {
    
    private MembreDAO membreDAO;
    private PublicationDAO publicationDAO;
    
    public AvertissementDAO() {
        this.membreDAO = new MembreDAO();
        this.publicationDAO = new PublicationDAO();
    }
    
    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }
    
    /**
     * Créer un avertissement
     */
    public boolean creer(int membreId, int moderateurId, int publicationId, String motif) {
        String sql = "INSERT INTO avertissement (membre_id, moderateur_id, publication_id, motif) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, membreId);
            stmt.setInt(2, moderateurId);
            stmt.setInt(3, publicationId);
            stmt.setString(4, motif);
            
            if (stmt.executeUpdate() > 0) {
                // Incrémenter le nombre d'avertissements du membre
                membreDAO.incrementerAvertissements(membreId);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la création de l'avertissement: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Lister les avertissements d'un membre
     */
    public List<Avertissement> listerParMembre(int membreId) {
        List<Avertissement> avertissements = new ArrayList<>();
        String sql = "SELECT * FROM avertissement WHERE membre_id = ? ORDER BY date_avertissement DESC";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, membreId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                avertissements.add(extraireAvertissement(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des avertissements: " + e.getMessage());
            e.printStackTrace();
        }
        return avertissements;
    }
    
    /**
     * Compter les avertissements d'un membre
     */
    public int compterAvertissements(int membreId) {
        String sql = "SELECT COUNT(*) FROM avertissement WHERE membre_id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, membreId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors du comptage des avertissements: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }
    
    /**
     * Vérifier si un membre doit être supprimé (3 avertissements)
     */
    public boolean doitEtreSupprime(int membreId) {
        return compterAvertissements(membreId) >= 3;
    }
    
    private Avertissement extraireAvertissement(ResultSet rs) throws SQLException {
        Avertissement avertissement = new Avertissement();
        avertissement.setId(rs.getInt("id"));
        avertissement.setMotif(rs.getString("motif"));
        avertissement.setDateAvertissement(rs.getTimestamp("date_avertissement"));
        
        // Charger le membre
        int membreId = rs.getInt("membre_id");
        Membre membre = membreDAO.trouverParId(membreId);
        avertissement.setMembre(membre);
        
        // Charger le modérateur
        int moderateurId = rs.getInt("moderateur_id");
        Membre moderateur = membreDAO.trouverParId(moderateurId);
        avertissement.setModerateur(moderateur);
        
        // Charger la publication (peut être null)
        int publicationId = rs.getInt("publication_id");
        if (!rs.wasNull()) {
            Publication publication = publicationDAO.trouverParId(publicationId);
            avertissement.setPublication(publication);
        }
        
        return avertissement;
    }
}
