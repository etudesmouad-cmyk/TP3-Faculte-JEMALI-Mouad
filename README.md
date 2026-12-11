# TP3 — Architecture microservices sécurisée avec Kafka et OAuth2/JWT

**Projet universitaire :** Gestion des filières et des étudiants  
**Auteur :** Mouad JEMALI  
**Dépôt GitHub :** [TP3-Faculte-JEMALI-Mouad](https://github.com/etudesmouad-cmyk/TP3-Faculte-JEMALI-Mouad)

---

## Table des matières

1. [Présentation du projet](#1-présentation-du-projet)
2. [Objectifs pédagogiques et techniques](#2-objectifs-pédagogiques-et-techniques)
3. [Architecture générale](#3-architecture-générale)
4. [Technologies utilisées](#4-technologies-utilisées)
5. [Organisation du dépôt](#5-organisation-du-dépôt)
6. [Description des microservices](#6-description-des-microservices)
7. [Communication asynchrone avec Kafka](#7-communication-asynchrone-avec-kafka)
8. [Sécurité et authentification OAuth2/JWT](#8-sécurité-et-authentification-oauth2jwt)
9. [Modèle de données et persistance](#9-modèle-de-données-et-persistance)
10. [API REST](#10-api-rest)
11. [Installation et préparation de l'environnement](#11-installation-et-préparation-de-lenvironnement)
12. [Compilation et démarrage](#12-compilation-et-démarrage)
13. [Scénarios de validation et résultats](#13-scénarios-de-validation-et-résultats)
14. [Galerie des 38 captures d'écran](#14-galerie-des-38-captures-décran)
15. [Sécurité du dépôt et bonnes pratiques](#15-sécurité-du-dépôt-et-bonnes-pratiques)
16. [Conclusion et perspectives](#16-conclusion-et-perspectives)

---

## 1. Présentation du projet

Ce projet consiste à concevoir et réaliser une architecture distribuée basée sur des microservices pour la gestion des filières et des étudiants d'un établissement universitaire.

L'application est organisée autour de trois services indépendants :

- **Auth Service :** responsable de l'authentification, de la génération des jetons JWT et de leur renouvellement.
- **Filière Service :** responsable de la gestion des filières universitaires.
- **Étudiant Service :** responsable de la gestion des étudiants et de la consultation des informations relatives aux filières.

La communication entre certains composants repose sur Apache Kafka. Lorsqu'une filière est créée, modifiée ou supprimée, un événement est publié afin que le service Étudiant puisse actualiser sa propre projection locale des filières.

La sécurité des API repose sur OAuth2 Resource Server et des jetons JWT signés avec l'algorithme RS256. Les autorisations sont contrôlées selon les rôles ADMIN et USER.

Le projet met ainsi en œuvre plusieurs notions essentielles du développement backend moderne : architecture microservices, séparation des responsabilités, persistance relationnelle, communication événementielle, authentification centralisée et contrôle d'accès.

## 2. Objectifs pédagogiques et techniques

Les principaux objectifs de ce travail pratique sont les suivants :

1. Concevoir une application distribuée composée de plusieurs microservices Spring Boot.
2. Organiser le projet sous forme d'un projet Maven multi-modules.
3. Mettre en place des bases de données MySQL indépendantes pour les services métier.
4. Développer des API REST pour la gestion des filières et des étudiants.
5. Centraliser l'authentification dans un service dédié.
6. Générer et valider des jetons JWT signés avec RSA.
7. Mettre en place un contrôle d'accès basé sur les rôles.
8. Utiliser Apache Kafka pour diffuser les événements métier.
9. Mettre en place une projection locale des filières dans le service Étudiant.
10. Vérifier le comportement fonctionnel et sécuritaire à travers des requêtes HTTP et des tests.

## 3. Architecture générale

### 3.1 Vue d'ensemble

L'architecture repose sur trois microservices Spring Boot qui communiquent à travers des interfaces REST et un mécanisme de publication/consommation d'événements Kafka.

Le service Auth délivre les jetons JWT. Les services Filière et Étudiant vérifient ces jetons avant d'autoriser l'accès à leurs ressources protégées.

Le service Filière publie les événements métier dans Kafka. Le service Étudiant consomme ces événements et maintient une projection locale des filières.

### 3.2 Schéma logique

```mermaid
flowchart TB
    Client["Client REST / Postman"]
    Auth["Auth Service<br/>Port 9000"]
    Filiere["Filière Service<br/>Port 8081"]
    Etudiant["Étudiant Service<br/>Port 8082"]
    Kafka["Apache Kafka<br/>Port 9092"]
    DBF[("MySQL<br/>filiere_db")]
    DBE[("MySQL<br/>etudiant_db")]

    Client -->|"Authentification / renouvellement"| Auth
    Auth -->|"JWT RS256 / JWKS"| Client
    Client -->|"API protégée + JWT"| Filiere
    Client -->|"API protégée + JWT"| Etudiant

    Filiere --> DBF
    Etudiant --> DBE

    Filiere -->|"Publication événements"| Kafka
    Kafka -->|"Consommation événements"| Etudiant
    Etudiant -->|"Mise à jour projection"| DBE
```

### 3.3 Ports utilisés

| Composant | Port | Fonction |
|---|---:|---|
| Auth Service | 9000 | Authentification et jetons JWT |
| Filière Service | 8081 | Gestion des filières |
| Étudiant Service | 8082 | Gestion des étudiants |
| Apache Kafka | 9092 | Transport des événements |
| MySQL | 3306 | Persistance relationnelle |

### 3.4 Principes architecturaux

L'architecture applique plusieurs principes :

- **Séparation des responsabilités :** chaque service possède un domaine fonctionnel précis.
- **Autonomie des services :** chaque service métier dispose de sa propre base de données.
- **Communication synchrone :** les opérations REST sont utilisées pour les interactions directes.
- **Communication asynchrone :** Kafka permet de diffuser les événements sans couplage direct entre producteur et consommateur.
- **Sécurité centralisée :** l'authentification est confiée au service Auth.
- **Contrôle d'accès distribué :** chaque service métier valide les jetons reçus.

## 4. Technologies utilisées

| Technologie | Utilisation |
|---|---|
| Java 21 | Langage de développement |
| Spring Boot 3.5.16 | Framework backend |
| Spring Web | Développement des API REST |
| Spring Security | Sécurisation des endpoints |
| Spring OAuth2 Resource Server | Validation des JWT |
| Spring Data JPA | Accès aux données |
| Maven | Gestion des dépendances et compilation |
| MySQL 8 | Bases de données relationnelles |
| Apache Kafka 3.9.1 | Messagerie événementielle |
| Kafka KRaft | Gestion du cluster Kafka sans ZooKeeper |
| Spring Kafka | Intégration Kafka avec Spring |
| Springdoc OpenAPI | Documentation des API |
| JWT / JWS | Authentification par jetons signés |
| RSA / RS256 | Signature asymétrique des jetons |
| Git et GitHub | Gestion de versions et publication |

## 5. Organisation du dépôt

Le dépôt est organisé autour d'un POM parent et de trois modules Maven.

```text
TP3-Faculte/
├── pom.xml
├── .gitignore
├── auth-service/
│   ├── pom.xml
│   ├── keys/
│   └── src/
├── filiere-service/
│   ├── pom.xml
│   └── src/
├── etudiant-service/
│   ├── pom.xml
│   └── src/
├── config/
│   └── kafka/
│       └── server.properties
└── documentation/
    ├── rapport-TP3.md
    └── screenshots/
        ├── 01-java21-version.png
        ├── ...
        └── 36-admin-delete-filiere-204.png
```

Le fichier `pom.xml` situé à la racine définit le projet parent et déclare les trois modules :

- `auth-service`
- `filiere-service`
- `etudiant-service`

Les fichiers `application.yml` propres à chaque service regroupent leurs paramètres de configuration.

Le répertoire `documentation/screenshots/` contient les captures d'écran utilisées pour illustrer les étapes de réalisation et les résultats des vérifications.

## 6. Description des microservices

### 6.1 Auth Service

**Port : 9000**

Le service d'authentification constitue le point central de gestion des identités et des jetons.

Ses responsabilités sont :

- Authentifier les utilisateurs.
- Vérifier les identifiants fournis.
- Générer des jetons d'accès JWT.
- Générer et traiter les jetons de renouvellement.
- Publier la clé publique nécessaire à la vérification des signatures.
- Exposer les informations JWKS.

Les principaux endpoints sont :

| Méthode | Endpoint | Fonction |
|---|---|---|
| POST | `/auth/login` | Authentification |
| POST | `/auth/refresh` | Renouvellement du jeton |
| GET | `/.well-known/jwks.json` | Publication de la clé publique |

### 6.2 Filière Service

**Port : 8081**

Ce service gère les filières universitaires.

Il permet notamment :

- La création d'une filière.
- La consultation des filières.
- La consultation d'une filière par identifiant.
- La modification d'une filière.
- La suppression d'une filière.
- La publication d'événements Kafka après les opérations métier concernées.

Les données sont persistées dans la base `filiere_db`.

### 6.3 Étudiant Service

**Port : 8082**

Ce service gère les étudiants et leurs informations.

Ses responsabilités comprennent :

- La création d'un étudiant.
- La consultation des étudiants.
- La consultation d'un étudiant par identifiant.
- La modification et la suppression d'un étudiant.
- La validation de la filière associée.
- La consultation d'une projection locale des filières alimentée par Kafka.

Les données des étudiants sont persistées dans `etudiant_db`.

## 7. Communication asynchrone avec Kafka

### 7.1 Rôle de Kafka

Apache Kafka est utilisé comme système de messagerie événementielle entre le service Filière et le service Étudiant.

Cette approche évite de rendre les deux services directement dépendants l'un de l'autre pour la synchronisation des informations relatives aux filières.

### 7.2 Configuration du broker

Le projet utilise Apache Kafka 3.9.1 avec le mode KRaft. Ce mode permet à Kafka de gérer ses métadonnées sans dépendre de ZooKeeper.

Le broker est configuré sur le port `9092`.

Le stockage Kafka a été initialisé et le broker démarré avant les tests de publication et de consommation.

### 7.3 Topic utilisé

Le topic principal est :

```text
faculte.filieres.v1
```

Il est configuré avec une partition et un facteur de réplication égal à 1 dans l'environnement local de démonstration.

### 7.4 Publication des événements

Le service Filière publie des événements lorsqu'une opération métier modifie l'état d'une filière.

Les événements pris en charge comprennent :

- `FILIERE_CREATED`
- `FILIERE_UPDATED`
- `FILIERE_DELETED`

Les informations publiées comprennent notamment le type d'événement, l'identifiant de la filière, son code, son nom, sa description et la date de l'événement.

La clé Kafka utilisée par le producteur applicatif correspond au code de la filière.

### 7.5 Consommation des événements

Le service Étudiant consomme les événements du topic `faculte.filieres.v1`.

Le consommateur met à jour une projection locale des filières. Il prend en compte le type d'événement et la date de l'événement afin d'éviter qu'une information plus ancienne remplace une information plus récente.

La projection permet au service Étudiant de disposer localement des informations nécessaires à ses contrôles métier.

### 7.6 Validation de Kafka

Les vérifications réalisées comprennent :

1. La vérification de la version Kafka.
2. Le formatage du stockage KRaft.
3. Le démarrage du broker.
4. La création du topic.
5. Le lancement d'un consommateur.
6. La publication d'un événement.
7. La réception de l'événement par le consommateur.
8. La vérification de la projection côté Étudiant.

## 8. Sécurité et authentification OAuth2/JWT

### 8.1 Authentification centralisée

L'authentification est réalisée par le service Auth. Après validation des identifiants, celui-ci délivre un jeton JWT destiné à être présenté aux API protégées.

Les services Filière et Étudiant fonctionnent comme des serveurs de ressources OAuth2 : ils valident les jetons avant de traiter les requêtes.

### 8.2 Signature asymétrique RSA

Les jetons sont signés avec l'algorithme `RS256`.

Le principe repose sur deux clés :

- Une clé privée, conservée uniquement par le service Auth, pour signer les jetons.
- Une clé publique, publiée via JWKS, pour permettre aux services de vérifier les signatures.

La clé privée n'est pas destinée à être publiée dans le dépôt Git.

### 8.3 Claims des jetons

Les jetons contiennent notamment les informations suivantes :

| Claim | Rôle |
|---|---|
| `iss` | Identifiant de l'émetteur |
| `aud` | Audience destinataire |
| `exp` | Date d'expiration |
| `type` | Type du jeton |
| `roles` | Rôles de l'utilisateur |

L'émetteur configuré est `http://localhost:9000` et l'audience attendue par les API est `faculte-api`.

Les API métier acceptent les jetons de type `access`. Un jeton de renouvellement ne doit pas être utilisé pour accéder directement aux ressources métier.

### 8.4 Durée de validité

Les durées configurées sont :

- Jeton d'accès : 900 secondes.
- Jeton de renouvellement : 604800 secondes.

### 8.5 Gestion des rôles

Deux rôles principaux sont utilisés :

- `ADMIN` : accès aux opérations d'administration et de modification.
- `USER` : accès limité aux opérations de consultation autorisées.

Les règles sont appliquées au niveau des endpoints.

| Opération | ADMIN | USER |
|---|---:|---:|
| Consulter la liste des filières | Autorisé | Refusé |
| Consulter une filière par identifiant | Autorisé | Autorisé |
| Créer une filière | Autorisé | Refusé |
| Modifier une filière | Autorisé | Refusé |
| Supprimer une filière | Autorisé | Refusé |
| Consulter les étudiants | Autorisé | Autorisé |
| Créer un étudiant | Autorisé | Refusé |
| Modifier un étudiant | Autorisé | Refusé |
| Supprimer un étudiant | Autorisé | Refusé |

### 8.6 Vérification des jetons

Les services vérifient notamment :

- La signature cryptographique.
- L'émetteur attendu.
- L'audience attendue.
- La date d'expiration.
- Le type de jeton.
- Les rôles associés à l'utilisateur.

Cette validation empêche notamment l'utilisation d'un jeton de renouvellement comme jeton d'accès aux API métier.

## 9. Modèle de données et persistance

### 9.1 Bases de données indépendantes

Le projet utilise deux bases MySQL distinctes :

| Base | Service propriétaire |
|---|---|
| `filiere_db` | Filière Service |
| `etudiant_db` | Étudiant Service |

Chaque service métier gère ses propres données et son propre accès à la persistance.

### 9.2 Gestion des étudiants et des filières

Une filière représente une formation universitaire identifiée par un code et caractérisée par un nom et une description.

Un étudiant est associé à une filière. Le service Étudiant s'appuie sur les informations de sa projection locale pour effectuer les contrôles nécessaires.

La projection locale des filières n'a pas pour objectif de remplacer la base du service Filière : elle constitue une représentation locale alimentée par les événements Kafka.

## 10. API REST

### 10.1 API d'authentification

| Méthode | Endpoint | Description |
|---|---|---|
| POST | `/auth/login` | Connexion |
| POST | `/auth/refresh` | Renouvellement |
| GET | `/.well-known/jwks.json` | Clé publique JWKS |

### 10.2 API Filière

Préfixe : `/api/filieres`

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/api/filieres` | Liste des filières |
| GET | `/api/filieres/{id}` | Détail d'une filière |
| POST | `/api/filieres` | Création |
| PUT | `/api/filieres/{id}` | Modification |
| DELETE | `/api/filieres/{id}` | Suppression |

### 10.3 API Étudiant

Préfixe : `/api/etudiants`

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/api/etudiants` | Liste des étudiants |
| GET | `/api/etudiants/{id}` | Détail d'un étudiant |
| POST | `/api/etudiants` | Création |
| PUT | `/api/etudiants/{id}` | Modification |
| DELETE | `/api/etudiants/{id}` | Suppression |

Le service Étudiant expose également des routes de consultation de sa projection locale des filières sous `/api/filieres`.

### 10.4 Documentation OpenAPI

La documentation des API est intégrée avec Springdoc OpenAPI. Elle permet de consulter les endpoints, les méthodes HTTP et les informations relatives aux opérations exposées.

## 11. Installation et préparation de l'environnement

### 11.1 Prérequis

L'environnement de développement utilisé est Ubuntu 24.04 sous WSL2.

Les outils nécessaires sont :

- Java JDK 21.
- Maven 3.9.x ou le Maven Wrapper du projet.
- MySQL 8.x.
- Apache Kafka 3.9.1.
- Git.
- Un client HTTP tel que Postman ou `curl`.

### 11.2 Vérifier Java et Maven

```bash
java -version
mvn -version
```

### 11.3 Vérifier MySQL

```bash
sudo systemctl status mysql
```

Les bases de données `filiere_db` et `etudiant_db` doivent être disponibles et les paramètres de connexion doivent correspondre aux fichiers `application.yml` des services.

### 11.4 Vérifier Kafka

Vérifier que le broker Kafka est opérationnel sur le port `9092` et que le topic `faculte.filieres.v1` est disponible.

### 11.5 Configuration applicative

Chaque microservice possède son propre fichier `application.yml` dans `src/main/resources/`.

Avant le lancement, vérifier les paramètres suivants :

- Le port du service.
- L'URL de connexion MySQL.
- Le nom de la base.
- Les paramètres Kafka.
- L'émetteur et l'audience JWT.
- L'URL JWKS du service Auth.

Les mots de passe et les clés privées doivent être conservés dans l'environnement local et ne doivent pas être publiés dans le dépôt.

## 12. Compilation et démarrage

### 12.1 Se placer à la racine

```bash
cd ~/TP3-Faculte
```

### 12.2 Compiler les trois modules

Avec le Maven Wrapper :

```bash
./mvnw clean install
```

Ou avec Maven installé :

```bash
mvn clean install
```

La compilation doit se terminer avec le résultat `BUILD SUCCESS`.

### 12.3 Démarrer les services

Les trois services doivent être démarrés dans des terminaux distincts, après vérification de la disponibilité de MySQL et de Kafka.

Service Auth :

```bash
cd ~/TP3-Faculte/auth-service
../mvnw spring-boot:run
```

Service Filière :

```bash
cd ~/TP3-Faculte/filiere-service
../mvnw spring-boot:run
```

Service Étudiant :

```bash
cd ~/TP3-Faculte/etudiant-service
../mvnw spring-boot:run
```

Les services sont accessibles sur les ports indiqués dans la section Architecture générale.

## 13. Scénarios de validation et résultats

Les vérifications réalisées couvrent le démarrage de l'environnement, la compilation, l'authentification, les autorisations, les opérations métier et la communication événementielle.

### 13.1 Environnement technique

Les versions de Java et Maven ont été vérifiées. La disponibilité de MySQL et de Kafka a également été contrôlée.

### 13.2 Compilation

Le projet Maven multi-modules a été compilé et validé. Les captures documentent le résultat de compilation des modules.

### 13.3 Authentification

Les scénarios documentés comprennent :

- La récupération de la clé publique via JWKS.
- Une authentification réussie.
- Le renouvellement d'un jeton.
- Le rejet d'un jeton d'accès présenté comme jeton de renouvellement.
- Le rejet d'un jeton de renouvellement utilisé sur une API métier.

### 13.4 Autorisations

Les tests documentés vérifient notamment :

- L'accès ADMIN aux ressources de gestion.
- Le refus d'accès d'un utilisateur USER à certaines opérations réservées à ADMIN.
- L'accès USER autorisé à certaines consultations.
- Le refus d'une opération POST non autorisée avec une réponse HTTP 403.

### 13.5 Gestion des filières

Les opérations de création, consultation, modification et suppression ont été vérifiées.

Les cas d'erreur documentés comprennent notamment le rejet d'un code de filière déjà utilisé, avec une réponse HTTP 409.

### 13.6 Gestion des étudiants

Les scénarios documentés couvrent la création, la consultation, la modification et les contrôles liés à la filière associée.

Les captures montrent également le refus des opérations non autorisées, le rejet d'un code étudiant en doublon et le traitement d'une filière invalide.

### 13.7 Communication Kafka

Les captures illustrent la création du topic, l'écoute du consommateur, l'envoi d'un événement et sa réception. La projection des filières côté Étudiant est également documentée.

### 13.8 Codes HTTP observés

| Code HTTP | Signification | Exemple dans le projet |
|---:|---|---|
| 200 | OK | Consultation ou modification réussie |
| 201 | Created | Création d'une ressource |
| 204 | No Content | Suppression réussie |
| 403 | Forbidden | Rôle insuffisant |
| 409 | Conflict | Code métier en doublon |
| 422 | Unprocessable Entity | Données métier invalides |

Les captures présentées ci-dessous constituent les preuves visuelles des scénarios effectivement documentés.

## 14. Galerie des 38 captures d'écran

Les captures sont conservées dans `documentation/screenshots/`. Elles sont intégrées directement à cette documentation afin de permettre une consultation depuis GitHub.

### 14.1 Environnement et outils

**Figure 1 — Vérification de la version Java 21**

![Figure 1 - Java 21](documentation/screenshots/01-java21-version.png)

**Figure 2 — Vérification de la version Maven**

![Figure 2 - Maven](documentation/screenshots/02-maven-version.png)

**Figure 3 — Bases de données MySQL**

![Figure 3 - Bases MySQL](documentation/screenshots/03-mysql-databases.png)

**Figure 4 — Connexion de l'utilisateur applicatif MySQL**

![Figure 4 - Connexion MySQL](documentation/screenshots/04-mysql-user-connection.png)

**Figure 5 — Vérification du service MySQL actif**

![Figure 5 - Service MySQL](documentation/screenshots/05-mysql-service-active.png)

**Figure 6 — Vérification de la version Kafka**

![Figure 6 - Version Kafka](documentation/screenshots/06-kafka-version.png)

### 14.2 Configuration et validation de Kafka

**Figure 7 — Initialisation du stockage Kafka en mode KRaft**

![Figure 7 - KRaft](documentation/screenshots/07-kafka-kraft-storage-formatted.png)

**Figure 8 — Démarrage du broker Kafka**

![Figure 8 - Broker Kafka](documentation/screenshots/08-kafka-broker-started.png)

**Figure 9 — Création du topic faculte.filieres.v1**

![Figure 9 - Topic Kafka](documentation/screenshots/09-kafka-topic-created.png)

**Figure 10 — Consommateur Kafka en attente de messages**

![Figure 10 - Consumer Kafka](documentation/screenshots/10-kafka-consumer-listening.png)

**Figure 11 — Publication d'un événement par le producteur**

![Figure 11 - Producer Kafka](documentation/screenshots/11-kafka-producer-send-event.png)

**Figure 12 — Réception de l'événement par le consommateur**

![Figure 12 - Réception Kafka](documentation/screenshots/12-kafka-consumer-received-event.png)

### 14.3 Compilation du projet

**Figure 13 — Compilation réussie du projet Maven multi-modules**

![Figure 13 - Compilation Maven](documentation/screenshots/13-maven-multi-modules-success.png)

**Figure 14 — Validation des modules du projet**

![Figure 14 - Validation Maven](documentation/screenshots/14-maven-all-modules-validated.png)

### 14.4 Authentification et gestion des jetons

**Figure 15 — Publication de la clé publique via JWKS**

![Figure 15 - JWKS](documentation/screenshots/15-auth-service-jwks-success.png)

**Figure 16 — Authentification réussie**

![Figure 16 - Login](documentation/screenshots/16-auth-service-login-success.png)

**Figure 17 — Renouvellement du jeton**

![Figure 17 - Refresh](documentation/screenshots/17-auth-service-refresh-success.png)

**Figure 18 — Rejet d'un jeton d'accès utilisé comme jeton de renouvellement**

![Figure 18 - Rejet access token](documentation/screenshots/18-auth-service-access-token-rejected-as-refresh.png)

### 14.5 Gestion des filières et contrôle des rôles

**Figure 19 — Accès ADMIN aux ressources des filières**

![Figure 19 - Accès ADMIN](documentation/screenshots/19-admin-access-filieres.png)

**Figure 20 — Création d'une filière par ADMIN**

![Figure 20 - Création filière](documentation/screenshots/20-admin-create-filiere.png)

**Figure 21 — Consultation de la liste des filières**

![Figure 21 - Liste filières](documentation/screenshots/21-admin-list-filieres.png)

**Figure 22 — Consultation GET autorisée pour USER : HTTP 200**

![Figure 22 - USER GET 200](documentation/screenshots/22a-user-get-200.png)

**Figure 23 — Tentative POST interdite pour USER : HTTP 403**

![Figure 23 - USER POST 403](documentation/screenshots/22b-user-post-403.png)

**Figure 24 — Rejet d'un jeton de renouvellement sur une API métier**

![Figure 24 - Refresh token rejeté](documentation/screenshots/23-refresh-token-rejected.png)

**Figure 25 — Rejet d'un code de filière déjà existant : HTTP 409**

![Figure 25 - Doublon filière](documentation/screenshots/24-duplicate-filiere-code-409.png)

**Figure 26 — Documentation Swagger / OpenAPI du service Filière**

![Figure 26 - Swagger Filière](documentation/screenshots/25-filiere-swagger-openapi.png)

**Figure 27 — Capture complémentaire du TP3**

![Figure 27 - Capture complémentaire](documentation/screenshots/26.png)

### 14.6 Service Étudiant et synchronisation des filières

**Figure 28 — Projection locale des filières alimentée par Kafka**

![Figure 28 - Projection Kafka](documentation/screenshots/26-etudiant-kafka-projection.png)

**Figure 29 — Création d'un étudiant par ADMIN**

![Figure 29 - Création étudiant](documentation/screenshots/27-admin-create-etudiant.png)

**Figure 30 — Consultation de la liste des étudiants**

![Figure 30 - Liste étudiants](documentation/screenshots/28-admin-list-etudiants.png)

**Figure 31 — Consultation des étudiants autorisée pour USER : HTTP 200**

![Figure 31 - USER GET étudiants](documentation/screenshots/29-user-get-etudiants-200.png)

**Figure 32 — Création d'un étudiant interdite pour USER : HTTP 403**

![Figure 32 - USER POST étudiants](documentation/screenshots/30-user-post-etudiants-403.png)

**Figure 33 — Rejet d'un code étudiant en doublon : HTTP 409**

![Figure 33 - Doublon étudiant](documentation/screenshots/31-duplicate-etudiant-code-409.png)

**Figure 34 — Rejet d'une filière invalide : HTTP 422**

![Figure 34 - Filière invalide](documentation/screenshots/32-etudiant-invalid-filiere-422.png)

**Figure 35 — Modification d'un étudiant par ADMIN : HTTP 200**

![Figure 35 - Modification étudiant](documentation/screenshots/33-admin-update-etudiant-200.png)

### 14.7 Opérations complémentaires sur les filières

**Figure 36 — Consultation d'une filière par identifiant : HTTP 200**

![Figure 36 - GET filière](documentation/screenshots/34-admin-get-filiere-by-id-200.png)

**Figure 37 — Modification d'une filière par ADMIN : HTTP 200**

![Figure 37 - PUT filière](documentation/screenshots/35-admin-update-filiere-200.png)

**Figure 38 — Suppression d'une filière par ADMIN : HTTP 204**

![Figure 38 - DELETE filière](documentation/screenshots/36-admin-delete-filiere-204.png)

## 15. Sécurité du dépôt et bonnes pratiques

La sécurité concerne également la gestion du code source et des fichiers de configuration.

Les précautions suivantes sont appliquées :

- La clé privée RSA du service Auth est conservée localement et exclue du dépôt Git.
- Les fichiers de configuration locaux contenant des informations sensibles ne doivent pas être publiés.
- Le répertoire `target/` généré par Maven est exclu du suivi Git.
- Les données locales Kafka ne sont pas publiées.
- Les fichiers temporaires et journaux ne sont pas destinés à être versionnés.
- Les mots de passe ne doivent pas être intégrés directement dans les fichiers publics.

Le fichier `.gitignore` protège notamment les chemins et motifs suivants :

```gitignore
auth-service/keys/private.pem
**/keys/private.pem
**/target/
.env
application-local.properties
kafka-data/
*.log
*.tmp
.DS_Store
```

Avant toute publication, il est recommandé de contrôler les fichiers suivis par Git et de vérifier qu'aucune clé privée ou donnée confidentielle n'est présente dans les modifications.

## 16. Conclusion et perspectives

Ce TP a permis de mettre en œuvre une architecture microservices destinée à la gestion des filières et des étudiants d'un établissement universitaire.

La solution développée combine trois services Spring Boot indépendants, une persistance MySQL séparée, une authentification centralisée basée sur OAuth2/JWT et une communication événementielle à l'aide d'Apache Kafka.

Les validations documentées montrent notamment le fonctionnement de l'authentification, la distinction des rôles ADMIN et USER, le traitement des opérations métier, la gestion de certaines erreurs HTTP et la réception des événements Kafka par le service Étudiant.

Ce travail constitue une mise en pratique des concepts fondamentaux des architectures distribuées et de la sécurisation des API.

### Perspectives d'amélioration

Plusieurs évolutions pourraient être envisagées :

- Ajouter une passerelle API (API Gateway).
- Mettre en place un service de découverte.
- Déployer les microservices dans des conteneurs Docker.
- Ajouter une orchestration Kubernetes.
- Renforcer la supervision avec des métriques et des tableaux de bord.
- Ajouter des tests d'intégration automatisés.
- Mettre en place un pipeline CI/CD complet.
- Améliorer la gestion des secrets avec un gestionnaire dédié.

---

**Auteur : Mouad JEMALI**  
**Projet : TP3 — Architecture microservices sécurisée**  
**Dépôt :** [GitHub — TP3-Faculte-JEMALI-Mouad](https://github.com/etudesmouad-cmyk/TP3-Faculte-JEMALI-Mouad)
