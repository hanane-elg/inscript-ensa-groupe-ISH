# TP 3 — JPA, CDI et Transactions (Inscript'ENSA v3)
**Groupe :** ISH
**Membres :** EL GAFIF Hanane, EL HADDADI Sabrine, EL KHARFI Imane
## 1. Environnement de test

* **Serveur d'applications :** Eclipse GlassFish 8.0.5
* **JDK :** Java 21
* **Base de données :** MySQL (`inscript_ensa`) via le pool JDBC `InscriptPool` et la ressource JNDI `jdbc/inscript`
* **Fournisseur JPA :** EclipseLink (fourni par GlassFish 8)
* **Comptes de test :**
  * Étudiant (Salma, filière GI) : `D130000101` / `salma2026`
  * Administrateur : `admin` / `admin2026`

---

## 2. Réponses aux questions du TP 3

### Q1. Portée `provided` dans `pom.xml`

* **Rôle de la portée `provided` :**
  Elle indique à Maven que la dépendance (ici l'API `jakarta.jakartaee-api`) est nécessaire pour **compiler** le projet, mais qu'elle sera **fournie par le serveur d'applications** à l'exécution. Maven ne l'inclut donc pas dans le dossier `WEB-INF/lib/` de l'archive finale.
* **Ce que contiendrait `inscript.war` sans elle :**
  Avec la portée par défaut (`compile`), `inscript.war` embarquerait le JAR de l'API Jakarta EE (et ses éventuelles dépendances transitives) dans `WEB-INF/lib/`.
* **Pourquoi ce serait un problème sur GlassFish :**
  GlassFish fournit déjà ses propres implémentations et classes Jakarta EE. Embarquer les mêmes classes dans le `.war` provoquerait des **conflits de *ClassLoader*** (`ClassCastException`, `LinkageError` ou comportements imprévisibles lors du chargement des annotations/proxies CDI et JPA), en plus d'alourdir inutilement l'archive.

---

### Q2. Création et cycle de vie de `ModuleDaoJpa` vs `DemarrageListener` (TP 2)

* **Qui crée `ModuleDaoJpa`, combien d'instances existent et à quel moment :**
  C'est le **conteneur CDI** (Weld dans GlassFish) qui crée et gère `ModuleDaoJpa`, annoté `@ApplicationScoped`. Il n'existe **qu'une seule instance** partagée pour toute l'application, créée **paresseusement** (*lazy*) lors du premier appel à une méthode via le proxy CDI injecté.
* **Comparaison avec `DemarrageListener` (TP 2) :**
  Au TP 2, c'est le développeur qui instancie manuellement `new ModuleDaoJdbc(...)` dans `contextInitialized()` dès le démarrage du serveur, puis le stocke dans le `ServletContext` ; chaque servlet devait ensuite le récupérer manuellement via `getServletContext().getAttribute(...)` avec un transtypage (*cast*). Avec CDI, il suffit d'annoter le champ avec `@Inject` : le typage est vérifié au déploiement, le couplage disparaît et le conteneur injecte automatiquement l'`EntityManager` (`@PersistenceContext`).

---

### Q3. Journal SQL de l'inscription de Salma au semestre 3 et invisibilité dans phpMyAdmin

* **Extrait typique du journal SQL (EclipseLink) :**
  ```sql
  SELECT ID, CNE, FILIERE, MOTDEPASSE, NOM, PRENOM FROM etudiant WHERE (CNE = ?)
  SELECT CODE, FILIERE, INTITULE, PLACES, SEMESTRE, VERSION FROM module WHERE ((FILIERE = ?) AND (SEMESTRE = ?)) ORDER BY CODE ASC
  -- Pour M231 (places disponibles) :
  INSERT INTO inscription (DATEINSCRIPTION, ETUDIANT_ID, MODULE_CODE) VALUES (?, ?, ?)
  UPDATE module SET PLACES = ?, VERSION = ? WHERE ((CODE = ?) AND (VERSION = ?))
  -- Pour M232 (places disponibles) :
  INSERT INTO inscription (DATEINSCRIPTION, ETUDIANT_ID, MODULE_CODE) VALUES (?, ?, ?)
  UPDATE module SET PLACES = ?, VERSION = ? WHERE ((CODE = ?) AND (VERSION = ?))
  -- Pour M233 (places = 0) : levée de InscriptionException -> ROLLBACK de la transaction JTA
  ```
* **Ce qui se passe :**
  Dans `inscrireAuSemestre`, les inscriptions à `M231` et `M232` génèrent des `INSERT` dans `inscription` et des `UPDATE` sur `module` au sein de la transaction en cours. Lorsque la boucle arrive sur `M233` (complet), `InscriptionService` lève `InscriptionException` (`@ApplicationException(rollback = true)`). Le conteneur EJB marque la transaction JTA pour annulation et envoie un **`ROLLBACK`** à MySQL.
* **Pourquoi phpMyAdmin ne montre rien :**
  Les requêtes `INSERT` et `UPDATE` ont bien été transmises à MySQL dans le cadre de la transaction, mais elles n'ont jamais été validées (`COMMIT`). Grâce à l'isolation des transactions InnoDB, une autre connexion (phpMyAdmin) ne voit pas les écritures non validées, et le **`ROLLBACK`** final les annule complètement. La règle R4 (« tout ou rien ») est respectée.

---

### Q4. Effet de `rollback = false` et de la suppression de `@ApplicationException`

* **Avec `rollback = false` :**
  L'exception `InscriptionException` est toujours levée quand `M233` est complet, mais le conteneur EJB **valide (`COMMIT`)** la transaction au lieu de l'annuler. Dans phpMyAdmin, on constate une **inscription partielle** : Salma apparaît inscrite à `M231` et `M232` (avec leurs places décrémentées), mais pas à `M233`. La règle métier R4 est donc violée.
* **Si l'on retire complètement `@ApplicationException` :**
  Comme `InscriptionException` hérite de `RuntimeException` (exception non contrôlée), le conteneur EJB la traite comme une **erreur système** : il effectue bien le rollback de la transaction, mais il **enveloppe l'exception dans une `EJBException`** (et détruit l'instance du bean). La servlet qui fait `catch (InscriptionException e)` ne l'intercepte plus et reçoit une `EJBException` (ce qui provoque une erreur `500 Internal Server Error` au lieu d'afficher le message métier).
* **Retour à `rollback = true` :**
  Remettre `@ApplicationException(rollback = true)` garantit à la fois l'annulation atomique de la transaction et la propagation directe de `InscriptionException` vers la servlet.

---

### Q5. Résultat de la rafale avec et sans `@Version` et explication du verrouillage optimiste

* **Résultat de la rafale (`Rafale.java` sur `M299` avec `places = 1`) :**
  * **Sans `@Version` :** plusieurs transactions concurrentes lisent simultanément `places = 1`, décrémentent toutes le compteur à `0` et insèrent chacune leur inscription. On obtient une **surréservation** (plusieurs inscrits pour une seule place).
  * **Avec `@Version` :** une seule transaction aboutit. `/modules/M299` affiche exactement **`0` place restante** et `/admin/inscrits?code=M299` affiche **exactement `1` seul étudiant inscrit**.
* **Fonctionnement du verrouillage optimiste :**
  JPA exécute la requête suivante lors de la mise à jour du module :
  ```sql
  UPDATE module SET PLACES = ?, VERSION = ? WHERE ((CODE = ?) AND (VERSION = ?))
  ```
  Chaque transaction lit `M299` avec sa version courante (par exemple `VERSION = 0`). Au moment du `UPDATE`, elle tente de passer `VERSION` à `1` **uniquement si** `VERSION` vaut toujours `0` en base. La première transaction modifie 1 ligne et passe `VERSION` à `1`. Les transactions concurrentes exécutent le même `UPDATE` avec `VERSION = 0`, ce qui affecte **0 ligne** : EclipseLink détecte le conflit, lève `OptimisticLockException` et le conteneur annule toute la transaction perdante (y compris l'`INSERT` dans `inscription`).

---

### Q6. Résistance à deux serveurs devant la même base (`synchronized`, `UPDATE` conditionnel, `@Version`)

| Mécanisme | Protège encore avec 2 serveurs ? | Pourquoi ? |
| :--- | :--- | :--- |
| **`synchronized` (TP 1)** | **Non** | Le verrou `synchronized` est limité à une seule JVM. Deux serveurs applicatifs ont chacun leur propre verrou en mémoire : deux requêtes arrivant sur deux serveurs différents peuvent lire `places = 1` en même temps et provoquer une surréservation. |
| **`UPDATE` conditionnel (`WHERE places > 0`, TP 2)** | **Oui** | La vérification et la décrémentation sont effectuées de façon atomique par le SGBD (MySQL), qui verrouille la ligne pendant l'écriture quel que soit le serveur applicatif à l'origine de la requête. |
| **`@Version` (TP 3)** | **Oui** | Le contrôle de version (`WHERE code = ? AND version = ?`) est lui aussi évalué directement par MySQL. Si le serveur A a déjà incrémenté `version`, le serveur B mettra à jour 0 ligne et sa transaction sera annulée. |

---

### Q7. Réponse à la question du TP 2 : échec de l'inscription après le retrait d'une place

Au TP 2, le retrait de la place (`UPDATE` en base MySQL) et l'enregistrement de l'inscription étaient deux opérations séparées (et même stockées dans deux supports différents). Si l'enregistrement de l'inscription échouait après l'`UPDATE`, la place restait définitivement retirée en base, créant une incohérence.

Au TP 3, le retrait de la place (`UPDATE module`) et la création de l'inscription (`INSERT INTO inscription`) s'exécutent dans **une seule et même transaction JTA** (propriété d'**atomicité** ACID). Si l'une des deux opérations échoue (erreur métier, contrainte SQL, conflit `@Version` ou panne), le conteneur déclenche un **`ROLLBACK`** global : MySQL annule automatiquement le retrait de la place, garantissant qu'aucune place n'est jamais perdue.

---

## 3. Journal des vérifications (Figures 17 à 21)

* **Déploiement GlassFish (Fig. 17) :** `inscript <ejb, web>` déployé proprement via `autodeploy` sans erreur.
* **Base MySQL (Fig. 18) :** tables `module`, `etudiant` et `inscription` présentes et peuplées dans `inscript_ensa`.
* **Journal SQL EclipseLink (Fig. 19) :** requêtes `SELECT`, `INSERT` et `UPDATE ... WHERE ((CODE = ?) AND (VERSION = ?))` visibles dans les logs GlassFish.
* **Transaction et rollback R4 (Fig. 20) :** refus de l'inscription de Salma au semestre 3 (`M233` complet) sans aucune inscription partielle dans `/dossier` ni dans phpMyAdmin.
* **Concurrence avec `@Version` (Fig. 21) :** exécution de `Rafale.java` sur `M299` (`1` place libre) → `0` place restante sur `/modules/M299` et `1` seul inscrit sur `/admin/inscrits?code=M299`.