-- TP 3, étape 1.2 : à exécuter en root (l'utilisateur inscript ne peut pas modifier une table).
-- C'est la dernière version où les mots de passe sont en clair.
USE inscript_ensa;
ALTER TABLE etudiant ADD mot_de_passe VARCHAR(100) NOT NULL DEFAULT '';
UPDATE etudiant SET mot_de_passe = 'salma2026'   WHERE cne = 'D130000101';
UPDATE etudiant SET mot_de_passe = 'ahmed2026'   WHERE cne = 'D130000102';
UPDATE etudiant SET mot_de_passe = 'youssef2026' WHERE cne = 'D130000103';
UPDATE etudiant SET mot_de_passe = 'hajar2026'   WHERE cne = 'D130000104';
