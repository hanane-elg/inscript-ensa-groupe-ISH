# Inscript'ENSA — Groupe ISH

- **Membres :** EL GAFIF Hanane, EL KHARFI Imane, EL HADDADI Sabrine
- **Dépôt Git :** https://github.com/hanane-elg/inscript-ensa-groupe-ISH
- **Version rendue :** v2 (étiquette `tp2`)

## Lancer la version

1. **Base de données :** démarrer MySQL (XAMPP), ouvrir phpMyAdmin > onglet *SQL* et exécuter `sql/inscript_ensa.sql` (crée la base `inscript_ensa`, la table `module` avec 6 modules et l'utilisateur `inscript` / `inscript2026`).
2. **Bibliothèques :** vérifier la présence des trois `.jar` dans `src/main/webapp/WEB-INF/lib/` :
   - `jakarta.servlet.jsp.jstl-api-3.0.2.jar`
   - `jakarta.servlet.jsp.jstl-3.0.1.jar`
   - `mysql-connector-j-<version>.jar`
3. **Serveur :** déployer le projet dans Eclipse sur **Tomcat 11 (JDK 21)** (*Run As > Run on Server*). Arrêter tout autre serveur utilisant le port `8080`.
4. **Accès :** http://localhost:8080/inscript/

## Comptes de test

| Identifiant | Mot de passe | Rôle |
|---|---|---|
| `D130000101` | `salma2026` | Étudiant (GI) |
| `D130000102` | `ahmed2026` | Étudiant (GM) |
| `D130000103` | `youssef2026` | Étudiant (GI) |
| `D130000104` | `hajar2026` | Étudiant (GI) |
| `admin` | `admin2026` | Administrateur |

## Ce qui fonctionne

- Persistance des modules dans MySQL via `ModuleDao` / `ModuleDaoJdbc` (`PreparedStatement` partout, protection contre l'injection SQL).
- Architecture MVC : les servlets délèguent l'affichage par `forward` vers les vues JSP dans `WEB-INF/vues/` (EL, JSTL et `<c:out>` contre XSS).
- Fragments mutualisés en `entete.jspf` et `pied.jspf` (affichant l'URL initiale grâce à `jakarta.servlet.forward.request_uri`).
- Création et suppression de modules côté administrateur (`NouveauModuleServlet`, `SupprimerModuleServlet`).
- Protection de la dernière place assurée par `prendrePlace` (`UPDATE ... WHERE code = ? AND places > 0`), sans `synchronized`.
- Gestion de session, panier, filtres (`JournalFilter`, `MaintenanceFilter`, `AuthFilter`, `AdminFilter`) et listeners conservés de la v1.
- Extension CSV : export `/catalogue.csv` via la vue `catalogue-csv.jsp`.

## Ce qui manque ou reste en mémoire

- Les étudiants et les inscriptions sont encore stockés en mémoire dans `Donnees` (perdus au redémarrage de Tomcat) : seront migrés vers MySQL avec JPA au TP 3.
- Pas encore de transaction atomique regroupant `prendrePlace` et l'enregistrement de l'inscription (sera résolu avec les EJB transactionnels au TP 3).
- Création automatique d'une session sur `/modules` par les JSP (`session="true"` par défaut).
