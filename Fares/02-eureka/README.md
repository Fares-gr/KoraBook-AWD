# Atelier 02 : Eureka Server

**Membre :** Fares Gargouri  
**Microservice :** `ms-reservation` (port 8082)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif (atelier « Implémentation Eureka server »)

- Créer le serveur de découverte **Eureka** (`eureka-server`, port 8761).
- Enregistrer `ms-reservation` comme **client Eureka**.
- Lancer **deux instances** de `ms-reservation` et les voir dans le dashboard.

## Ce qui a changé depuis l'atelier 01

| Fichier | Modification |
|---|---|
| `eureka-server/` | Nouveau projet : dépendance `spring-cloud-starter-netflix-eureka-server`, `@EnableEurekaServer` |
| `eureka-server/.../application.properties` | `server.port=8761`, `register-with-eureka=false`, `fetch-registry=false` |
| `ms-reservation/pom.xml` | `spring-cloud-starter-netflix-eureka-client` + BOM Spring Cloud `2025.1.6` |
| `ms-reservation/...Application.java` | `@EnableDiscoveryClient` |
| `ms-reservation/.../application.properties` | `eureka.client.service-url.defaultZone=http://localhost:8761/eureka` |

> Spring Boot 4.1.1 est compatible avec le train Spring Cloud **2025.1.6** (et non 2025.0.x, prévu pour Boot 3.5).

## Base de données

**PostgreSQL** sur le port 5432, base `reservation_db`, utilisateur `korabook` / `korabook`.
Le plus simple avec Docker Desktop :
```bash
docker run -d --name postgres-reservation -e POSTGRES_DB=reservation_db -e POSTGRES_USER=korabook -e POSTGRES_PASSWORD=korabook -p 5432:5432 postgres:17
```
(ou PostgreSQL installé avec pgAdmin : créer la base `reservation_db` et l'utilisateur `korabook`).

> **Sans base installée ?** Lancer avec le profil `h2` (base en mémoire) :
> IntelliJ → *Edit Configurations* → *Active profiles* = `h2`, ou
> `mvn spring-boot:run -Dspring-boot.run.profiles=h2`

## Lancer (dans cet ordre)

1. `eureka-server` (classe `EurekaServerApplication`), puis ouvrir http://localhost:8761 : *No instances available*.
2. `ms-reservation` (port 8082).
3. Une **deuxième instance** de `ms-reservation` sur le port 8092 :
   - IntelliJ : *Run → Edit Configurations* → dupliquer la configuration (*Copy Configuration*) →
     *Modify options → Add VM options* : `-Dserver.port=8092`
   - ou : `mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8092`

Résultat attendu dans http://localhost:8761 : l'application **MS-RESERVATION** avec **2 instances** (ports 8082 et 8092).

> Avec le profil `h2`, chaque instance a sa propre base en mémoire (données différentes).

## Partie 3 (travail en équipe) : clients Node.js

Le microservice Node.js de l'équipe (`ms-notification`) s'enregistre dans le même Eureka :
voir le dossier `Equipe/02-eureka` à la racine du dépôt.

## Captures à faire (rendu)

- Dashboard Eureka avec `MS-RESERVATION` (2 instances).
- Dashboard Eureka avec tous les services de l'équipe en même temps (après avoir lancé ceux des autres membres).

## Pousser cet atelier sur GitHub

Depuis la racine du dépôt, **avec ton propre compte Git** :
```bash
git pull --rebase
git add Fares/02-eureka
git commit -m "feat(ms-reservation): atelier 02 - Eureka server et client"
git push
```
