-- Séance 4 / TP 3 : REMPLACE la base. module gagne la colonne version ; etudiant et inscription apparaissent.
-- (Reconstitué d'après le sujet.) Les mots de passe sont ajoutés à part : voir ajout_mots_de_passe.sql.
DROP DATABASE IF EXISTS inscript_ensa;
CREATE DATABASE inscript_ensa CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE inscript_ensa;

CREATE TABLE module (
    code     VARCHAR(4)   NOT NULL PRIMARY KEY,
    intitule VARCHAR(100) NOT NULL,
    filiere  VARCHAR(2)   NOT NULL,
    semestre INT          NOT NULL,
    places   INT          NOT NULL,
    version  INT          NOT NULL DEFAULT 0,
    CONSTRAINT ck_module_semestre CHECK (semestre BETWEEN 1 AND 10),
    CONSTRAINT ck_module_places   CHECK (places >= 0)
) ENGINE=InnoDB;

CREATE TABLE etudiant (
    id      BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    cne     VARCHAR(10)  NOT NULL UNIQUE,
    nom     VARCHAR(50)  NOT NULL,
    prenom  VARCHAR(50)  NOT NULL,
    filiere VARCHAR(2)   NOT NULL
) ENGINE=InnoDB;

CREATE TABLE inscription (
    id               BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    etudiant_id      BIGINT      NOT NULL,
    module_code      VARCHAR(4)  NOT NULL,
    date_inscription DATE        NOT NULL,
    CONSTRAINT uq_inscription UNIQUE (etudiant_id, module_code),   -- R2, aussi garantie par la base
    CONSTRAINT fk_insc_etudiant FOREIGN KEY (etudiant_id) REFERENCES etudiant (id),
    CONSTRAINT fk_insc_module   FOREIGN KEY (module_code) REFERENCES module (code)
) ENGINE=InnoDB;

INSERT INTO module (code, intitule, filiere, semestre, places) VALUES
 ('M231', 'Technologie Jakarta EE et frameworks avancés', 'GI', 3, 39),   -- 40 - Youssef
 ('M232', 'Bases de données avancées et NoSQL',            'GI', 3, 34),   -- 35 - Youssef
 ('M233', 'Réseaux et sécurité',                           'GI', 3, 0),    -- complet (Hajar)
 ('M241', 'Intelligence artificielle',                     'GI', 4, 30),
 ('M311', 'Mécanique des fluides',                         'GM', 3, 25),
 ('M312', 'Conception assistée par ordinateur',            'GM', 3, 20);

INSERT INTO etudiant (cne, nom, prenom, filiere) VALUES
 ('D130000101', 'Alaoui',     'Salma',   'GI'),
 ('D130000102', 'Bennani',    'Ahmed',   'GM'),
 ('D130000103', 'El Idrissi', 'Youssef', 'GI'),
 ('D130000104', 'Tazi',       'Hajar',   'GI');

INSERT INTO inscription (etudiant_id, module_code, date_inscription)
SELECT id, 'M231', CURDATE() FROM etudiant WHERE cne = 'D130000103';
INSERT INTO inscription (etudiant_id, module_code, date_inscription)
SELECT id, 'M232', CURDATE() FROM etudiant WHERE cne = 'D130000103';
INSERT INTO inscription (etudiant_id, module_code, date_inscription)
SELECT id, 'M233', CURDATE() FROM etudiant WHERE cne = 'D130000104';

DROP USER IF EXISTS 'inscript'@'localhost';
CREATE USER 'inscript'@'localhost' IDENTIFIED BY 'inscript2026';
GRANT SELECT, INSERT, UPDATE, DELETE ON inscript_ensa.* TO 'inscript'@'localhost';
FLUSH PRIVILEGES;
