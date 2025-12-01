# netAtlas - Réseau Social

## Description
Application Java de réseau social permettant aux membres de créer un réseau d'amis et d'échanger des contenus.

## ⚙️ Configuration JDBC

- **URL:** `jdbc:mysql://localhost:3306/netatlas`
- **User:** `root`
- **Password:** *(vide - pas de mot de passe)*
- **phpMyAdmin:** http://localhost/phpmyadmin/

## Structure du Projet

```
NETATLAS/
├── src/
│   └── com/
│       └── netatlas/
│           ├── Main.java                    # Point d'entrée de l'application
│           ├── model/                       # Classes modèles
│           │   ├── Membre.java
│           │   ├── TypeAmi.java
│           │   ├── Amitie.java
│           │   ├── Ressource.java
│           │   ├── Message.java
│           │   ├── PhotoVideo.java
│           │   ├── LienWeb.java
│           │   ├── Publication.java
│           │   └── Avertissement.java
│           ├── dao/                         # Data Access Objects (JDBC)
│           │   ├── MembreDAO.java
│           │   ├── AmitieDAO.java
│           │   ├── RessourceDAO.java
│           │   ├── PublicationDAO.java
│           │   └── AvertissementDAO.java
│           ├── db/                          # Connexion base de données
│           │   └── DatabaseConnection.java
│           ├── service/                     # Services métier
│           │   ├── MembreService.java
│           │   ├── AdminService.java
│           │   ├── AmitieService.java
│           │   ├── PublicationService.java
│           │   └── ModerateurService.java
│           └── test/                        # Classes de test
│               └── TestNetAtlas.java
├── lib/
│   └── mysql-connector-j-8.0.33.jar         # Driver JDBC MySQL
├── bin/                                      # Fichiers compilés
├── run.bat                                   # Script d'exécution
├── download_jdbc.bat                         # Script téléchargement JDBC
└── sql/
    └── create_database.sql                  # Script de création de la base
```

## Prérequis

1. **Java JDK 8** ou supérieur
2. **XAMPP/WAMP** avec MySQL (phpMyAdmin)
3. **MySQL Connector/J** ✅ (déjà inclus dans lib/)

## 🚀 Installation Rapide

### Étape 1: Créer la base de données

1. Ouvrez **phpMyAdmin**: http://localhost/phpmyadmin/
2. Cliquez sur **"Importer"** (en haut)
3. Choisissez le fichier: `sql/create_database.sql`
4. Cliquez sur **"Exécuter"**

### Étape 2: Exécuter l'application

**Option 1 - Double-cliquez sur `run.bat`**

**Option 2 - En ligne de commande:**
```bash
# Lancer l'application principale
java -cp "bin;lib\*" com.netatlas.Main

# Lancer les tests
java -cp "bin;lib\*" com.netatlas.test.TestNetAtlas
```

### Recompilation (si modification du code)
```bash
javac -encoding UTF-8 -cp "lib\*" -d bin src\com\netatlas\model\*.java src\com\netatlas\db\*.java src\com\netatlas\dao\*.java src\com\netatlas\service\*.java src\com\netatlas\*.java src\com\netatlas\test\*.java
```

## Fonctionnalités

### Membres
- ✅ Inscription (validation par administrateur)
- ✅ Connexion/Déconnexion
- ✅ Recherche de membres

### Gestion des amis
- ✅ Envoyer une invitation d'amitié
- ✅ Accepter/Refuser une invitation
- ✅ Retirer un ami
- ✅ Types d'amis : Normal, Proches, Connaissances, Famille

### Publications
- ✅ Publier un message
- ✅ Publier une photo/vidéo
- ✅ Publier un lien web
- ✅ Visibilité par type d'ami

### Administration
- ✅ Valider les inscriptions
- ✅ Supprimer des membres
- ✅ Lister tous les membres

### Modération
- ✅ Consulter les publications
- ✅ Avertir un membre
- ✅ Supprimer une publication
- ✅ Suppression automatique après 3 avertissements

## Comptes par défaut

| Email | Mot de passe | Rôle |
|-------|--------------|------|
| admin@netatlas.com | admin123 | Administrateur |
| moderateur@netatlas.com | mod123 | Modérateur |
| jean.dupont@email.com | password123 | Membre |
| marie.martin@email.com | password123 | Membre |

## Diagrammes UML

Consultez le TD pour les diagrammes :
1. Diagramme des cas d'utilisation
2. Diagramme de séquence "Publier contenu"
3. Diagramme de classes

## Auteur
Projet réalisé dans le cadre du TD netAtlas
