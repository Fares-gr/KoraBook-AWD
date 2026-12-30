# Atelier 02 : Eureka Server

**Membre :** Khaled Khamessi  
**Microservice :** `ms-joueur` (port 8084)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif (atelier « Implémentation Eureka server »)

- Créer le serveur de découverte **Eureka** (`eureka-server`, port 8761).
- Enregistrer `ms-joueur` comme **client Eureka**.
- Lancer **deux instances** de `ms-joueur` et les voir dans le dashboard.

## Ce qui a changé depuis l'atelier 01

| Fichier | Modification |
|---|---|
| `eureka-server/` | Nouveau projet : dépendance `spring-cloud-starter-netflix-eureka-server`, `@EnableEurekaServer` |
| `eureka-server/.../application.properties` | `server.port=8761`, `register-with-eureka=false`, `fetch-registry=false` |
| `ms-joueur/pom.xml` | `spring-cloud-starter-netflix-eureka-client` + BOM Spring Cloud `2025.1.6` |
| `ms-joueur/...Application.java` | `@EnableDiscoveryClient` |
| `ms-joueur/.../application.properties` | `eureka.client.service-url.defaultZone=http://localhost:8761/eureka` |

> Spring Boot 4.1.1 est compatible avec le train Spring Cloud **2025.1.6** (et non 2025.0.x, prévu pour Boot 3.5).

## Base de données

**MongoDB** sur le port 27017 (MongoDB Community Server + Compass, ou Docker) :
```bash
docker run -d --name mongo-joueur -p 27017:27017 mongo:8
```
La base `joueur_db` et ses collections sont créées automatiquement.

## Lancer (dans cet ordre)

1. `eureka-server` (classe `EurekaServerApplication`), puis ouvrir http://localhost:8761 : *No instances available*.
2. `ms-joueur` (port 8084).
3. Une **deuxième instance** de `ms-joueur` sur le port 8094 :
   - IntelliJ : *Run → Edit Configurations* → dupliquer la configuration (*Copy Configuration*) →
     *Modify options → Add VM options* : `-Dserver.port=8094`
   - ou : `mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8094`

Résultat attendu dans http://localhost:8761 : l'application **MS-JOUEUR** avec **2 instances** (ports 8084 et 8094).

## Partie 3 (travail en équipe) : clients Node.js

Le microservice Node.js de l'équipe (`ms-notification`) s'enregistre dans le même Eureka :
voir le dossier `Equipe/02-eureka` à la racine du dépôt.

## Captures à faire (rendu)

- Dashboard Eureka avec `MS-JOUEUR` (2 instances).
- Dashboard Eureka avec tous les services de l'équipe en même temps (après avoir lancé ceux des autres membres).

## Pousser cet atelier sur GitHub

Depuis la racine du dépôt, **avec ton propre compte Git** :
```bash
git pull --rebase
git add Khaled/02-eureka
git commit -m "feat(ms-joueur): atelier 02 - Eureka server et client"
git push
```
