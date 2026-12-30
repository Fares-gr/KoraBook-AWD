# Atelier 02 : Eureka Server

**Membre :** Wissal Saidi  
**Microservice :** `ms-paiement` (port 8083)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif (atelier « Implémentation Eureka server »)

- Créer le serveur de découverte **Eureka** (`eureka-server`, port 8761).
- Enregistrer `ms-paiement` comme **client Eureka**.
- Lancer **deux instances** de `ms-paiement` et les voir dans le dashboard.

## Ce qui a changé depuis l'atelier 01

| Fichier | Modification |
|---|---|
| `eureka-server/` | Nouveau projet : dépendance `spring-cloud-starter-netflix-eureka-server`, `@EnableEurekaServer` |
| `eureka-server/.../application.properties` | `server.port=8761`, `register-with-eureka=false`, `fetch-registry=false` |
| `ms-paiement/pom.xml` | `spring-cloud-starter-netflix-eureka-client` + BOM Spring Cloud `2025.1.6` |
| `ms-paiement/...Application.java` | `@EnableDiscoveryClient` |
| `ms-paiement/.../application.properties` | `eureka.client.service-url.defaultZone=http://localhost:8761/eureka` |

> Spring Boot 4.1.1 est compatible avec le train Spring Cloud **2025.1.6** (et non 2025.0.x, prévu pour Boot 3.5).

## Base de données

**PostgreSQL** sur le port 5433, base `paiement_db`, utilisateur `korabook` / `korabook`.
Le plus simple avec Docker Desktop :
```bash
docker run -d --name postgres-paiement -e POSTGRES_DB=paiement_db -e POSTGRES_USER=korabook -e POSTGRES_PASSWORD=korabook -p 5433:5432 postgres:17
```
(ou PostgreSQL installé avec pgAdmin : créer la base `paiement_db` et l'utilisateur `korabook`).

> **Sans base installée ?** Lancer avec le profil `h2` (base en mémoire) :
> IntelliJ → *Edit Configurations* → *Active profiles* = `h2`, ou
> `mvn spring-boot:run -Dspring-boot.run.profiles=h2`

## Lancer (dans cet ordre)

1. `eureka-server` (classe `EurekaServerApplication`), puis ouvrir http://localhost:8761 : *No instances available*.
2. `ms-paiement` (port 8083).
3. Une **deuxième instance** de `ms-paiement` sur le port 8093 :
   - IntelliJ : *Run → Edit Configurations* → dupliquer la configuration (*Copy Configuration*) →
     *Modify options → Add VM options* : `-Dserver.port=8093`
   - ou : `mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8093`

Résultat attendu dans http://localhost:8761 : l'application **MS-PAIEMENT** avec **2 instances** (ports 8083 et 8093).

> Avec le profil `h2`, chaque instance a sa propre base en mémoire (données différentes).

## Partie 3 (travail en équipe) : clients Node.js

Le microservice Node.js de l'équipe (`ms-notification`) s'enregistre dans le même Eureka :
voir le dossier `Equipe/02-eureka` à la racine du dépôt.

## Captures à faire (rendu)

- Dashboard Eureka avec `MS-PAIEMENT` (2 instances).
- Dashboard Eureka avec tous les services de l'équipe en même temps (après avoir lancé ceux des autres membres).

## Pousser cet atelier sur GitHub

Depuis la racine du dépôt, **avec ton propre compte Git** :
```bash
git pull --rebase
git add Wissal/02-eureka
git commit -m "feat(ms-paiement): atelier 02 - Eureka server et client"
git push
```
