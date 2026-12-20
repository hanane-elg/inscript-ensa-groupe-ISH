# Groupe :ISH
# Membres : EL GAFIF Hanane, EL HADDADI Sabrine, EL KHARFI Imane
# TP 1 — Inscript'ENSA : réponses

---

## Situation 1 — Une servlet, plusieurs URL

| URL                     | `getServletPath()` | `getPathInfo()`| `getQueryString()` | Résultat |
|-------------------------|------------------------|--------------------|------------------------|----------------------|    
| `/inscript/modules` | `/modules`           | `null`           | `null`                | liste (filière du cookie si elle existe) |
| `/inscript/modules/` | `/modules` | `/` | `null` | liste |
| `/inscript/modules/M231` | `/modules` | `/M231` | `null` | détail de M231 |
| `/inscript/modules/M231/inscrits` | `/modules` | `/M231/inscrits` | `null` | 404 « Module inconnu : M231/inscrits » |
| `/inscript/modules?filiere=GM&x=1` | `/modules` | `null` | `filiere=GM&x=1` | liste GM, `x` ignoré |
| `/inscript/modules?filiere=XX` | `/modules` | `null` | `filiere=XX` | 404 « Filière inconnue : XX » |

- `POST /inscript/modules` → **405** (`HTTP method POST is not supported by this URL`).
- `/inscript/catalogue.csv` → 200, `Content-Type: text/csv`, `Content-Disposition: attachment; filename="catalogue.csv"`.
- `/inscript/modules/M231.csv` est traité par **`ModulesServlet`** → 404 « Module inconnu : M231.csv ».
  Ordre du conteneur : correspondance exacte, puis plus long préfixe (`/modules/*`), puis extension (`*.csv`), puis `/`. Le préfixe l'emporte sur l'extension.

**Questions**

1. Les deux URL désignent la même ressource (le catalogue) : même accès aux données, même mise en page, même filtre. Deux servlets dupliqueraient le code ; une seule suffit, en distinguant les cas avec `getPathInfo()`.
2. Le **chemin** identifie une ressource précise (`/modules/M231` : URL stable, mettable en favori). Le **paramètre** filtre ou trie une collection (`?filiere=GM`) : il est facultatif et combinable. C'est la convention qu'on retrouvera avec l'API REST (TP 4).
3. La page ne change pas : `sendError` a déjà validé la réponse, et ce qui est écrit ensuite est ignoré. Mais le code suivant **s'exécute** quand même : calculs inutiles, et risque d'effets de bord ou d'`IllegalStateException` (`forward`, `sendRedirect`, modification de données). Le `return` indique que la requête est terminée.
4. `HttpServlet.service()` envoie un `POST` vers `doPost()`, dont l'implémentation par défaut répond 405. On n'hérite d'un comportement que pour les méthodes qu'on redéfinit.

---

## Situation 2 — Une servlet dans une servlet

**Expériences**

1. `/inscript/recherche?q=jakarta` : la barre d'adresse **reste** `/inscript/recherche?q=jakarta`. Ligne de contrôle : `getRequestURI()` = `/inscript/modules/M231`, `getServletPath()` = `/modules`, `getPathInfo()` = `/M231`, `getQueryString()` = `q=jakarta`. Après un `forward`, les chemins sont ceux de la cible, mais la chaîne de requête reste celle d'origine. L'attribut `jakarta.servlet.forward.request_uri` = `/inscript/recherche` conserve l'URL initiale.
2. `/inscript/recherche?q=` : **deux** requêtes (**302** puis **200**), avec `Location: /inscript/modules`.
3. Avec `sendRedirect` à la place du `forward`, le message disparaît : le navigateur émet une **nouvelle** requête, les attributs de la première sont perdus.
4. `getRequestURI()` donne **la page** (`/inscript/modules`…) ; `jakarta.servlet.include.request_uri` donne **le fragment** (`/inscript/fragments/pied`).
5. Le texte « avant le forward » **n'apparaît pas** : `forward` vide le tampon avant d'appeler la cible. Avec `flushBuffer()` avant : le navigateur reçoit seulement « avant le forward » (statut 200) et la console affiche `IllegalStateException: Cannot forward after response has been committed`. Pour `sendRedirect` : `Cannot call sendRedirect() after the response has been committed`.
6. Réponse **200 sans `X-Test`** : statut et en-têtes fixés par une servlet incluse sont ignorés.
7. Avant le contrôle : 200 avec une page incomplète (titre vide, pas de pied, pas de `</html>`). Après : **404**.

**Tableau comparatif**

| | `include` | `forward` | `sendRedirect` |
|---|---|---|---|
| Qui envoie la requête suivante ? | la servlet A, côté serveur | la servlet A, côté serveur | le navigateur |
| Allers-retours HTTP | 1 | 1 | 2 |
| L'URL du navigateur change ? | non | non | oui |
| Attributs de requête conservés ? | oui | oui | non |
| Qui fixe statut et en-têtes ? | A (ceux de B sont ignorés) | B (ce que A a fixé reste sauf modification) | A envoie 302 + `Location` ; B fixe les siens dans la 2ᵉ requête |
| Ce qui était déjà écrit | conservé, le texte de B s'ajoute | effacé ; si déjà validé : `IllegalStateException` | perdu ; si déjà validé : `IllegalStateException` |

**Questions**

1. Une servlet incluse **ne peut pas** modifier les en-têtes : un `setContentType` dans `EnteteServlet` serait ignoré, la réponse partirait sans `charset=UTF-8` et les accents seraient abîmés. Il doit aussi précéder le premier `getWriter()`, ce que garantit `Page.debut`.
2. Le chemin **de la page** appelante, pas celui du fragment. Pour connaître sa propre identité, la servlet incluse lit `jakarta.servlet.include.servlet_path` / `request_uri`. Piège : une servlet qui s'inclut elle-même en se fiant à `getServletPath()` rappelle en réalité la page appelante et boucle.
3. Récursion infinie : chaque `forward` rappelle la même servlet jusqu'à `StackOverflowError` ; le navigateur reçoit **500**.

---

## Situation 3 — Se souvenir d'un étudiant

**Expériences**

1. Sur `/connexion` : **aucun** `JSESSIONID` (l'en-tête utilise `getSession(false)`). Après connexion : un `JSESSIONID` en `HttpOnly`.
2. Salma puis Hajar sans déconnexion : le `JSESSIONID` **change** (`changeSessionId()`). Mais sans nettoyage, **Hajar hérite du panier de Salma** (M232 apparaît), car `changeSessionId()` conserve les attributs. Correction (`ConnexionServlet.sessionPropre`) : retirer tous les attributs avant d'y mettre le nouvel utilisateur (ou `invalidate()` puis `getSession()`). Le compteur de connectés reste à 1 : `cne` est **remplacé** (`attributeReplaced`).
3. Deux navigateurs, deux étudiants : compteur **2**, deux paniers indépendants.
4. `JSESSIONID` supprimé puis panier rechargé : le serveur ne reconnaît plus le navigateur. Avec `AuthFilter` (situation 4) : redirection vers `/connexion` ; avant : session neuve sans `cne` (panier vide ou `NullPointerException`). L'ancienne session reste en mémoire jusqu'à expiration, et le compteur ne baisse qu'à ce moment.
5. Message : « 1 inscription(s) validée(s). Refusées : M233 est complet ; M311 n'est pas un module de la filière GI ». Après F5, c'est un `GET /etudiant/dossier` : le message a disparu (flash) et rien n'est revalidé (Post/Redirect/Get).
6. Connexion ratée : l'en-tête et le pied **disparaissent**, sans message d'erreur. La page est produite pendant un `POST`, et l'`include` conserve la méthode : Tomcat appelle `doPost()` du fragment, qui répond 405 (ignoré dans un `include`). Correction : `doPost` qui appelle `doGet` dans `EnteteServlet` et `PiedServlet`.
7. Avec `session-timeout` = 1 : expiration **entre 1 et 2 minutes** après la dernière requête, car Tomcat ne balaie les sessions expirées qu'environ une fois par minute. Le compteur de Youssef passe de 2 à 1 : l'invalidation retire les attributs (`attributeRemoved`).

**Questions**

1. Empêcher la **fixation de session** : un attaquant impose à la victime un identifiant qu'il connaît. Si l'identifiant ne change pas à la connexion, l'attaquant devient connecté sous le nom de la victime.
2. Un cookie est modifiable par le client (on pourrait y glisser un module complet ou inventé), limité en taille (~4 Ko), renvoyé à chaque requête et lisible sur le poste ; de toute façon le serveur doit valider le panier.
3. Un `GET` doit être sans effet : un lien préchargé, un robot ou une `<img src=".../deconnexion">` sur un autre site déconnecteraient l'étudiant à son insu. Tomcat répond **405** à `GET /inscript/deconnexion`.
4. `getSession()` crée une session pour chaque visiteur, même anonyme ou robot : des milliers de sessions gardées 15 minutes en mémoire, un `Set-Cookie` sur la première page, et un compteur faussé.
5. **Oui** : les onglets d'un même navigateur partagent le cookie `JSESSIONID`, donc la session. Une fenêtre privée ou un autre navigateur a son propre cookie.

---

## Situation 4 — Les filtres

**Expériences**

1. `/admin/inscrits` : anonyme **403**, Salma **403**, admin **200**. `/etudiant/panier` anonyme : **302** vers `/inscript/connexion`.
2. Maintenance active : `/modules` → **503** ; `/connexion` → **200** ; `/admin/inscrits` (admin) → **200**. Console pour `/modules` : `--> GET /inscript/modules` puis `<-- 503 /inscript/modules en 0 ms`.
3. Maintenance déclarée avant Journal : plus rien dans la console pour `/modules`, car le 503 est envoyé avant d'atteindre `JournalFilter`. L'ordre des `filter-mapping` est l'ordre de la chaîne.
4. Sans `chain.doFilter` dans `AuthFilter` : **200 avec page vide** (la chaîne s'arrête sans que personne n'écrive) ; Journal affiche quand même `<-- 200`.
5. `/inscript/rapport` non connecté : la liste des inscrits à M231 s'affiche (200). `AdminFilter` est mappé sur `/admin/*` avec le dispatcher par défaut `REQUEST` : il ne s'applique pas aux `forward`. Correction : ajouter `<dispatcher>REQUEST</dispatcher>` et `<dispatcher>FORWARD</dispatcher>`. Ensuite : anonyme **403**, admin **200**.
6. Les cinq messages : « Une lettre majuscule et trois chiffres (ex. M231) », « L'intitulé est obligatoire », « Filière inconnue », « Un nombre de 1 à 10 », « Un nombre positif ou nul » (en tête : « Le formulaire contient 5 erreur(s) »). Création de M299 : 302 vers `/inscript/modules/M299`.

**Questions**

1. L'ordre de plusieurs `@WebFilter` n'est **pas défini** par la spécification ; `web.xml` fixe l'ordre (ordre des `filter-mapping`) et permet de choisir les dispatchers sans modifier le Java.
2. Redirection vers `/connexion` : pour un **humain** non connecté. **401** : non authentifié face à un client capable de s'authentifier en HTTP (Basic, API REST), avec `WWW-Authenticate`. **403** : authentifié mais **non autorisé** (Salma sur `/admin`).
3. Avec `include` : **oui**, même défaut (dispatcher `INCLUDE` non couvert) ; une servlet publique pourrait publier le contenu d'`/admin/inscrits`. Avec `sendRedirect` : **non**, le navigateur refait une requête `REQUEST` qui traverse les filtres.
4. Non : un filtre protège des **URL**, pas des méthodes Java. Le rôle doit aussi être vérifié dans la couche métier (`@RolesAllowed` sur l'EJB, séance 5 / TP 4).

---

## Situation 5 — Cycle de vie, configuration et concurrence

**Rafale (M299, 1 place, trois validations simultanées)**

| Délai | Correction | Places restantes (essais 1, 2, 3) | Inscrits |
|---|---|---|---|
| 0 ms | non | 0 (presque toujours) | 1 |
| 200 ms | non | **−2** | **3** |
| 200 ms | oui | 0 | 1 (les autres : « M299 est complet ») |

Au démarrage : `>>> DemarrageListener.contextInitialized : 6 modules, delai de verification 0 ms`, **puis** `>>> PanierServlet.init()`. À l'arrêt : `>>> PanierServlet.destroy()`, **puis** `>>> DemarrageListener.contextDestroyed : N inscription(s)`.

**Questions**

1. À 0 ms, « vérifier » et « retirer » sont séparés de quelques nanosecondes, et les requêtes n'arrivent jamais exactement ensemble : la fenêtre est minuscule. Le défaut **existe quand même** : le jour des inscriptions, avec des centaines de requêtes et une vraie base (millisecondes entre lecture et écriture), il se produira.
2. Le bloc `synchronized (module)`. Sur toute la méthode, une seule inscription à la fois sur tout le site : avec 200 ms de vérification, 5 par seconde, soit ~25 minutes pour 1 500 étudiants × 5 modules. Par module, les inscriptions à des modules différents avancent en parallèle (jusqu'à 6 × 5 = 30 par seconde). On ne verrouille que ce qui est partagé : la place de **ce** module.
3. Une seule instance de servlet sert **tous** les threads : `cneCourant` est partagé. Pendant la rafale, la requête de Salma peut lire le CNE écrit par celle de Youssef et s'exécuter à son nom ; Salma n'est jamais inscrite. Règle : aucun état de requête dans un attribut de servlet, uniquement des variables locales.
4. Non : `synchronized` ne verrouille que **dans une JVM**. Deux Tomcat auraient chacun leur verrou et pourraient vendre la même place. C'est la **base de données** qui doit garantir la règle, dans une transaction : au TP 3, `@Version` sur l'entité `Module` (verrou optimiste, `OptimisticLockException` pour la seconde transaction). Alternatives : verrou de ligne, ou `UPDATE ... SET places = places - 1 WHERE places > 0` en testant le nombre de lignes modifiées.
5. Au démarrage, les `ServletContextListener` sont prévenus **avant** l'initialisation des filtres et servlets (les données doivent exister avant d'être utilisées). À l'arrêt, servlets et filtres sont détruits **avant** `contextDestroyed`, dans l'ordre inverse. Sans `loadOnStartup`, `init()` ne serait appelée qu'à la **première requête** vers `/etudiant/panier`, qui serait plus lente.

---

## Questions de synthèse

1. **Requête** (durée d'une réponse, `forward`/`include` compris) : `titre`, `message`. **Session** (un utilisateur, plusieurs requêtes) : `cne`, `role`, `panier`, `flash`. **Contexte** (toute l'application) : `donnees`, `maintenance`, compteur de connectés ; `anneeUniversitaire` et `delaiVerificationMs` sont des paramètres de contexte (`web.xml`), pas des attributs. **Cookie** (sur le poste, 30 jours) : `derniereFiliere`. Critère : qui doit voir la donnée, et pendant combien de temps.
2. Les servlets contiennent de nombreux `out.println("<…` : on veut déplacer tout le HTML vers des pages JSP et ne garder dans la servlet que la lecture des paramètres, l'appel au métier et le choix de la vue (`forward`) : c'est le MVC de la séance 3. *(Le nombre exact d'appels est à compter dans votre propre code.)*
3. **Change** : l'implémentation de `Donnees` (DAO JDBC, SQL) et la protection de la dernière place (dans la base plutôt que `synchronized`). **Ne change pas** : les URL, les servlets (si elles appellent les mêmes méthodes), les filtres, la session, le panier, le cookie, les règles R1 à R3 vues de l'extérieur. C'est l'intérêt d'avoir isolé les données derrière une classe.
