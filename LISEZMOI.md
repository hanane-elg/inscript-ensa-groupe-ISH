# Inscript'ENSA – TP1

**Groupe : ISH**

**Membres :**
- EL GAFIF Hanane
- EL HADDADI Sabrine
- EL KHARFI Imane

**Version :** v1 – TP1

## Présentation du projet

Inscript'ENSA est une application web destinée à la gestion des inscriptions des étudiants aux modules de l'ENSA.

Cette première version permet aux étudiants de consulter le catalogue des modules, de gérer leur panier et de procéder à leurs inscriptions. Elle propose également un espace d'administration pour gérer les modules.

Les données sont stockées temporairement en mémoire à l'aide de la classe `Donnees`.

## Technologies utilisées

- Java 26
- Jakarta Servlet 6.1
- Apache Tomcat 11
- Eclipse IDE – Dynamic Web Project
- HTML / CSS
- HTTP Sessions et Cookies

## Fonctionnalités implémentées

- Consultation du catalogue des modules et affichage des détails.
- Recherche de modules.
- Gestion des sessions et authentification.
- Gestion du panier d'inscription.
- Utilisation des cookies pour mémoriser la dernière filière consultée.
- Gestion des étudiants connectés avec un listener.
- Mise en place de filtres : journalisation, maintenance, authentification et administration.
- Espace d'administration pour la gestion des modules.
- Protection contre les problèmes de concurrence lors de l'inscription à la dernière place disponible.
- Exportation du catalogue au format CSV.

## Lancement du projet

### Prérequis

- JDK 26
- Eclipse IDE avec la prise en charge des projets web dynamiques.
- Apache Tomcat 11.

### Configuration

1. Créer un projet Eclipse de type **Dynamic Web Project** nommé `inscript`.
2. Configurer le Dynamic Web Module en version 6.1.
3. Copier les dossiers `src/main/java` et `src/main/webapp` dans le projet.
4. Configurer Apache Tomcat 11 comme serveur.
5. Exécuter le projet avec **Run As → Run on Server**.

### Accès à l'application

http://localhost:8080/inscript/

## Comptes de test

| Identifiant | Mot de passe | Rôle          |
|-------------|--------------|---------------|
| D130000101  | salma2026    | Étudiant (GI) |
| D130000102  | ahmed2026    | Étudiant (GM) |
| D130000103  | youssef2026  | Étudiant (GI) |
| D130000104  | hajar2026    | Étudiant (GI) |
| admin       | admin2026    | Administrateur|

## Limitations de la version 1

- Les données sont stockées en mémoire et sont perdues au redémarrage du serveur.
- La persistance des données dans une base de données n'est pas encore implémentée.

Ces limitations seront prises en charge dans les versions suivantes du projet.

## Évolution du projet

La version 2 (TP2) introduit une base de données MySQL, une couche DAO avec JDBC et une architecture MVC utilisant JSP, JSTL et EL.

