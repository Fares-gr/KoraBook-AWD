# Atelier 08 : Communication asynchrone avec RabbitMQ

**Membre :** Khaled Khamessi  
**Microservice :** `ms-joueur` (port 8084)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif (atelier « Communication asynchrone avec RabbitMQ »)

`ms-joueur` **publie** un message texte quand un événement métier se produit, et **consomme** les messages d'un autre
microservice, sans appel REST direct entre les deux.

| Rôle | File | Quand ? | Consommé par |
|---|---|---|---|
| Producteur (`messaging/AnnonceProducer`) | `annonceQueue` | à chaque nouvelle annonce (`POST /api/annonces`) | `ms-complexe` (Cyrine) |
| Consommateur (`messaging/PaiementConsumer`) | `paiementQueue` | publié par `ms-paiement` | `ms-joueur` (affiche une notification) |

Les quatre services de l'équipe forment une chaîne :
`ms-complexe` → **terrainQueue** → `ms-reservation` → **reservationQueue** → `ms-paiement` → **paiementQueue** → `ms-joueur` → **annonceQueue** → `ms-complexe`.

## Ce qui a changé depuis l'atelier 07

| Fichier | Modification |
|---|---|
| `ms-joueur/pom.xml` | `spring-boot-starter-amqp` |
| `application.properties` | `spring.rabbitmq.host/port/username/password` (localhost, 5672, guest, guest) |
| `config/RabbitMQConfig.java` | Déclare les files durables `paiementQueue` (écoutée) et `annonceQueue` (publiée) |
| `messaging/AnnonceProducer.java` | `RabbitTemplate.convertAndSend("annonceQueue", message)` |
| `messaging/PaiementConsumer.java` | `@RabbitListener(queues = "paiementQueue")` → affiche le message dans la console |
| `service/AnnonceService.java` | Appel du producteur dans `create()` après la sauvegarde en base |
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

Ordre : RabbitMQ → `eureka-server` → `ms-joueur` (sa base démarrée).

**Producteur :** `POST http://localhost:8084/api/annonces` (exemple dans l'atelier 01).
Console de `ms-joueur` : `Notification envoyée à RabbitMQ : Nouvelle annonce : il manque 2 joueur(s) de FOOT5 au Foot 5 - A (Ariana) le 2027-02-15 à 20:00`.
Dans la console RabbitMQ (*Queues and Streams*), la file **`annonceQueue`** contient le message (*Ready* = 1)
tant que `ms-complexe` n'est pas démarré ; dès qu'il démarre, il l'affiche et le compteur revient à 0.

**Consommateur :** quand `ms-paiement` publie dans `paiementQueue`, la console de `ms-joueur` affiche :
```
===========================
 NOUVELLE NOTIFICATION (ms-paiement)
===========================
<le message>
===========================
```
Pour tester seul : console RabbitMQ → *Queues and Streams* → **paiementQueue** → *Publish message* → saisir un texte → *Publish message*.

**Test de la communication asynchrone :** arrêter `ms-joueur`, publier un message dans `paiementQueue` (*Ready* = 1),
redémarrer `ms-joueur` : le message est affiché et *Ready* repasse à 0. Le message n'est pas perdu pendant l'arrêt.

Avec Docker : `mvn clean install -DskipTests` dans les 3 projets, puis `docker compose up --build`.

## Captures à faire (rendu)

- Console de `ms-joueur` : « Notification envoyée à RabbitMQ » (producteur) et « NOUVELLE NOTIFICATION » (consommateur).
- Console RabbitMQ : la file avec 1 consommateur, puis un message *Ready* pendant l'arrêt du consommateur.

## Pousser cet atelier sur GitHub

Depuis la racine du dépôt, **avec ton propre compte Git** :
```bash
git pull --rebase
git add Khaled/08-rabbitmq
git commit -m "feat(ms-joueur): atelier 08 - communication asynchrone RabbitMQ"
git push
```
