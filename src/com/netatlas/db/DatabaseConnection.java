package com.netatlas.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe singleton pour gérer la connexion à la base de données
 * Configuration pour phpMyAdmin sur localhost avec root sans mot de passe
 */
public class DatabaseConnection {
    
    // Configuration de la base de données MySQL (phpMyAdmin - localhost)
    private static final String URL = "jdbc:mysql://localhost:3306/netatlas?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Pas de mot de passe pour root
    
    private static DatabaseConnection instance;
    private Connection connection;
    
    private DatabaseConnection() {
        try {
            // Charger le driver MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Erreur: Driver MySQL non trouvé. Assurez-vous d'avoir le connector MySQL dans le classpath.");
            e.printStackTrace();
        }
    }
    
    /**
     * Obtenir l'instance unique de DatabaseConnection (Singleton)
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    /**
     * Obtenir la connexion à la base de données
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Connexion à la base de données établie avec succès!");
        }
        return connection;
    }
    
    /**
     * Fermer la connexion
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Connexion fermée.");
            } catch (SQLException e) {
                System.err.println("Erreur lors de la fermeture de la connexion.");
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Tester la connexion
     */
    public boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Échec du test de connexion: " + e.getMessage());
            return false;
        }
    }
}
