# Atelier 08 : Communication asynchrone avec RabbitMQ

**Membre :** Wissal Saidi  
**Microservice :** `ms-paiement` (port 8083)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif (atelier « Communication asynchrone avec RabbitMQ »)

`ms-paiement` **publie** un message texte quand un événement métier se produit, et **consomme** les messages d'un autre
microservice, sans appel REST direct entre les deux.

| Rôle | File | Quand ? | Consommé par |
|---|---|---|---|
| Producteur (`messaging/PaiementProducer`) | `paiementQueue` | à chaque paiement réussi (`POST /api/paiements`) | `ms-joueur` (Khaled) |
| Consommateur (`messaging/ReservationConsumer`) | `reservationQueue` | publié par `ms-reservation` | `ms-paiement` (affiche une notification) |

Les quatre services de l'équipe forment une chaîne :
`ms-complexe` → **terrainQueue** → `ms-reservation` → **reservationQueue** → `ms-paiement` → **paiementQueue** → `ms-joueur` → **annonceQueue** → `ms-complexe`.

## Ce qui a changé depuis l'atelier 07

| Fichier | Modification |
|---|---|
| `ms-paiement/pom.xml` | `spring-boot-starter-amqp` |
| `application.properties` | `spring.rabbitmq.host/port/username/password` (localhost, 5672, guest, guest) |
| `config/RabbitMQConfig.java` | Déclare les files durables `reservationQueue` (écoutée) et `paiementQueue` (publiée) |
| `messaging/PaiementProducer.java` | `RabbitTemplate.convertAndSend("paiementQueue", message)` |
| `messaging/ReservationConsumer.java` | `@RabbitListener(queues = "reservationQueue")` → affiche le message dans la console |
| `service/PaiementService.java` | Appel du producteur dans `payer()` après la sauvegarde en base |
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

Ordre : RabbitMQ → `eureka-server` → `ms-paiement` (sa base démarrée).

**Producteur :** `POST http://localhost:8083/api/paiements` avec `{"reservationId": 5, "joueurId": "joueur1", "montant": 24, "methode": "CARTE_BANCAIRE"}`.
Console de `ms-paiement` : `Notification envoyée à RabbitMQ : Paiement réussi : 24 TND pour la réservation 5 (joueur joueur1), transaction TX-7C1E90AB`.
Dans la console RabbitMQ (*Queues and Streams*), la file **`paiementQueue`** contient le message (*Ready* = 1)
tant que `ms-joueur` n'est pas démarré ; dès qu'il démarre, il l'affiche et le compteur revient à 0.

**Consommateur :** quand `ms-reservation` publie dans `reservationQueue`, la console de `ms-paiement` affiche :
```
===========================
 NOUVELLE NOTIFICATION (ms-reservation)
===========================
<le message>
===========================
```
Pour tester seul : console RabbitMQ → *Queues and Streams* → **reservationQueue** → *Publish message* → saisir un texte → *Publish message*.

**Test de la communication asynchrone :** arrêter `ms-paiement`, publier un message dans `reservationQueue` (*Ready* = 1),
redémarrer `ms-paiement` : le message est affiché et *Ready* repasse à 0. Le message n'est pas perdu pendant l'arrêt.

Avec Docker : `mvn clean install -DskipTests` dans les 3 projets, puis `docker compose up --build`.

## Captures à faire (rendu)

- Console de `ms-paiement` : « Notification envoyée à RabbitMQ » (producteur) et « NOUVELLE NOTIFICATION » (consommateur).
- Console RabbitMQ : la file avec 1 consommateur, puis un message *Ready* pendant l'arrêt du consommateur.

## Pousser cet atelier sur GitHub

Depuis la racine du dépôt, **avec ton propre compte Git** :
```bash
git pull --rebase
git add Wissal/08-rabbitmq
git commit -m "feat(ms-paiement): atelier 08 - communication asynchrone RabbitMQ"
git push
```
