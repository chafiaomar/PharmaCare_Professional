CREATE DATABASE IF NOT EXISTS gestion_pharmacie
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gestion_pharmacie;

CREATE TABLE IF NOT EXISTS utilisateur (
 id INT AUTO_INCREMENT PRIMARY KEY,
 nom_utilisateur VARCHAR(60) NOT NULL UNIQUE,
 mot_de_passe VARCHAR(100) NOT NULL,
 role VARCHAR(30) NOT NULL DEFAULT 'ADMIN'
);

CREATE TABLE IF NOT EXISTS fournisseur (
 id INT AUTO_INCREMENT PRIMARY KEY,
 nom VARCHAR(120) NOT NULL,
 telephone VARCHAR(30), email VARCHAR(120), adresse VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS client (
 id INT AUTO_INCREMENT PRIMARY KEY,
 nom VARCHAR(120) NOT NULL, telephone VARCHAR(30), email VARCHAR(120)
);

CREATE TABLE IF NOT EXISTS medicament (
 id INT AUTO_INCREMENT PRIMARY KEY,
 nom VARCHAR(150) NOT NULL, categorie VARCHAR(100),
 prix_achat DECIMAL(10,2) NOT NULL DEFAULT 0,
 prix_vente DECIMAL(10,2) NOT NULL DEFAULT 0,
 stock INT NOT NULL DEFAULT 0, seuil_alerte INT NOT NULL DEFAULT 5,
 date_expiration DATE, fournisseur_id INT,
 CONSTRAINT fk_med_fournisseur FOREIGN KEY (fournisseur_id)
 REFERENCES fournisseur(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS vente (
 id INT AUTO_INCREMENT PRIMARY KEY, client_id INT,
 date_vente TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 total DECIMAL(12,2) NOT NULL DEFAULT 0,
 CONSTRAINT fk_vente_client FOREIGN KEY (client_id)
 REFERENCES client(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS ligne_vente (
 id INT AUTO_INCREMENT PRIMARY KEY, vente_id INT NOT NULL,
 medicament_id INT NOT NULL, quantite INT NOT NULL,
 prix_unitaire DECIMAL(10,2) NOT NULL, sous_total DECIMAL(12,2) NOT NULL,
 CONSTRAINT fk_ligne_vente FOREIGN KEY (vente_id) REFERENCES vente(id) ON DELETE CASCADE,
 CONSTRAINT fk_ligne_medicament FOREIGN KEY (medicament_id) REFERENCES medicament(id)
);

CREATE TABLE IF NOT EXISTS approvisionnement (
 id INT AUTO_INCREMENT PRIMARY KEY, fournisseur_id INT,
 date_approvisionnement TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 total DECIMAL(12,2) NOT NULL DEFAULT 0,
 CONSTRAINT fk_appro_fournisseur FOREIGN KEY (fournisseur_id)
 REFERENCES fournisseur(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS ligne_approvisionnement (
 id INT AUTO_INCREMENT PRIMARY KEY, approvisionnement_id INT NOT NULL,
 medicament_id INT NOT NULL, quantite INT NOT NULL,
 prix_unitaire DECIMAL(10,2) NOT NULL, sous_total DECIMAL(12,2) NOT NULL,
 CONSTRAINT fk_ligne_appro FOREIGN KEY (approvisionnement_id)
 REFERENCES approvisionnement(id) ON DELETE CASCADE,
 CONSTRAINT fk_ligne_appro_med FOREIGN KEY (medicament_id) REFERENCES medicament(id)
);

INSERT IGNORE INTO utilisateur(nom_utilisateur,mot_de_passe,role)
VALUES ('admin','admin123','ADMIN');
