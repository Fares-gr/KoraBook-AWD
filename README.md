# KoraBook : mini-projet AWD (Applications Web Distribuées)

> Plateforme de réservation de terrains de sport en Tunisie, en architecture microservices.
> ESPRIT, 4ᵉ année, 2026-2027. Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17, Node.js, Keycloak, RabbitMQ, Docker.

## Équipe

| Membre | Microservice | Base |
|---|---|---|
| Fares Gargouri | `ms-reservation` (port 8082) | PostgreSQL |
| Cyrine Ben Razzek | `ms-complexe` (port 8081) | MySQL |
| Wissal Saidi | `ms-paiement` (port 8083) | PostgreSQL |
| Khaled Khamessi | `ms-joueur` (port 8084) | MongoDB |
| Toute l'équipe | `ms-notification` (port 8085, Node.js, microservice 5) | MongoDB |

## Organisation du dépôt

```
KoraBook-AWD/
├── Projet-Final/          le projet complet et intégré (Backend, Frontend, Documentation, docker-compose)
├── Fares/                 travail de Fares, un dossier par atelier
│   ├── 01-api-rest/
│   ├── 02-eureka/
│   ├── 03-actuator/
│   ├── 04-api-gateway/
│   ├── 05-keycloak/
│   ├── 06-docker/
│   ├── 07-docker-compose/
│   └── 08-rabbitmq/
├── Cyrine/                même structure
├── Wissal/                même structure
├── Khaled/                même structure
└── Equipe/                parties « travail en équipe » (ms-notification Node.js)
```

Chaque dossier d'atelier contient l'**état complet et exécutable** du microservice du membre après cet atelier
(avec `eureka-server`, `api-gateway`, Keycloak, docker-compose… selon l'atelier), et un `README.md` :
objectif, fichiers modifiés, commandes, tests, réponses aux questions et captures à faire.

| Atelier | Chapitre | Notions |
|---|---|---|
| 01-api-rest | Ch. 2 et 3 | API REST, codes HTTP, validation, erreurs, une base par service |
| 02-eureka | Ch. 4 | Serveur Eureka, client Eureka, plusieurs instances |
| 03-actuator | Ch. 4 (partie 2) | health, info, metrics, loggers, HealthIndicator, santé dans Eureka |
| 04-api-gateway | Ch. 5 | Routage statique / dynamique, load balancing, Swagger, Postman, circuit breaker |
| 05-keycloak | Sécurité | OAuth2, JWT, rôles, microservice et Gateway sécurisés |
| 06-docker | Dockerisation | Dockerfile, image, conteneur, Docker Hub, KillerCoda |
| 07-docker-compose | Dockerisation | Application multi-conteneurs, realm Keycloak, KillerCoda |
| 08-rabbitmq | Communication asynchrone | Producteur, consommateur, file durable |

## Comment pousser son travail (un commit par atelier)

Une personne crée le dépôt **public** sur GitHub et y pousse la structure de départ (ce README, `.gitignore`,
`Projet-Final/`). Ensuite **chaque membre** clone le dépôt et pousse **ses propres** dossiers, atelier par atelier,
avec **son** compte GitHub :

```bash
git clone https://github.com/<compte>/KoraBook-AWD.git
cd KoraBook-AWD
git config user.name  "Prénom Nom"
git config user.email "prenom.nom@esprit.tn"

# Atelier 01
git pull --rebase
git add Fares/01-api-rest
git commit -m "feat(ms-reservation): atelier 01 - API REST"
git push

# Atelier 02
git pull --rebase
git add Fares/02-eureka
git commit -m "feat(ms-reservation): atelier 02 - Eureka server et client"
git push
# ... et ainsi de suite jusqu'à 08-rabbitmq
```

> Le message de commit exact de chaque atelier est donné à la fin de son README.
> Toujours `git pull --rebase` avant `git push` : les quatre membres poussent dans le même dépôt.

Avant de pousser un atelier : l'ouvrir dans IntelliJ, le lancer une fois, faire les captures demandées et les
ajouter dans un dossier `captures/` de l'atelier (référencées dans son README).

## Prérequis sur chaque PC

JDK 17, Maven (ou celui d'IntelliJ), Node.js 20+, Docker Desktop, Postman, et selon le microservice :
XAMPP (MySQL), PostgreSQL ou MongoDB. Sans base installée, les services JPA démarrent avec le profil `h2`.
