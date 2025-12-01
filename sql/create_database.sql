-- Script de création de la base de données netAtlas
-- Pour MySQL

-- Création de la base de données
CREATE DATABASE IF NOT EXISTS netatlas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE netatlas;

-- Table des membres
CREATE TABLE IF NOT EXISTS membre (
    id INT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL UNIQUE,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    mot_de_passe VARCHAR(255) NOT NULL,
    est_valide BOOLEAN DEFAULT FALSE,
    nombre_avertissements INT DEFAULT 0,
    est_moderateur BOOLEAN DEFAULT FALSE,
    est_administrateur BOOLEAN DEFAULT FALSE,
    date_inscription TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table des types d'amis
CREATE TABLE IF NOT EXISTS type_ami (
    id INT PRIMARY KEY AUTO_INCREMENT,
    libelle VARCHAR(50) NOT NULL UNIQUE
);

-- Insertion des types d'amis prédéfinis
INSERT INTO type_ami (libelle) VALUES 
    ('Ami normal'),
    ('Amis proches'),
    ('Connaissances'),
    ('Famille');

-- Table des relations d'amitié
CREATE TABLE IF NOT EXISTS amitie (
    id INT PRIMARY KEY AUTO_INCREMENT,
    membre1_id INT NOT NULL,
    membre2_id INT NOT NULL,
    type_ami_id INT DEFAULT 1,
    acceptee BOOLEAN DEFAULT FALSE,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (membre1_id) REFERENCES membre(id) ON DELETE CASCADE,
    FOREIGN KEY (membre2_id) REFERENCES membre(id) ON DELETE CASCADE,
    FOREIGN KEY (type_ami_id) REFERENCES type_ami(id),
    UNIQUE KEY unique_amitie (membre1_id, membre2_id)
);

-- Table des ressources
CREATE TABLE IF NOT EXISTS ressource (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(255) NOT NULL,
    type_ressource ENUM('MESSAGE', 'PHOTO', 'VIDEO', 'LIEN_WEB') NOT NULL,
    -- Pour les messages
    contenu TEXT,
    -- Pour les photos/vidéos
    taille_mo DECIMAL(10, 2),
    chemin_fichier VARCHAR(500),
    -- Pour les liens web
    url VARCHAR(500),
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table des publications
CREATE TABLE IF NOT EXISTS publication (
    id INT PRIMARY KEY AUTO_INCREMENT,
    auteur_id INT NOT NULL,
    ressource_id INT NOT NULL,
    visibilite_type_ami_id INT DEFAULT 1,
    date_publication TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (auteur_id) REFERENCES membre(id) ON DELETE CASCADE,
    FOREIGN KEY (ressource_id) REFERENCES ressource(id) ON DELETE CASCADE,
    FOREIGN KEY (visibilite_type_ami_id) REFERENCES type_ami(id)
);

-- Table des avertissements
CREATE TABLE IF NOT EXISTS avertissement (
    id INT PRIMARY KEY AUTO_INCREMENT,
    membre_id INT NOT NULL,
    moderateur_id INT NOT NULL,
    publication_id INT,
    motif TEXT NOT NULL,
    date_avertissement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (membre_id) REFERENCES membre(id) ON DELETE CASCADE,
    FOREIGN KEY (moderateur_id) REFERENCES membre(id) ON DELETE CASCADE,
    FOREIGN KEY (publication_id) REFERENCES publication(id) ON DELETE SET NULL
);

-- Table des invitations d'amitié (demandes en attente)
CREATE TABLE IF NOT EXISTS invitation_amitie (
    id INT PRIMARY KEY AUTO_INCREMENT,
    expediteur_id INT NOT NULL,
    destinataire_id INT NOT NULL,
    type_ami_id INT DEFAULT 1,
    date_invitation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    statut ENUM('EN_ATTENTE', 'ACCEPTEE', 'REFUSEE') DEFAULT 'EN_ATTENTE',
    FOREIGN KEY (expediteur_id) REFERENCES membre(id) ON DELETE CASCADE,
    FOREIGN KEY (destinataire_id) REFERENCES membre(id) ON DELETE CASCADE,
    FOREIGN KEY (type_ami_id) REFERENCES type_ami(id),
    UNIQUE KEY unique_invitation (expediteur_id, destinataire_id)
);

-- Index pour améliorer les performances
CREATE INDEX idx_membre_email ON membre(email);
CREATE INDEX idx_amitie_membre1 ON amitie(membre1_id);
CREATE INDEX idx_amitie_membre2 ON amitie(membre2_id);
CREATE INDEX idx_publication_auteur ON publication(auteur_id);
CREATE INDEX idx_avertissement_membre ON avertissement(membre_id);

-- Données de test
-- Administrateur par défaut
INSERT INTO membre (email, nom, prenom, mot_de_passe, est_valide, est_administrateur) 
VALUES ('admin@netatlas.com', 'Admin', 'NetAtlas', 'admin123', TRUE, TRUE);

-- Modérateur par défaut
INSERT INTO membre (email, nom, prenom, mot_de_passe, est_valide, est_moderateur) 
VALUES ('moderateur@netatlas.com', 'Moderateur', 'NetAtlas', 'mod123', TRUE, TRUE);

-- Quelques membres pour tester
INSERT INTO membre (email, nom, prenom, mot_de_passe, est_valide) VALUES 
('jean.dupont@email.com', 'Dupont', 'Jean', 'password123', TRUE),
('marie.martin@email.com', 'Martin', 'Marie', 'password123', TRUE),
('pierre.durand@email.com', 'Durand', 'Pierre', 'password123', FALSE);

SELECT 'Base de données netAtlas créée avec succès!' AS message;
