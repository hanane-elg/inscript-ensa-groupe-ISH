# Inscript'ENSA — Groupe ISH

- **Membres :** EL GAFIF Hanane, EL KHARFI Imane, EL HADDADI Sabrine
- **Dépôt Git :** https://github.com/hanane-elg/inscript-ensa-groupe-ISH
- **Version rendue :** v3 (étiquette `tp3`)

## Lancer la version

1. **Base de données :** démarrer MySQL (XAMPP), ouvrir phpMyAdmin > onglet *SQL* et exécuter le script SQL de la v3 (`sql/inscript_ensa.sql`) pour créer la base `inscript_ensa` (tables `module`, `etudiant`, `inscription`) et l'utilisateur `inscript` / `inscript2026`.
2. **Source de données (DataSource) :** configurer le pool de connexions MySQL et la ressource JDBC (ex. `jdbc/inscript`) dans **GlassFish** (et placer `mysql-connector-j` dans le dossier `lib` du domaine GlassFish).
3. **Serveur :** arrêter Tomcat 11 si celui-ci utilise le port `8080`, puis déployer le projet sur **GlassFish** (JDK 21) via Eclipse (*Run As > Run on Server*) ou via `mvn package` puis déploiement du `.war`.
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

- Persistance complète dans MySQL avec **JPA (Jakarta Persistence)** : les modules, les étudiants et les inscriptions sont stockés en base via des entités `@Entity` et survivent au redémarrage du serveur.
- Couche métier structurée avec **CDI** et **Enterprise Beans (EJB)** (`@Stateless`, `@PersistenceContext`, `@Inject`) : séparation stricte entre les servlets contrôleurs, les services métier et les vues JSP.
- **Transactions atomiques (ACID)** : la décrémentation des places et l'enregistrement de l'inscription s'exécutent dans une même transaction (en cas d'erreur, le *rollback* annule l'ensemble et évite toute place perdue).
- Protection de la dernière place en concurrence par **verrouillage optimiste JPA (`@Version`)** sur l'entité `Module` (`OptimisticLockException` en cas d'accès concurrent).
- Architecture MVC (vues JSP dans `WEB-INF/vues/`, JSTL, `<c:out>`), filtres, panier, session et export CSV conservés des versions précédentes.

## Ce qui manque (prévu pour le TP 4)

- API REST (Jakarta REST / JAX-RS) pour exposer les ressources en JSON.
- Interface Jakarta Faces (JSF).
- Sécurité déclarative gérée par le conteneur (Jakarta Security) et contrôle des rôles au niveau métier (`@RolesAllowed` sur les EJB) en complément des filtres d'URL.