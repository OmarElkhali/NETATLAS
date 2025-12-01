package com.netatlas.dao;

import com.netatlas.db.DatabaseConnection;
import com.netatlas.model.Amitie;
import com.netatlas.model.Membre;
import com.netatlas.model.TypeAmi;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object pour la gestion des relations d'amitié
 */
public class AmitieDAO {
    
    private MembreDAO membreDAO;
    
    public AmitieDAO() {
        this.membreDAO = new MembreDAO();
    }
    
    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }
    
    /**
     * Envoyer une invitation d'amitié
     */
    public boolean envoyerInvitation(int expediteurId, int destinataireId, TypeAmi typeAmi) {
        String sql = "INSERT INTO invitation_amitie (expediteur_id, destinataire_id, type_ami_id, statut) VALUES (?, ?, ?, 'EN_ATTENTE')";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, expediteurId);
            stmt.setInt(2, destinataireId);
            stmt.setInt(3, getTypeAmiId(typeAmi));
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'envoi de l'invitation: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Accepter une invitation d'amitié
     */
    public boolean accepterInvitation(int invitationId) {
        String sqlUpdate = "UPDATE invitation_amitie SET statut = 'ACCEPTEE' WHERE id = ?";
        String sqlSelect = "SELECT expediteur_id, destinataire_id, type_ami_id FROM invitation_amitie WHERE id = ?";
        String sqlInsert = "INSERT INTO amitie (membre1_id, membre2_id, type_ami_id, acceptee) VALUES (?, ?, ?, TRUE)";
        
        try {
            Connection conn = getConnection();
            conn.setAutoCommit(false);
            
            try {
                // Récupérer les infos de l'invitation
                int expediteurId = 0, destinataireId = 0, typeAmiId = 1;
                try (PreparedStatement stmtSelect = conn.prepareStatement(sqlSelect)) {
                    stmtSelect.setInt(1, invitationId);
                    ResultSet rs = stmtSelect.executeQuery();
                    if (rs.next()) {
                        expediteurId = rs.getInt("expediteur_id");
                        destinataireId = rs.getInt("destinataire_id");
                        typeAmiId = rs.getInt("type_ami_id");
                    }
                }
                
                // Mettre à jour le statut de l'invitation
                try (PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate)) {
                    stmtUpdate.setInt(1, invitationId);
                    stmtUpdate.executeUpdate();
                }
                
                // Créer la relation d'amitié
                try (PreparedStatement stmtInsert = conn.prepareStatement(sqlInsert)) {
                    stmtInsert.setInt(1, expediteurId);
                    stmtInsert.setInt(2, destinataireId);
                    stmtInsert.setInt(3, typeAmiId);
                    stmtInsert.executeUpdate();
                }
                
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'acceptation de l'invitation: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Refuser une invitation d'amitié
     */
    public boolean refuserInvitation(int invitationId) {
        String sql = "UPDATE invitation_amitie SET statut = 'REFUSEE' WHERE id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, invitationId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors du refus de l'invitation: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Lister les invitations reçues par un membre
     */
    public List<Object[]> listerInvitationsRecues(int membreId) {
        List<Object[]> invitations = new ArrayList<>();
        String sql = "SELECT ia.id, m.id, m.nom, m.prenom, m.email, ta.libelle, ia.date_invitation " +
                     "FROM invitation_amitie ia " +
                     "JOIN membre m ON ia.expediteur_id = m.id " +
                     "JOIN type_ami ta ON ia.type_ami_id = ta.id " +
                     "WHERE ia.destinataire_id = ? AND ia.statut = 'EN_ATTENTE'";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, membreId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Object[] invitation = new Object[7];
                invitation[0] = rs.getInt(1);        // invitation_id
                invitation[1] = rs.getInt(2);        // expediteur_id
                invitation[2] = rs.getString(3);     // nom
                invitation[3] = rs.getString(4);     // prenom
                invitation[4] = rs.getString(5);     // email
                invitation[5] = rs.getString(6);     // type_ami
                invitation[6] = rs.getTimestamp(7);  // date_invitation
                invitations.add(invitation);
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des invitations: " + e.getMessage());
            e.printStackTrace();
        }
        return invitations;
    }
    
    /**
     * Retirer un ami de la liste d'amis
     */
    public boolean retirerAmi(int membreId, int amiId) {
        String sql = "DELETE FROM amitie WHERE (membre1_id = ? AND membre2_id = ?) OR (membre1_id = ? AND membre2_id = ?)";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, membreId);
            stmt.setInt(2, amiId);
            stmt.setInt(3, amiId);
            stmt.setInt(4, membreId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors du retrait de l'ami: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Lister les amis d'un membre
     */
    public List<Membre> listerAmis(int membreId) {
        List<Membre> amis = new ArrayList<>();
        String sql = "SELECT m.* FROM membre m " +
                     "JOIN amitie a ON (a.membre1_id = m.id OR a.membre2_id = m.id) " +
                     "WHERE (a.membre1_id = ? OR a.membre2_id = ?) AND m.id != ? AND a.acceptee = TRUE";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, membreId);
            stmt.setInt(2, membreId);
            stmt.setInt(3, membreId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                amis.add(extraireMembre(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des amis: " + e.getMessage());
            e.printStackTrace();
        }
        return amis;
    }
    
    /**
     * Lister les amis d'un membre par type
     */
    public List<Membre> listerAmisParType(int membreId, TypeAmi typeAmi) {
        List<Membre> amis = new ArrayList<>();
        String sql = "SELECT m.* FROM membre m " +
                     "JOIN amitie a ON (a.membre1_id = m.id OR a.membre2_id = m.id) " +
                     "WHERE (a.membre1_id = ? OR a.membre2_id = ?) AND m.id != ? " +
                     "AND a.acceptee = TRUE AND a.type_ami_id = ?";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, membreId);
            stmt.setInt(2, membreId);
            stmt.setInt(3, membreId);
            stmt.setInt(4, getTypeAmiId(typeAmi));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                amis.add(extraireMembre(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des amis par type: " + e.getMessage());
            e.printStackTrace();
        }
        return amis;
    }
    
    /**
     * Modifier le type d'amitié
     */
    public boolean modifierTypeAmitie(int membreId, int amiId, TypeAmi nouveauType) {
        String sql = "UPDATE amitie SET type_ami_id = ? WHERE (membre1_id = ? AND membre2_id = ?) OR (membre1_id = ? AND membre2_id = ?)";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, getTypeAmiId(nouveauType));
            stmt.setInt(2, membreId);
            stmt.setInt(3, amiId);
            stmt.setInt(4, amiId);
            stmt.setInt(5, membreId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur lors de la modification du type d'amitié: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Obtenir le type d'amitié entre deux membres
     */
    public TypeAmi getTypeAmitie(int membreId, int amiId) {
        String sql = "SELECT ta.libelle FROM type_ami ta " +
                     "JOIN amitie a ON a.type_ami_id = ta.id " +
                     "WHERE (a.membre1_id = ? AND a.membre2_id = ?) OR (a.membre1_id = ? AND a.membre2_id = ?)";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, membreId);
            stmt.setInt(2, amiId);
            stmt.setInt(3, amiId);
            stmt.setInt(4, membreId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return getTypeAmiFromLibelle(rs.getString("libelle"));
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération du type d'amitié: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Vérifier si deux membres sont amis
     */
    public boolean sontAmis(int membreId1, int membreId2) {
        String sql = "SELECT COUNT(*) FROM amitie WHERE ((membre1_id = ? AND membre2_id = ?) OR (membre1_id = ? AND membre2_id = ?)) AND acceptee = TRUE";
        
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, membreId1);
            stmt.setInt(2, membreId2);
            stmt.setInt(3, membreId2);
            stmt.setInt(4, membreId1);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la vérification de l'amitié: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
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
