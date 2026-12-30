# Atelier 07 : Application multi-conteneurs (docker-compose)

**Membre :** Cyrine Ben Razzek  
**Microservice :** `ms-complexe` (port 8081)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif (atelier « Application multi-conteneurs »)

- Écrire le **docker-compose.yml** : build des images, ordre de démarrage, variables d'environnement.
- Lancer toute l'application en une commande : Eureka, Gateway, `ms-complexe`, sa base, Keycloak.
- Exporter / importer le **realm** Keycloak.
- Pousser les images sur Docker Hub et lancer l'ensemble sur **KillerCoda**.

## Ce qui a changé depuis l'atelier 06

| Fichier | Contenu |
|---|---|
| `docker-compose.yml` | 5 services : `eureka-server`, `ms-complexe`, `mysql-complexe`, `api-gateway`, `keycloak` |
| `docker-compose.hub.yml` | Même fichier **sans les lignes `build`** (pour KillerCoda) |
| `.env` | `DOCKERHUB_USER=<username-dockerhub>` : nom des images `<username-dockerhub>/korabook-...:1.0` |

Points importants du fichier :
- **`build`** : dossier qui contient le Dockerfile ; **`image`** : nom de l'image produite ; **`depends_on`** : ordre de démarrage.
- `localhost` n'existe pas entre conteneurs : on utilise le **nom du service**
  (`EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka-server:8761/eureka`, URL de la base…).
  Spring Boot lit ces variables d'environnement à la place des valeurs de `application.properties`.
- Keycloak : le jeton est demandé depuis le PC (`localhost:8180`) → `ISSUER_URI=http://localhost:8180/...` ;
  les clés publiques sont lues dans le réseau Docker → `JWK_SET_URI=http://keycloak:8180/...`.

## Lancer

```bash
# 1. Générer les .jar (dans chaque projet)
cd eureka-server && mvn clean install -DskipTests && cd ..
cd api-gateway   && mvn clean install -DskipTests && cd ..
cd ms-complexe          && mvn clean install -DskipTests && cd ..

# 2. Construire les images et démarrer tous les conteneurs
docker compose up --build
```
Vérifier : http://localhost:8761 (EUREKA : GATEWAY et MS-COMPLEXE), http://localhost:8180 (Keycloak),
puis `GET http://localhost:8080/api/complexes` avec un jeton (Postman, comme à l'atelier 05) → 200.

## Realm Keycloak : export et import

Le conteneur Keycloak **importe automatiquement** `keycloak/korabook-realm.json` (`--import-realm`).

Méthode de l'atelier pour exporter **son propre** realm depuis un Keycloak local (arrêté) :
```bash
cd <dossier keycloak>\bin
kc.bat export --realm korabook --file korabook-realm.json
```
Puis dans le Keycloak de Docker (http://localhost:8180, admin / admin) : *Create realm* → *Browse* → le fichier `.json` → *Create*.
(Ou copier le fichier dans le dossier `keycloak/` avant `docker compose up`.)

## Docker Hub et KillerCoda

```bash
docker login
docker compose build
docker compose push
```
Sur https://killercoda.com → *Playgrounds* → *Ubuntu* :
```bash
mkdir keycloak && cat > keycloak/korabook-realm.json    # coller le realm, puis Ctrl+D
echo "DOCKERHUB_USER=<username-dockerhub>" > .env
cat > docker-compose.yml                                # coller docker-compose.hub.yml, puis Ctrl+D
docker compose up -d
docker ps
```
*Traffic / Ports* → port `8761` → le dashboard Eureka doit montrer les services démarrés dans le cloud.

> Remplacer `<username-dockerhub>` dans `.env` par **ton** nom d'utilisateur Docker Hub.

## Captures à faire (rendu)

- `docker compose up` : tous les conteneurs créés (terminal + Docker Desktop).
- Dashboard Eureka (local) avec GATEWAY et MS-COMPLEXE.
- Le realm importé dans le Keycloak de Docker.
- Les images sur Docker Hub, puis `docker ps` et Eureka sur KillerCoda.

## Pousser cet atelier sur GitHub

Depuis la racine du dépôt, **avec ton propre compte Git** :
```bash
git pull --rebase
git add Cyrine/07-docker-compose
git commit -m "feat(ms-complexe): atelier 07 - docker-compose multi-conteneurs"
git push
```
