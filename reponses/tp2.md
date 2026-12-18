# TP 2 — Réponses du groupe ISH

**Membres :** EL GAFIF Hanane, EL KHARFI Imane, EL HADDADI Sabrine  
**Version :** v2 (JSP, MVC et JDBC sur Tomcat 11 + MySQL)

---

## Étape 1 — La base et les bibliothèques

- phpMyAdmin montre **6 lignes** dans la table `module` : `M231`, `M232`, `M233`, `M241` (GI) et `M311`, `M312` (GM).
- Les trois `.jar` (`jakarta.servlet.jsp.jstl-api`, `jakarta.servlet.jsp.jstl`, `mysql-connector-j`) apparaissent sous *Java Resources > Libraries > Web App Libraries* .

---

## Étape 2 — Le DAO

Sortie observée de `EssaiDao` :

```text
--- findByFiliere("GI")
M231 Technologie Jakarta EE et frameworks avancés (40 places)
M232 Bases de données avancées et NoSQL (35 places)
M233 Réseaux et sécurité (0 places)
M241 Intelligence artificielle (30 places)
--- findByCode("M233") : M233, 0 place
--- findByCode("Z999") : null
--- PreparedStatement avec GI' OR '1'='1
0 module(s)
--- Statement concaténé avec GI' OR '1'='1
SQL envoyé : SELECT code FROM module WHERE filiere = 'GI' OR '1'='1'
6 module(s)
```

Avec un mauvais mot de passe : exception **`DaoException`** levée, avec pour cause `SQLException: Access denied for user 'inscript'@'localhost'`.

---

## Étape 6 — Rafale et injection SQL

### Rafale sur `M299` (1 place, 3 validations simultanées)

| Délai | Essai | Places restantes de M299 | Inscrits à M299 |
|---|---|---|---|
| 200 ms, sans `synchronized` | 1 | 0 | 1 |
| 200 ms, sans `synchronized` | 2 | 0 | 1 |
| 200 ms, sans `synchronized` | 3 | 0 | 1 |

À chaque essai, un seul étudiant est inscrit et les deux autres validations reçoivent le refus « M299 est complet ».

### Injection SQL avec la valeur `GI' OR '1'='1`

| Méthode | Nombre de modules renvoyés |
|---|---|
| `PreparedStatement` (`findByFiliere`) | **0** |
| `Statement` concaténé | **6** (tous les modules présents dans la table `module`) |

---

## Questions

### Q1 — Qu'est-ce qui reste dans une servlet, qu'est-ce qui part dans la vue ? Pourquoi ranger les vues dans `WEB-INF` ?

La servlet (contrôleur) garde tout ce qui relève du traitement : lire les paramètres et la session, appeler le DAO ou `Donnees`, prendre les décisions (404, redirection, refus), déposer les résultats en attributs de requête, puis choisir la vue et effectuer le `forward`.  
La vue (JSP) ne contient que la structure HTML et l'affichage des attributs via l'EL et la JSTL, sans scriptlets Java.  
Le dossier `WEB-INF` n'est jamais servi directement par Tomcat : une vue ne peut donc être atteinte qu'à travers sa servlet contrôleur, ce qui empêche d'afficher une page sans attributs ou de contourner les filtres et contrôles d'accès.  
**Observation confirmée :** l'accès direct à `/inscript/WEB-INF/vues/modules.jsp` renvoie bien une erreur **404**.

### Q2 — Pourquoi le pied affiche-t-il `/inscript/WEB-INF/vues/modules.jsp` comme URI de la requête ? Comment afficher l'URL demandée ?

Après un `forward`, la cible de la requête devient la JSP : `getRequestURI()` et `getServletPath()` retournent donc le chemin de la vue (comme à la situation 2 du TP 1). Le conteneur conserve l'URL initiale dans les attributs `jakarta.servlet.forward.request_uri`, `jakarta.servlet.forward.servlet_path`, `jakarta.servlet.forward.path_info` et `jakarta.servlet.forward.query_string`. Le pied (`pied.jspf`) affiche l'URL réellement demandée via `${requestScope['jakarta.servlet.forward.request_uri']}`.

### Q3 — Un module d'intitulé `<i>Test</i>`, avec `${m.intitule}` puis `<c:out>`

- Avec `${m.intitule}` seul, le navigateur interprète la balise HTML : « Test » s'affiche en *italique*. L'EL n'échappe aucun caractère spécial, ce qui ouvre une faille **XSS** si un utilisateur saisit une balise `<script>...</script>`.
- Avec `<c:out value="${m.intitule}"/>`, le navigateur affiche littéralement `<i>Test</i>`, car `<c:out>` échappe `<`, `>`, `&` et les guillemets.

**Observation confirmée :** lors du test avec un module nommé `<i>Test</i>`, le texte s'est affiché en italique avec `${m.intitule}` puis sous forme littérale `<i>Test</i>` avec `<c:out>`.

### Q4 — `/modules` dans une fenêtre privée : un cookie `JSESSIONID` apparaît-il ? Pourquoi ?

**Observation confirmée : oui**, un cookie `JSESSIONID` est créé dès le premier accès à `/modules` en navigation privée.  
Par défaut, une page JSP a la directive implicite `<%@ page session="true" %>` et l'en-tête (`entete.jspf`) accède à `sessionScope`. Tomcat crée donc automatiquement une session et renvoie `Set-Cookie: JSESSIONID`, même pour un visiteur anonyme. En v1, `EnteteServlet` appelait `getSession(false)`, ce qui évitait cette création. (Passer `session="false"` dans les JSP supprimerait le cookie, mais empêcherait d'accéder à `sessionScope` dans l'en-tête.)

### Q5 — Résultats de l'injection, et pourquoi `PreparedStatement` protège

Avec `PreparedStatement`, la chaîne `GI' OR '1'='1` est transmise comme **paramètre de donnée** : MySQL cherche une filière portant littéralement ce nom, ce qui renvoie **0 module**.  
Avec un `Statement` concaténé, la saisie modifie la structure de la requête en `WHERE filiere = 'GI' OR '1'='1'`, condition toujours vraie qui renvoie **tous les modules** (6).  
`PreparedStatement` sépare strictement la structure SQL (précompilée avec des emplacements `?`) des valeurs fournies par l'utilisateur, qui ne sont jamais interprétées comme du code SQL.

### Q6 — Pourquoi `prendrePlace` protège-t-il la dernière place sans `synchronized` ? Et avec deux Tomcat ?

La requête `UPDATE module SET places = places - 1 WHERE code = ? AND places > 0` vérifie la disponibilité et décrémente le compteur en **une seule instruction atomique**. InnoDB verrouille la ligne le temps de l'`UPDATE` : entre deux requêtes simultanées sur la dernière place, la première fait passer `places` de 1 à 0 (`executeUpdate() == 1`) et la seconde trouve `places > 0` faux (`executeUpdate() == 0` → refus). Il n'existe plus de fenêtre critique entre lecture et écriture.  
Avec **deux serveurs Tomcat** connectés à la même base MySQL, la protection **reste totalement efficace** car l'arbitrage est assuré par le SGBD commun, contrairement à `synchronized` qui ne protège qu'une seule JVM.

### Q7 — Une inscription, puis redémarrage de Tomcat : que deviennent les places et l'inscription ? Quelle incohérence ?

**Observation confirmée :** après inscription d'un étudiant à un module puis redémarrage de Tomcat, le nombre de places du module (stocké dans MySQL) **reste diminué**, tandis que l'inscription (stockée en mémoire dans `Donnees`) **a disparu**.  
**Incohérence :** une place est définitivement consommée dans la base alors qu'aucun étudiant n'est inscrit au module, car les deux données résident dans deux supports indépendants (base de données vs RAM).

### Q8 — Dans `inscrire`, que se passe-t-il si `prendrePlace` réussit et que l'enregistrement de l'inscription échoue juste après ? Quelle garantie manque ?

La décrémentation de place est immédiatement validée (commitée) dans MySQL par `prendrePlace()`, mais l'inscription n'est jamais enregistrée : la place est perdue.  
La garantie qui manque est l'**atomicité transactionnelle** (propriété A d'ACID) : retirer la place et créer l'inscription doivent être regroupés dans une même transaction afin de réussir ensemble ou d'être annulés ensemble (*rollback*). C'est précisément ce qu'apporte le TP 3 avec JPA et un EJB transactionnel.
