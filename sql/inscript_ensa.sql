-- Secours : à n'utiliser que si vous n'avez pas le script inscript_ensa.sql fourni par l'enseignant (séance 3).
-- Base inscript_ensa, table module (6 modules de départ), utilisateur inscript / inscript2026.
DROP DATABASE IF EXISTS inscript_ensa;
CREATE DATABASE inscript_ensa CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE inscript_ensa;

CREATE TABLE module (
    code     VARCHAR(4)   NOT NULL,
    intitule VARCHAR(150) NOT NULL,
    filiere  VARCHAR(5)   NOT NULL,
    semestre TINYINT      NOT NULL,
    places   INT          NOT NULL,
    PRIMARY KEY (code)
) ENGINE=InnoDB;

INSERT INTO module (code, intitule, filiere, semestre, places) VALUES
    ('M231', 'Technologie Jakarta EE et frameworks avancés', 'GI', 3, 40),
    ('M232', 'Bases de données avancées et NoSQL',           'GI', 3, 35),
    ('M233', 'Réseaux et sécurité',                          'GI', 3, 0),
    ('M241', 'Intelligence artificielle',                    'GI', 4, 30),
    ('M311', 'Mécanique des fluides',                        'GM', 3, 25),
    ('M312', 'Conception assistée par ordinateur',           'GM', 3, 20);

-- Droits limités : lire et écrire dans cette base seulement
CREATE USER IF NOT EXISTS 'inscript'@'localhost' IDENTIFIED BY 'inscript2026';
GRANT SELECT, INSERT, UPDATE, DELETE ON inscript_ensa.* TO 'inscript'@'localhost';
FLUSH PRIVILEGES;

SELECT * FROM module ORDER BY filiere, semestre, code;
