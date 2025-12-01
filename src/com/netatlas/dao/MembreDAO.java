package com.netatlas.dao;

import com.netatlas.db.DatabaseConnection;
import com.netatlas.model.Membre;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object pour la gestion des membres
 */
public class MembreDAO {
    
    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }
    
    /**
     * Créer un nouveau membre (inscription)
     */
    public boolean creer(Membre membre) {
        String sql = "INSERT INTO membre (email, nom, prenom, mot_de_passe, est_valide, nombre_avertissements) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, membre.getEmail());
            stmt.setString(2, membre.getNom());
            stmt.setString(3, membre.getPrenom());
            stmt.setString(4, membre.getMotDePasse());
            stmt.setBoolean(5, membre.isEstValide());
            stmt.setInt(6, membre.getNombreAvertissements());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    membre.setId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la création du membre: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Trouver un membre par son ID
     */
    public Membre trouverParId(int id) {
        String sql = "SELECT * FROM membre WHERE id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extraireMembre(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche du membre: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Trouver un membre par son email
     */
    public Membre trouverParEmail(String email) {
        String sql = "SELECT * FROM membre WHERE email = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extraireMembre(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche du membre par email: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Authentifier un membre (connexion)
     */
    public Membre authentifier(String email, String motDePasse) {
        String sql = "SELECT * FROM membre WHERE email = ? AND mot_de_passe = ? AND est_valide = TRUE";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, motDePasse);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extraireMembre(rs);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'authentification: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Rechercher des membres par nom ou prénom
     */
    public List<Membre> rechercherMembres(String recherche) {
        List<Membre> membres = new ArrayList<>();
        String sql = "SELECT * FROM membre WHERE est_valide = TRUE AND (nom LIKE ? OR prenom LIKE ? OR email LIKE ?)";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            String pattern = "%" + recherche + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                membres.add(extraireMembre(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la recherche des membres: " + e.getMessage());
            e.printStackTrace();
        }
        return membres;
    }
    
    /**
     * Lister tous les membres
     */
    public List<Membre> listerTous() {
        List<Membre> membres = new ArrayList<>();
        String sql = "SELECT * FROM membre";
        
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                membres.add(extraireMembre(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des membres: " + e.getMessage());
            e.printStackTrace();
        }
        return membres;
    }
    
    /**
     * Lister les membres en attente de validation
     */
    public List<Membre> listerMembresEnAttente() {
        List<Membre> membres = new ArrayList<>();
        String sql = "SELECT * FROM membre WHERE est_valide = FALSE";
        
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                membres.add(extraireMembre(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des membres en attente: " + e.getMessage());
            e.printStackTrace();
        }
        return membres;
    }
    
    /**
     * Valider l'inscription d'un membre (par l'administrateur)
     */
    public boolean validerInscription(int membreId) {
        String sql = "UPDATE membre SET est_valide = TRUE WHERE id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, membreId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la validation du membre: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Mettre à jour un membre
     */
    public boolean mettreAJour(Membre membre) {
        String sql = "UPDATE membre SET email = ?, nom = ?, prenom = ?, mot_de_passe = ?, est_valide = ?, nombre_avertissements = ? WHERE id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, membre.getEmail());
            stmt.setString(2, membre.getNom());
            stmt.setString(3, membre.getPrenom());
            stmt.setString(4, membre.getMotDePasse());
            stmt.setBoolean(5, membre.isEstValide());
            stmt.setInt(6, membre.getNombreAvertissements());
            stmt.setInt(7, membre.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la mise à jour du membre: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Incrémenter le nombre d'avertissements d'un membre
     */
    public boolean incrementerAvertissements(int membreId) {
        String sql = "UPDATE membre SET nombre_avertissements = nombre_avertissements + 1 WHERE id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, membreId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'incrémentation des avertissements: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Supprimer un membre
     */
    public boolean supprimer(int membreId) {
        String sql = "DELETE FROM membre WHERE id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, membreId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression du membre: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Extraire un objet Membre à partir d'un ResultSet
     */
    private Membre extraireMembre(ResultSet rs) throws SQLException {
        Membre membre = new Membre();
        membre.setId(rs.getInt("id"));
        membre.setEmail(rs.getString("email"));
        membre.setNom(rs.getString("nom"));
        membre.setPrenom(rs.getString("prenom"));
        membre.setMotDePasse(rs.getString("mot_de_passe"));
        membre.setEstValide(rs.getBoolean("est_valide"));
        membre.setNombreAvertissements(rs.getInt("nombre_avertissements"));
        return membre;
    }
}
