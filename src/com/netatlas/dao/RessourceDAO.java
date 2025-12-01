package com.netatlas.dao;

import com.netatlas.db.DatabaseConnection;
import com.netatlas.model.*;

import java.sql.*;

/**
 * Data Access Object pour la gestion des ressources
 */
public class RessourceDAO {
    
    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }
    
    /**
     * Créer une ressource Message
     */
    public int creerMessage(Message message) {
        String sql = "INSERT INTO ressource (nom, type_ressource, contenu) VALUES (?, 'MESSAGE', ?)";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, message.getNom());
            stmt.setString(2, message.getContenu());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    message.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la création du message: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }
    
    /**
     * Créer une ressource PhotoVideo
     */
    public int creerPhotoVideo(PhotoVideo photoVideo) {
        String typeRessource = photoVideo.isEstVideo() ? "VIDEO" : "PHOTO";
        String sql = "INSERT INTO ressource (nom, type_ressource, taille_mo, chemin_fichier) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, photoVideo.getNom());
            stmt.setString(2, typeRessource);
            stmt.setDouble(3, photoVideo.getTailleMo());
            stmt.setString(4, photoVideo.getCheminFichier());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    photoVideo.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la création de la photo/vidéo: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }
    
    /**
     * Créer une ressource LienWeb
     */
    public int creerLienWeb(LienWeb lienWeb) {
        String sql = "INSERT INTO ressource (nom, type_ressource, url) VALUES (?, 'LIEN_WEB', ?)";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, lienWeb.getNom());
            stmt.setString(2, lienWeb.getUrl());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    lienWeb.setId(id);
                    return id;
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la création du lien web: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }
    
    /**
     * Trouver une ressource par son ID
     */
    public Ressource trouverParId(int id) {
        String sql = "SELECT * FROM ressource WHERE id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extraireRessource(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche de la ressource: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Supprimer une ressource
     */
    public boolean supprimer(int ressourceId) {
        String sql = "DELETE FROM ressource WHERE id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, ressourceId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression de la ressource: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Extraire une ressource à partir d'un ResultSet
     */
    private Ressource extraireRessource(ResultSet rs) throws SQLException {
        String type = rs.getString("type_ressource");
        
        switch (type) {
            case "MESSAGE":
                Message message = new Message();
                message.setId(rs.getInt("id"));
                message.setNom(rs.getString("nom"));
                message.setContenu(rs.getString("contenu"));
                return message;
                
            case "PHOTO":
            case "VIDEO":
                PhotoVideo photoVideo = new PhotoVideo();
                photoVideo.setId(rs.getInt("id"));
                photoVideo.setNom(rs.getString("nom"));
                photoVideo.setTailleMo(rs.getDouble("taille_mo"));
                photoVideo.setCheminFichier(rs.getString("chemin_fichier"));
                photoVideo.setEstVideo("VIDEO".equals(type));
                return photoVideo;
                
            case "LIEN_WEB":
                LienWeb lienWeb = new LienWeb();
                lienWeb.setId(rs.getInt("id"));
                lienWeb.setNom(rs.getString("nom"));
                lienWeb.setUrl(rs.getString("url"));
                return lienWeb;
                
            default:
                return null;
        }
    }
}
