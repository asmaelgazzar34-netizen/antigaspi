CREATE DATABASE IF NOT EXISTS antigaspi CHARACTER SET utf8mb4;
USE antigaspi;
CREATE TABLE IF NOT EXISTS utilisateur (id BIGINT AUTO_INCREMENT PRIMARY KEY, nom VARCHAR(255), email VARCHAR(255) UNIQUE, motDePasse VARCHAR(255), role VARCHAR(255));
CREATE TABLE IF NOT EXISTS commerce (id BIGINT AUTO_INCREMENT PRIMARY KEY, nom VARCHAR(255), adresse VARCHAR(255), proprietaire_id BIGINT, FOREIGN KEY (proprietaire_id) REFERENCES utilisateur(id));
CREATE TABLE IF NOT EXISTS panier (id BIGINT AUTO_INCREMENT PRIMARY KEY, titre VARCHAR(255), prix DECIMAL(38,2), stock INT NOT NULL, limiteRetrait DATETIME(6), commerce_id BIGINT, FOREIGN KEY (commerce_id) REFERENCES commerce(id));
CREATE TABLE IF NOT EXISTS reservation (id BIGINT AUTO_INCREMENT PRIMARY KEY, client_id BIGINT, panier_id BIGINT, date DATETIME(6), statut VARCHAR(255), FOREIGN KEY (client_id) REFERENCES utilisateur(id), FOREIGN KEY (panier_id) REFERENCES panier(id));
-- Données de démonstration (base vide), mot de passe : test1234
INSERT INTO utilisateur VALUES (1,'Admin','admin@test.ma','DUzDH/CIWqupn/FWJZK/hg==:ANKv/NbeK5lJgooxPa8nrkiLLjsDOxZTRwCIr4o+0mg=','ADMIN');
INSERT INTO utilisateur VALUES (2,'Boulangerie','commerce@test.ma','X1M3gnwbSf/z3D3Bwv5Nqg==:Bx7iBVcrN2WUzwjjka/1pb7XoOZELL26wTKNtogp7pE=','COMMERCANT');
INSERT INTO utilisateur VALUES (3,'Client','client@test.ma','fdyMfpBiAfbhifRE0J255A==:a1y4ln0FqYvKd57+Nf+wAx4n81OzywOHBU7u+hGoUjc=','CLIENT');
INSERT INTO commerce VALUES (1,'Boulangerie Atlas','Guéliz',2);
INSERT INTO panier VALUES (1,'Panier surprise',25,3,NOW() + INTERVAL 2 DAY,1);
