# Atelier 08 : Communication asynchrone avec RabbitMQ

**Membre :** Fares Gargouri  
**Microservice :** `ms-reservation` (port 8082)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif (atelier « Communication asynchrone avec RabbitMQ »)

`ms-reservation` **publie** un message texte quand un événement métier se produit, et **consomme** les messages d'un autre
microservice, sans appel REST direct entre les deux.

| Rôle | File | Quand ? | Consommé par |
|---|---|---|---|
| Producteur (`messaging/ReservationProducer`) | `reservationQueue` | à chaque nouvelle réservation (`POST /api/reservations`) | `ms-paiement` (Wissal) |
| Consommateur (`messaging/TerrainConsumer`) | `terrainQueue` | publié par `ms-complexe` | `ms-reservation` (affiche une notification) |

Les quatre services de l'équipe forment une chaîne :
`ms-complexe` → **terrainQueue** → `ms-reservation` → **reservationQueue** → `ms-paiement` → **paiementQueue** → `ms-joueur` → **annonceQueue** → `ms-complexe`.

## Ce qui a changé depuis l'atelier 07

| Fichier | Modification |
|---|---|
| `ms-reservation/pom.xml` | `spring-boot-starter-amqp` |
| `application.properties` | `spring.rabbitmq.host/port/username/password` (localhost, 5672, guest, guest) |
| `config/RabbitMQConfig.java` | Déclare les files durables `terrainQueue` (écoutée) et `reservationQueue` (publiée) |
| `messaging/ReservationProducer.java` | `RabbitTemplate.convertAndSend("reservationQueue", message)` |
| `messaging/TerrainConsumer.java` | `@RabbitListener(queues = "terrainQueue")` → affiche le message dans la console |
| `service/ReservationService.java` | Appel du producteur dans `create()` après la sauvegarde en base |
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

Ordre : RabbitMQ → `eureka-server` → `ms-reservation` (sa base démarrée).

**Producteur :** `POST http://localhost:8082/api/reservations` (avec un jeton, comme à l'atelier 05).
Console de `ms-reservation` : `Notification envoyée à RabbitMQ : Nouvelle réservation KB-20270215-3F2A : Terrain 1 le 2027-02-15 à 20:00, acompte à payer : 24.000 TND (joueur joueur1)`.
Dans la console RabbitMQ (*Queues and Streams*), la file **`reservationQueue`** contient le message (*Ready* = 1)
tant que `ms-paiement` n'est pas démarré ; dès qu'il démarre, il l'affiche et le compteur revient à 0.

**Consommateur :** quand `ms-complexe` publie dans `terrainQueue`, la console de `ms-reservation` affiche :
```
===========================
 NOUVELLE NOTIFICATION (ms-complexe)
===========================
<le message>
===========================
```
Pour tester seul : console RabbitMQ → *Queues and Streams* → **terrainQueue** → *Publish message* → saisir un texte → *Publish message*.

**Test de la communication asynchrone :** arrêter `ms-reservation`, publier un message dans `terrainQueue` (*Ready* = 1),
redémarrer `ms-reservation` : le message est affiché et *Ready* repasse à 0. Le message n'est pas perdu pendant l'arrêt.

Avec Docker : `mvn clean install -DskipTests` dans les 3 projets, puis `docker compose up --build`.

## Captures à faire (rendu)

- Console de `ms-reservation` : « Notification envoyée à RabbitMQ » (producteur) et « NOUVELLE NOTIFICATION » (consommateur).
- Console RabbitMQ : la file avec 1 consommateur, puis un message *Ready* pendant l'arrêt du consommateur.

## Pousser cet atelier sur GitHub

Depuis la racine du dépôt, **avec ton propre compte Git** :
```bash
git pull --rebase
git add Fares/08-rabbitmq
git commit -m "feat(ms-reservation): atelier 08 - communication asynchrone RabbitMQ"
git push
```
