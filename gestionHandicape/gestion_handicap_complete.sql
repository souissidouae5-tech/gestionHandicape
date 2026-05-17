CREATE DATABASE IF NOT EXISTS gestion_handicap
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE gestion_handicap;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS piece_jointe_demande;
DROP TABLE IF EXISTS piece_jointe_reclamation;
DROP TABLE IF EXISTS historique_action;
DROP TABLE IF EXISTS notification;
DROP TABLE IF EXISTS rapport;
DROP TABLE IF EXISTS archive;
DROP TABLE IF EXISTS demande;
DROP TABLE IF EXISTS reclamation;
DROP TABLE IF EXISTS etudiant_handicape;
DROP TABLE IF EXISTS compte;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE compte (
  id_compte INT AUTO_INCREMENT PRIMARY KEY,
  login VARCHAR(120) NOT NULL UNIQUE,
  mot_de_passe VARCHAR(255) NOT NULL,
  email VARCHAR(160) NOT NULL UNIQUE,
  role VARCHAR(40) NOT NULL,
  date_creation DATE NOT NULL DEFAULT (CURRENT_DATE),
  actif BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE etudiant_handicape (
  id_compte INT PRIMARY KEY,
  cne VARCHAR(30) NOT NULL UNIQUE,
  nom VARCHAR(80) NOT NULL,
  prenom VARCHAR(80) NOT NULL,
  type_handicape VARCHAR(120) NOT NULL,
  filliere VARCHAR(120) NOT NULL,
  annee INT NOT NULL DEFAULT 0,
  tel VARCHAR(30),
  CONSTRAINT fk_etudiant_compte
    FOREIGN KEY (id_compte) REFERENCES compte (id_compte)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE demande (
  id_demande INT AUTO_INCREMENT PRIMARY KEY,
  titre VARCHAR(160) NOT NULL,
  description TEXT NOT NULL,
  type_demande ENUM(
    'AMENAGEMENT_EXAMEN',
    'ASSISTANCE_PEDAGOGIQUE',
    'ACCESSIBILITE_INFRASTRUCTURE',
    'AUTRE'
  ) NOT NULL DEFAULT 'AUTRE',
  statut ENUM('EN_ATTENTE', 'EN_COURS', 'TRAITEE', 'REJETEE')
    NOT NULL DEFAULT 'EN_ATTENTE',
  priorite VARCHAR(30) NOT NULL DEFAULT 'NORMALE',
  date_creation DATE NOT NULL DEFAULT (CURRENT_DATE),
  date_traitement DATE NULL,
  id_etudiant INT NOT NULL,
  CONSTRAINT fk_demande_etudiant
    FOREIGN KEY (id_etudiant) REFERENCES etudiant_handicape (id_compte)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE reclamation (
  id_reclamation INT AUTO_INCREMENT PRIMARY KEY,
  objet VARCHAR(160) NOT NULL,
  contenu TEXT NOT NULL,
  statut ENUM('NOUVELLE', 'EN_COURS_TRAITEMENT', 'RESOLUE', 'FERMEE')
    NOT NULL DEFAULT 'NOUVELLE',
  date_creation DATE NOT NULL DEFAULT (CURRENT_DATE),
  reponse_administrative TEXT NULL,
  id_compte INT NOT NULL,
  CONSTRAINT fk_reclamation_compte
    FOREIGN KEY (id_compte) REFERENCES compte (id_compte)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE piece_jointe_demande (
  id_piece INT AUTO_INCREMENT PRIMARY KEY,
  nom_fichier VARCHAR(255) NOT NULL,
  type_mime VARCHAR(120),
  taille BIGINT NOT NULL DEFAULT 0,
  chemin_fichier VARCHAR(500) NOT NULL,
  id_demande INT NOT NULL,
  date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_piece_demande
    FOREIGN KEY (id_demande) REFERENCES demande (id_demande)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE piece_jointe_reclamation (
  id_piece INT AUTO_INCREMENT PRIMARY KEY,
  nom_fichier VARCHAR(255) NOT NULL,
  type_mime VARCHAR(120),
  taille BIGINT NOT NULL DEFAULT 0,
  chemin_fichier VARCHAR(500) NOT NULL,
  id_reclamation INT NOT NULL,
  date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_piece_reclamation
    FOREIGN KEY (id_reclamation) REFERENCES reclamation (id_reclamation)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE notification (
  id_notification INT AUTO_INCREMENT PRIMARY KEY,
  titre VARCHAR(160) NOT NULL,
  message TEXT NOT NULL,
  id_compte INT NOT NULL,
  lu BOOLEAN NOT NULL DEFAULT FALSE,
  date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_notification_compte
    FOREIGN KEY (id_compte) REFERENCES compte (id_compte)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE historique_action (
  id_action INT AUTO_INCREMENT PRIMARY KEY,
  type_action VARCHAR(80) NOT NULL,
  description TEXT NOT NULL,
  id_compte INT NOT NULL,
  id_reclamation INT NOT NULL,
  date_action TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_historique_compte
    FOREIGN KEY (id_compte) REFERENCES compte (id_compte)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_historique_reclamation
    FOREIGN KEY (id_reclamation) REFERENCES reclamation (id_reclamation)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE rapport (
  id_rapport INT AUTO_INCREMENT PRIMARY KEY,
  titre VARCHAR(160) NOT NULL,
  format VARCHAR(30) NOT NULL,
  chemin_fichier VARCHAR(500) NOT NULL,
  id_compte INT NOT NULL,
  date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_rapport_compte
    FOREIGN KEY (id_compte) REFERENCES compte (id_compte)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE archive (
  id_archive INT AUTO_INCREMENT PRIMARY KEY,
  type_element VARCHAR(80) NOT NULL,
  id_element INT NOT NULL,
  contenu_json JSON NULL,
  archived_by INT NOT NULL,
  motif VARCHAR(255),
  date_archivage TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_archive_compte
    FOREIGN KEY (archived_by) REFERENCES compte (id_compte)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

INSERT INTO compte
  (id_compte, login, mot_de_passe, email, role, date_creation, actif)
VALUES
  (1, 'admin@uir.ac.ma', 'admin', 'admin@uir.ac.ma', 'ADMIN', CURRENT_DATE, TRUE),
  (2, 'etudiant@uir.ac.ma', '1234', 'etudiant@uir.ac.ma', 'ETUDIANT', CURRENT_DATE, TRUE),
  (3, 'yassine@uir.ac.ma', '1234', 'yassine@uir.ac.ma', 'ETUDIANT', CURRENT_DATE, TRUE),
  (4, 'meryem@uir.ac.ma', '1234', 'meryem@uir.ac.ma', 'ETUDIANT', CURRENT_DATE, TRUE);

INSERT INTO etudiant_handicape
  (id_compte, cne, nom, prenom, type_handicape, filliere, annee, tel)
VALUES
  (2, 'CNE001', 'Benali', 'Sara', 'Moteur', 'Informatique', 2, '0600000000'),
  (3, 'CNE002', 'Yassine', '', 'Autre', '', 0, ''),
  (4, 'CNE003', 'Meryem', '', 'Autre', '', 0, '');

INSERT INTO demande
  (titre, description, type_demande, statut, priorite, id_etudiant)
VALUES
  ('Amenagement examen', 'Besoin de temps supplementaire pendant les examens.',
   'AMENAGEMENT_EXAMEN', 'EN_ATTENTE', 'NORMALE', 2),
  ('Assistance pedagogique', 'Besoin d accompagnement pedagogique.',
   'ASSISTANCE_PEDAGOGIQUE', 'EN_COURS', 'NORMALE', 3);

INSERT INTO reclamation
  (objet, contenu, statut, id_compte)
VALUES
  ('Acces salle', 'Difficulte d acces a une salle au deuxieme etage.',
   'NOUVELLE', 2),
  ('Retard traitement', 'Ma demande est toujours en attente.',
   'EN_COURS_TRAITEMENT', 3);

INSERT INTO notification
  (titre, message, id_compte)
VALUES
  ('Bienvenue', 'Base de donnees initialisee avec succes.', 1),
  ('Compte cree', 'Votre compte etudiant est actif.', 2),
  ('Compte cree', 'Votre compte etudiant est actif.', 3),
  ('Compte cree', 'Votre compte etudiant est actif.', 4);

INSERT INTO rapport
  (titre, format, chemin_fichier, id_compte)
VALUES
  ('Rapport initial', 'PDF', 'rapports/rapport_initial.pdf', 1);

INSERT INTO archive
  (type_element, id_element, contenu_json, archived_by, motif)
VALUES
  ('DEMANDE', 1, JSON_OBJECT('titre', 'Amenagement examen'), 1, 'Archive de test');
