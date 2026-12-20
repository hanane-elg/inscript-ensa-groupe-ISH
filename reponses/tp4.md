# TP 4 — API REST, Jakarta Faces et Sécurité (Inscript'ENSA)
**GROUPE :** ISH
**Membres :** EL GAFIF Hanane, EL HADDADI Sabrine, EL KHARFI Imane
## 1. Environnement de test

* **Serveur d'applications :** Eclipse GlassFish 8.0.5
* **JDK :** Java 21
* **Base de données :** MySQL (`inscript_ensa`) via le pool JDBC `InscriptPool` et la ressource JNDI `jdbc/inscript`
* **Comptes de test :**
  * Étudiant (Salma, filière GI) : `D130000101` / `salma2026` (rôle `ETUDIANT`)
  * Administrateur : `admin` / `admin2026` (rôle `ADMIN`)

---

## 2. Réponses aux questions du TP 4

### Q1. Renvoyer l'entité `Module` au lieu de `ModuleDto` dans `GET /api/modules/M231`

* **Ce qui se passe et pourquoi :**
  En remplaçant `ModuleDto.de(module)` par `module` dans `ModuleResource.lire(...)`, la requête échoue en **`500 Internal Server Error`** lors de la sérialisation JSON par JSON-B (Yasson). L'entité JPA `Module` est reliée à ses `Inscription` (ou à des associations gérées par JPA) : soit JSON-B tente de parcourir une collection **`LAZY`** en dehors de la transaction JPA (exception d'initialisation/EclipseLink), soit il tombe dans une **récursion infinie (`StackOverflowError` / `JsonbException`)** entre `Module` → `Inscription` → `Module`.
* **Autre raison de ne jamais exposer une entité JPA :**
  1. **Sécurité / fuite de données :** une entité contient souvent des champs internes ou sensibles qu'il ne faut jamais exposer sur le réseau (par exemple un champ technique `@Version` pour le verrouillage optimiste, ou un mot de passe haché sur `Etudiant`).
  2. **Découplage du contrat d'API :** exposer directement l'entité lie le format JSON à la structure de la base de données ; la moindre modification d'un attribut JPA casserait tous les clients de l'API. Le DTO (`ModuleDto`) stabilise le contrat JSON.

---

### Q2. `401 Unauthorized` ou `403 Forbidden` sur le tableau de vérification

* **`401 Unauthorized` (client non authentifié) :**
  Renvoyé lorsqu'une requête arrive **sans identifiants** (`curl` sans `-u`, ou clic sur *Annuler* dans la boîte de dialogue du navigateur) sur une ressource protégée par `<security-constraint>` dans `web.xml` — par exemple `POST /api/modules`, `DELETE /api/modules/M299`, `GET /admin/inscrits` ou `GET /rapport`. Le serveur indique qu'il ne connaît pas l'identité de l'appelant et joint l'en-tête `WWW-Authenticate: Basic`.
* **`403 Forbidden` (client authentifié mais non autorisé) :**
  Renvoyé lorsque l'utilisateur **s'est bien authentifié**, mais ne possède pas le rôle ou le droit requis :
  * Salma (`D130000101`, rôle `ETUDIANT`) qui appelle `POST /api/modules`, `DELETE /api/modules/...` ou `GET /admin/inscrits` (réservés au rôle `ADMIN`).
  * `admin` (rôle `ADMIN`) qui accède à `/etudiant/catalogue.xhtml` (réservé au rôle `ETUDIANT`).
  * Salma qui tente d'accéder aux inscriptions d'un autre étudiant (`GET /api/etudiants/{autreCne}/inscriptions`) ou d'inscrire un autre CNE.
  * Un appel anonyme sur `DELETE /api/inscriptions/...` (refusé directement par le conteneur EJB, voir Q3).

---

### Q3. `DELETE /api/inscriptions/...` sans contrainte dans `web.xml` et double vérification de R5

* **Qui refuse l'appel à un anonyme :**
  Même sans `<security-constraint>` sur cette URL dans `web.xml`, la requête est interceptée et refusée par le **conteneur EJB** grâce à l'annotation **`@RolesAllowed("ADMIN")`** (ou équivalent) posée sur la méthode métier de `InscriptionService`. Le conteneur lève une `EJBAccessException`, traduite en **`403 Forbidden`** par le `ExceptionMapper`.
* **Pourquoi vérifier R5 à deux endroits (couche Web et couche EJB) :**
  Par principe de **défense en profondeur**. La contrainte dans `web.xml` rejette les requêtes non autorisées le plus tôt possible au niveau HTTP (avant même d'instancier les ressources REST ou les beans). La vérification dans l'EJB protège la logique métier quel que soit le point d'entrée utilisé (API REST, Servlet/JSP, Jakarta Faces ou un autre EJB) : même si une URL est oubliée ou mal configurée dans `web.xml`, la règle métier R5 reste impossible à contourner.

---

### Q4. Déconnexion avec `Basic` vs mécanisme `Form`

* **Comment se déconnecter avec `Basic` :**
  L'authentification HTTP `Basic` est **sans état (stateless)** : il n'existe pas de session d'authentification à invalider côté serveur. Le navigateur mémorise les identifiants en cache et renvoie automatiquement l'en-tête `Authorization: Basic ...` à chaque requête. Pour se déconnecter, il faut **fermer toutes les fenêtres du navigateur** (ou toutes les fenêtres de navigation privée) afin de vider ce cache.
* **Ce qu'un mécanisme `Form` changerait pour les pages Web :**
  * Affichage d'une vraie page HTML de connexion personnalisable au lieu de la boîte de dialogue native du navigateur.
  * L'identité est stockée dans la **session HTTP (`JSESSIONID`)** côté serveur, ce qui permet d'implémenter un vrai bouton **« Déconnexion »** (`request.logout()` + `session.invalidate()`).
* **Ce qu'un mécanisme `Form` changerait pour `curl` :**
  L'option simple `-u user:pass` ne fonctionnerait plus. Il faudrait simuler un navigateur : conserver le cookie de session (`-c cookies.txt` / `-b cookies.txt`), envoyer un `POST` sur `j_security_check` avec `j_username` et `j_password`, et gérer les redirections HTTP **`302 Found`** vers la page de login au lieu d'une réponse directe `401`.

---

### Q5. Passer `Catalogue` en `@RequestScoped`

* **Ce qui se passe :**
  Lorsqu'on sélectionne un autre semestre dans la liste déroulante (par exemple le semestre `4` au lieu du semestre `3`) puis qu'on clique sur **« S'inscrire »** sur un module de ce semestre, le tableau **repasse immédiatement au semestre `3`** et l'inscription ne se déclenche pas (ou échoue).
* **Explication par la durée de vie des deux portées :**
  * Avec **`@RequestScoped`**, une **nouvelle instance** du bean `Catalogue` est créée à chaque requête HTTP/AJAX et détruite dès la réponse envoyée. Au clic sur *S'inscrire*, CDI recrée le bean et exécute `@PostConstruct init()`, qui réinitialise `semestre` à `semestres.get(0)` (le semestre `3`). Quand Jakarta Faces cherche le bouton cliqué dans le `<h:dataTable>`, la liste `getModules()` ne contient plus les modules du semestre `4` : l'action n'est pas retrouvée.
  * Avec **`@ViewScoped`**, le bean vit **tant que l'utilisateur reste sur la même vue** (`catalogue.xhtml`). Les requêtes AJAX successives réutilisent la même instance : le semestre choisi est conservé en mémoire entre le changement de filtre et le clic sur *S'inscrire*.

---

### Q6. Rôles dans Jakarta Faces vs Servlet + JSP

| Rôle | Jakarta Faces (`catalogue.xhtml` + `Catalogue.java`) | Servlet + JSP (TP précédents) |
| :--- | :--- | :--- |
| **Qui écrit le HTML ?** | Les **Renderers** de Jakarta Faces (Mojarra) traduisent les composants `<h:form>`, `<h:selectOneMenu>`, `<h:dataTable>`, `<h:commandButton>` en balises HTML et génèrent le JavaScript AJAX (`<f:ajax>`). | Le développeur écrit directement le HTML et les balises JSTL (`<c:forEach>`, `<c:if>`) dans le fichier `.jsp`. |
| **Qui lit le formulaire ?** | Le cycle de vie de `FacesServlet` lit automatiquement les paramètres POST, convertit les types (ex. `String` → `Integer`) et injecte la valeur dans le bean via `setSemestre(...)`. | La Servlet lit manuellement chaque champ avec `request.getParameter(...)`, vérifie les valeurs nulles et fait les conversions (`Integer.parseInt(...)`). |
| **Qui appelle le service ?** | Le backing bean CDI `Catalogue` (invoqué par `action="#{catalogue.inscrire(m.code)}"`) appelle directement `InscriptionService` et ajoute un `FacesMessage`. | La Servlet (`doGet` / `doPost`) appelle `InscriptionService`, place les résultats en attributs de requête (`request.setAttribute(...)`), puis fait un `forward` vers la JSP ou un `sendRedirect`. |

---

## 3. Journal des vérifications API REST, Faces et Sécurité

* `GET /api/modules?filiere=GI` → `200 OK`, `Content-Type: application/json`, tableau JSON trié (UTF-8 correct).
* `GET /api/modules/Z999` → `404 Not Found`.
* `POST /api/modules` (sans `-u`) → `401 Unauthorized`.
* `POST /api/modules` (`D130000101:salma2026`) → `403 Forbidden`.
* `POST /api/modules` (`admin:admin2026`, `M299` valide) → `201 Created` + en-tête `Location`.
* `POST /api/modules` (`admin:admin2026`, doublon `M299`) → `409 Conflict`.
* `POST /api/modules` (`admin:admin2026`, code invalide `m9`) → `400 Bad Request`.
* `DELETE /api/modules/M299` (`admin:admin2026`) → `204 No Content` (puis `404 Not Found` si relancé).
* `DELETE /api/inscriptions/D130000101/M231` (anonyme) → `403 Forbidden`.
* `GET /etudiant/catalogue.xhtml` (`D130000101:salma2026`) → `200 OK`, filtrage AJAX par semestre et affichage de `Inscription refusée : M233 est complet` après correction de `<f:ajax render="@form"/>` et déplacement de `<h:messages id="messages"/>` dans `<h:form>`.
* `GET /admin/inscrits` → boîte `Basic`, `401` sur Annuler, `403` avec Salma, `200` avec `admin`.
* `GET /rapport` (sans authentification) → `401 Unauthorized`.