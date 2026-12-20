# Inscript'ENSA — Groupe ISH

- **Membres :** EL GAFIF Hanane, EL KHARFI Imane, EL HADDADI Sabrine
- **Dépôt Git :** https://github.com/hanane-elg/inscript-ensa-groupe-ISH
- **Version rendue :** v4 (étiquette `tp4`)

## Lancer la version

1. **Base de données :** démarrer MySQL (XAMPP), ouvrir phpMyAdmin > onglet *SQL* et exécuter les scripts SQL du dossier `sql/` (`sql/inscript_ensa_s4.sql` et `sql/ajout_mots_de_passe.sql`) pour créer la base `inscript_ensa` et l'utilisateur `inscript` / `inscript2026`.
2. **Source de données (DataSource) :** dans **GlassFish**, ajouter le pilote `mysql-connector-j` au domaine (`domain1`), créer le pool JDBC `inscriptPool` pointant vers `inscript_ensa` et la ressource JNDI `jdbc/inscript`.
3. **Compilation et déploiement :** vérifier que le port `8080` est libre (arrêter Tomcat si nécessaire), compiler avec `mvn clean package` (JDK 21), puis déployer le `.war` sur GlassFish :
   ```bat
   asadmin start-domain domain1
   asadmin deploy --force --contextroot /inscript target\inscript.war
   ```
4. **Accès :**
   - Application Web : http://localhost:8080/inscript/
   - Interface JSF (Jakarta Faces) : http://localhost:8080/inscript/catalogue.xhtml 
   - API REST (JSON) : http://localhost:8080/inscript/api/modules

## Comptes de test

| Identifiant | Mot de passe | Rôle |
|---|---|---|
| `D130000101` | `salma2026` | Étudiant (GI) |
| `D130000102` | `ahmed2026` | Étudiant (GM) |
| `D130000103` | `youssef2026` | Étudiant (GI) |
| `D130000104` | `hajar2026` | Étudiant (GI) |
| `admin` | `admin2026` | Administrateur |

## Ce qui fonctionne

- **API REST (Jakarta REST / JAX-RS) :** exposition des ressources métier au format JSON (consultation du catalogue, détail d'un module, gestion des inscriptions/modules avec codes de statut HTTP appropriés).
- **Interface Jakarta Faces (JSF) :** vues `.xhtml` reliées à des beans CDI (`@Named`) pour interagir avec la couche métier EJB.
- **Sécurité Jakarta (Jakarta Security) :** authentification et gestion des rôles au niveau du conteneur, contrôle d'accès déclaratif sur les méthodes métier (`@RolesAllowed`) et protection des ressources réservées aux étudiants et à l'administrateur.
- **Persistance JPA, CDI/EJB et transactions :** entités `@Entity` sur MySQL, services `@Stateless` injectés via `@Inject`, transactions ACID et verrouillage optimiste (`@Version`) sur la dernière place.
- **Fonctionnalités conservées :** architecture MVC (JSP/JSTL, `<c:out>`), panier, dossier étudiant, gestion administrateur et export CSV.

## Ce qui manque / Pistes d'amélioration

- Toutes les fonctionnalités attendues pour la v4 sont implémentées.
- Améliorations possibles hors périmètre TP : tests d'intégration automatisés (Arquillian), documentation OpenAPI/Swagger de l'API REST et authentification par jeton JWT pour les clients externes.