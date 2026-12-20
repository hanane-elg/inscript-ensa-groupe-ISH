# TP 2 — JSP, MVC et JDBC (Inscript'ENSA v2)

## 1. Environnement de test

* **Serveur d'applications :** Apache Tomcat 11.0
* **JDK :** Java 21+
* **Base de données :** MySQL (`inscript_ensa`), utilisateur `inscript` / `inscript2026`
* **Bibliothèques (`WEB-INF/lib`) :**
  * `jakarta.servlet.jsp.jstl-api-3.0.2.jar`
  * `jakarta.servlet.jsp.jstl-3.0.1.jar`
  * `mysql-connector-j`
* **Comptes de test :**
  * Étudiant (Salma, filière GI) : `D130000101` / `salma2026`
  * Administrateur : `admin` / `admin2026`

---

## 2. Résultats des vérifications pratiques

### Test du DAO et injection SQL (`EssaiDao.java`)

```text
Modules GI (4) : M231, M232, M233, M241
Module M233 : 0 place(s)
Module Z999 : null
Injection "GI' OR '1'='1" avec PreparedStatement : 0 module(s)
Injection "GI' OR '1'='1" avec Statement concaténé : 6 module(s)
```

### Test de concurrence (`Rafale.java` sur `M299` avec `delaiVerificationMs = 200`)

* **État initial de `M299` :** `places = 1`, `0` inscrit.
* **Résultat après exécution de `Rafale` :**
  * `/modules/M299` : **`0` place restante** (jamais négatif).
  * `/admin/inscrits?code=M299` : **exactement `1` seul étudiant inscrit**, les deux autres requêtes concurrentes ont été refusées proprement.
* **Paramètre `delaiVerificationMs` dans `web.xml` :** remis à `0` après le test.

---

## 3. Réponses aux questions du TP 2

### Q1. Pourquoi placer les vues JSP dans `WEB-INF/vues/` ?

* **Observation :** un accès direct à `http://localhost:8080/inscript/WEB-INF/vues/modules.jsp` renvoie une erreur **`404 Not Found`**.
* **Explication :** le conteneur de servlets (Tomcat) interdit par spécification tout accès HTTP direct au contenu du dossier `WEB-INF/`. Seul un `RequestDispatcher.forward(...)` ou `include(...)` effectué côté serveur par une servlet peut y accéder. Cela force le passage par le contrôleur (architecture MVC), garantissant que les filtres, les contrôles d'accès et la préparation des attributs de requête (`request.setAttribute(...)`) sont toujours exécutés avant l'affichage de la vue.

### Q2. Séparation MVC : rôle de la servlet vs rôle de la JSP

* **Servlet (Contrôleur) :** reçoit la requête HTTP, lit et valide les paramètres, appelle la couche métier / DAO (`ModuleDaoJdbc`), dépose les données prêtes à afficher dans les attributs de requête (`request.setAttribute`), puis délègue le rendu par `forward` vers la JSP (ou redirige par `sendRedirect` en PRG).
* **JSP (Vue) :** se limite à la présentation HTML à l'aide de l'EL (`${...}`) et de la JSTL (`<c:forEach>`, `<c:if>`, `<c:out>`), sans code Java (`<% ... %>`) ni accès direct à la base de données.

### Q3. Prévention XSS avec `<c:out>` vs `${...}` brut

* **Risque :** si un intitulé de module ou une saisie utilisateur contient du HTML ou du JavaScript (ex. `<script>alert('XSS')</script>`), l'afficher directement avec `${module.intitule}` l'injecte tel quel dans la page et le navigateur l'exécute.
* **Protection :** la balise `<c:out value="${module.intitule}"/>` échappe automatiquement les caractères spéciaux HTML (`<`, `>`, `&`, `"`, `'`) en entités (`&lt;`, `&gt;`, etc.), affichant le texte sans jamais l'interpréter comme du code.

### Q4. Création implicite d'une session HTTP par une JSP

* **Observation :** en navigation privée sur `/modules`, l'onglet **Network / Application → Cookies** montre qu'un cookie **`JSESSIONID`** est créé dès l'affichage de la page, même pour un visiteur anonyme.
* **Explication :** par défaut, une page JSP a la directive `<%@ page session="true" %>`, ce qui demande à Tomcat de créer une `HttpSession` si elle n'existe pas encore. Pour éviter de consommer de la mémoire inutilement sur les pages publiques, on peut ajouter `<%@ page session="false" %>` en haut de la JSP.

### Q5. `PreparedStatement` contre l'injection SQL (`EssaiDao`)

* **Avec concaténation (`Statement`) :** la chaîne `"SELECT ... WHERE filiere = '" + filiere + "'"` devient avec `GI' OR '1'='1` :
  ```sql
  SELECT ... WHERE filiere = 'GI' OR '1'='1'
  ```
  La condition `'1'='1'` étant toujours vraie, MySQL renvoie **tous les modules (6)** au lieu de filtrer.
* **Avec `PreparedStatement` :** la structure SQL (`WHERE filiere = ?`) est précompilée séparément des données. La valeur `GI' OR '1'='1` est transmise comme un simple paramètre de type chaîne de caractères ; aucune filière ne porte ce nom, donc la requête renvoie **`0` module**.

### Q6. Protection de la dernière place sans `synchronized` (`UPDATE` conditionnel)

* **Mécanisme :** dans `ModuleDaoJdbc`, le retrait d'une place s'effectue par une seule instruction SQL atomique :
  ```sql
  UPDATE module SET places = places - 1 WHERE code = ? AND places > 0
  ```
* **Pourquoi `Rafale` réussit sans `synchronized` :** MySQL verrouille la ligne concernée pendant l'exécution de l'`UPDATE`. Même si plusieurs threads arrivent simultanément après le délai de 200 ms, un seul trouve `places > 0`, décrémente le compteur à `0` et reçoit `executeUpdate() == 1`. Les autres threads trouvent `places = 0`, reçoivent `0` ligne modifiée et l'inscription est refusée.

### Q7. Limite du TP 2 : incohérence entre MySQL et la mémoire après redémarrage

* **Observation :** si Salma s'inscrit à `M231` puis qu'on redémarre Tomcat, le nombre de places de `M231` reste diminué dans MySQL, mais l'inscription de Salma a disparu de son dossier.
* **Explication :** dans la version v2, seule la table `module` est stockée dans MySQL ; les étudiants et les inscriptions vivent encore en mémoire dans `Donnees`. De plus, si l'enregistrement d'une inscription échoue après le retrait de la place en base, la place est définitivement perdue. Pour résoudre cette incohérence, il faut stocker toutes les entités en base et regrouper le retrait de place et la création de l'inscription dans une **transaction** (objet du TP 3).

---

## 4. Journal des vérifications (Figures 11 à 15)

* **Base MySQL (Fig. 11) :** table `module` dans `inscript_ensa` avec les 6 modules initiaux visibles dans phpMyAdmin.
* **Catalogue JSP (Fig. 12) :** affichage de `/modules` via `modules.jsp`, et erreur `404` sur `/WEB-INF/vues/modules.jsp`.
* **Persistance après redémarrage (Fig. 13) :** création de `M299` par `admin`, redémarrage de Tomcat 11, puis confirmation de sa présence dans `/modules`.
* **Concurrence `Rafale` (Fig. 14) :** `delaiVerificationMs = 200`, exécution de `Rafale.java` sur `M299` (`1` place) → `0` place restante et `1` seul inscrit sur `/admin/inscrits?code=M299`.
* **Injection SQL (Fig. 15) :** exécution de `EssaiDao.java` → `0 module(s)` avec `PreparedStatement` contre `6 module(s)` avec `Statement`.
* **Export CSV :** téléchargement fonctionnel sur `/catalogue.csv`.