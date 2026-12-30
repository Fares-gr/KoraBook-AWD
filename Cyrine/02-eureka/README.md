# Atelier 02 : Eureka Server

**Membre :** Cyrine Ben Razzek  
**Microservice :** `ms-complexe` (port 8081)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif (atelier « Implémentation Eureka server »)

- Créer le serveur de découverte **Eureka** (`eureka-server`, port 8761).
- Enregistrer `ms-complexe` comme **client Eureka**.
- Lancer **deux instances** de `ms-complexe` et les voir dans le dashboard.

## Ce qui a changé depuis l'atelier 01

| Fichier | Modification |
|---|---|
| `eureka-server/` | Nouveau projet : dépendance `spring-cloud-starter-netflix-eureka-server`, `@EnableEurekaServer` |
| `eureka-server/.../application.properties` | `server.port=8761`, `register-with-eureka=false`, `fetch-registry=false` |
| `ms-complexe/pom.xml` | `spring-cloud-starter-netflix-eureka-client` + BOM Spring Cloud `2025.1.6` |
| `ms-complexe/...Application.java` | `@EnableDiscoveryClient` |
| `ms-complexe/.../application.properties` | `eureka.client.service-url.defaultZone=http://localhost:8761/eureka` |

> Spring Boot 4.1.1 est compatible avec le train Spring Cloud **2025.1.6** (et non 2025.0.x, prévu pour Boot 3.5).

## Base de données

**MySQL** (XAMPP ou WAMP) sur le port 3306, utilisateur `root` sans mot de passe.
La base `complexe_db` est créée automatiquement au premier démarrage (`createDatabaseIfNotExist=true`).

> **Sans base installée ?** Lancer avec le profil `h2` (base en mémoire) :
> IntelliJ → *Edit Configurations* → *Active profiles* = `h2`, ou
> `mvn spring-boot:run -Dspring-boot.run.profiles=h2`

## Lancer (dans cet ordre)

1. `eureka-server` (classe `EurekaServerApplication`), puis ouvrir http://localhost:8761 : *No instances available*.
2. `ms-complexe` (port 8081).
3. Une **deuxième instance** de `ms-complexe` sur le port 8091 :
   - IntelliJ : *Run → Edit Configurations* → dupliquer la configuration (*Copy Configuration*) →
     *Modify options → Add VM options* : `-Dserver.port=8091`
   - ou : `mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8091`

Résultat attendu dans http://localhost:8761 : l'application **MS-COMPLEXE** avec **2 instances** (ports 8081 et 8091).

> Avec le profil `h2`, chaque instance a sa propre base en mémoire (données différentes).

## Partie 3 (travail en équipe) : clients Node.js

Le microservice Node.js de l'équipe (`ms-notification`) s'enregistre dans le même Eureka :
voir le dossier `Equipe/02-eureka` à la racine du dépôt.

## Captures à faire (rendu)

- Dashboard Eureka avec `MS-COMPLEXE` (2 instances).
- Dashboard Eureka avec tous les services de l'équipe en même temps (après avoir lancé ceux des autres membres).

## Pousser cet atelier sur GitHub

Depuis la racine du dépôt, **avec ton propre compte Git** :
```bash
git pull --rebase
git add Cyrine/02-eureka
git commit -m "feat(ms-complexe): atelier 02 - Eureka server et client"
git push
```
