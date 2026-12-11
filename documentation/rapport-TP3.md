# TP3 — Atelier Microservices, Kafka et Sécurité OAuth2/JWT

## 1. Environnement de travail

- Système : Ubuntu 24.04.5 LTS sous WSL2
- Java : OpenJDK 21.0.13.1
- Maven : Apache Maven 3.9.16
- MySQL : 8.0.46

## 2. Configuration MySQL

Deux bases de données indépendantes ont été créées :

- `filiere_db` : utilisée par filiere-service.
- `etudiant_db` : utilisée par etudiant-service.

Un utilisateur applicatif `faculte_app` a été créé avec les privilèges nécessaires sur ces deux bases.

La connexion avec cet utilisateur a été vérifiée depuis Ubuntu.
L'accès à `filiere_db` et la sélection de cette base ont été confirmés.

### Captures d'écran

- `03-mysql-databases.png`
- `04-mysql-user-connection.png`
- `05-mysql-service-active.png` : vérification du service MySQL actif.


### Topic Kafka

Le topic `faculte.filieres.v1` a été créé et vérifié avec succès.

- Nombre de partitions : 1.
- Facteur de réplication : 1.
- Leader : 1.
- Réplique synchronisée (ISR) : 1.

Capture : `09-kafka-topic-created.png`.

### Démonstration de l'envoi et de la réception d'un événement Kafka

Le test a été réalisé à l'aide de deux terminaux Ubuntu ouverts simultanément.

**1. Premier terminal — Démarrage du consommateur**

Le premier terminal exécute `kafka-console-consumer.sh` sur le topic `faculte.filieres.v1`. Le consommateur reste en écoute et attend l'arrivée d'un message.

Capture : `10-kafka-consumer-listening.png`.

**2. Deuxième terminal — Envoi de l'événement**

Un deuxième terminal Ubuntu a été ouvert en parallèle afin d'exécuter `kafka-console-producer.sh`.

Le producteur envoie un événement JSON de type `CREATED`, avec la clé Kafka `1`, correspondant à l'identifiant de la filière.

Capture : `11-kafka-producer-send-event.png`.

**3. Premier terminal — Réception de l'événement**

Après l'envoi depuis le deuxième terminal, le premier terminal affiche automatiquement une nouvelle ligne contenant la clé `1` et le contenu JSON transmis.

Cette observation confirme que le message a été correctement publié dans le topic et reçu par le consommateur Kafka.

Capture : `12-kafka-consumer-received-event.png`.

Le test confirme le fonctionnement de la communication asynchrone entre un producteur et un consommateur Kafka.
