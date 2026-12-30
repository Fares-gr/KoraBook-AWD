# Atelier 08 : Communication asynchrone avec RabbitMQ

**Membre :** Cyrine Ben Razzek  
**Microservice :** `ms-complexe` (port 8081)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif (atelier « Communication asynchrone avec RabbitMQ »)

`ms-complexe` **publie** un message texte quand un événement métier se produit, et **consomme** les messages d'un autre
microservice, sans appel REST direct entre les deux.

| Rôle | File | Quand ? | Consommé par |
|---|---|---|---|
| Producteur (`messaging/TerrainProducer`) | `terrainQueue` | quand le statut d'un terrain change (`PATCH /api/terrains/{id}/statut`) | `ms-reservation` (Fares) |
| Consommateur (`messaging/AnnonceConsumer`) | `annonceQueue` | publié par `ms-joueur` | `ms-complexe` (affiche une notification) |

Les quatre services de l'équipe forment une chaîne :
`ms-complexe` → **terrainQueue** → `ms-reservation` → **reservationQueue** → `ms-paiement` → **paiementQueue** → `ms-joueur` → **annonceQueue** → `ms-complexe`.

## Ce qui a changé depuis l'atelier 07

| Fichier | Modification |
|---|---|
| `ms-complexe/pom.xml` | `spring-boot-starter-amqp` |
| `application.properties` | `spring.rabbitmq.host/port/username/password` (localhost, 5672, guest, guest) |
| `config/RabbitMQConfig.java` | Déclare les files durables `annonceQueue` (écoutée) et `terrainQueue` (publiée) |
| `messaging/TerrainProducer.java` | `RabbitTemplate.convertAndSend("terrainQueue", message)` |
| `messaging/AnnonceConsumer.java` | `@RabbitListener(queues = "annonceQueue")` → affiche le message dans la console |
| `service/TerrainService.java` | Appel du producteur dans `changerStatut()` après la sauvegarde en base |
| `docker-compose.yml` | Service `rabbitmq:4-management` et `SPRING_RABBITMQ_HOST=rabbitmq` |

## 1. Installer et démarrer RabbitMQ

Comme dans l'atelier (Windows) : installer **Erlang**, puis **RabbitMQ**, puis en administrateur :
```bash
rabbitmq-plugins enable rabbitmq_management
rabbitmq-service start
rabbitmqctl status
```
Ou avec Docker : `docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:4-management`

Console : http://localhost:15672 (guest / guest).

## 2. Tester

Ordre : RabbitMQ → `eureka-server` → `ms-complexe` (sa base démarrée).

**Producteur :** `PATCH http://localhost:8081/api/terrains/1/statut` avec `{"statut": "MAINTENANCE"}` (jeton de `admin1`).
Console de `ms-complexe` : `Notification envoyée à RabbitMQ : Terrain 1 (Foot 5 - A, complexe Kora Arena) passé de DISPONIBLE à MAINTENANCE`.
Dans la console RabbitMQ (*Queues and Streams*), la file **`terrainQueue`** contient le message (*Ready* = 1)
tant que `ms-reservation` n'est pas démarré ; dès qu'il démarre, il l'affiche et le compteur revient à 0.

**Consommateur :** quand `ms-joueur` publie dans `annonceQueue`, la console de `ms-complexe` affiche :
```
===========================
 NOUVELLE NOTIFICATION (ms-joueur)
===========================
<le message>
===========================
```
Pour tester seul : console RabbitMQ → *Queues and Streams* → **annonceQueue** → *Publish message* → saisir un texte → *Publish message*.

**Test de la communication asynchrone :** arrêter `ms-complexe`, publier un message dans `annonceQueue` (*Ready* = 1),
redémarrer `ms-complexe` : le message est affiché et *Ready* repasse à 0. Le message n'est pas perdu pendant l'arrêt.

Avec Docker : `mvn clean install -DskipTests` dans les 3 projets, puis `docker compose up --build`.

## Captures à faire (rendu)

- Console de `ms-complexe` : « Notification envoyée à RabbitMQ » (producteur) et « NOUVELLE NOTIFICATION » (consommateur).
- Console RabbitMQ : la file avec 1 consommateur, puis un message *Ready* pendant l'arrêt du consommateur.

## Pousser cet atelier sur GitHub

Depuis la racine du dépôt, **avec ton propre compte Git** :
```bash
git pull --rebase
git add Cyrine/08-rabbitmq
git commit -m "feat(ms-complexe): atelier 08 - communication asynchrone RabbitMQ"
git push
```
