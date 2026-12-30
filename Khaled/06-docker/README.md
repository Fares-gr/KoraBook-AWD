# Atelier 06 : Dockerisation d'un microservice

**Membre :** Khaled Khamessi  
**Microservice :** `ms-joueur` (port 8084)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif (atelier « Micro Service avec Docker »)

- Écrire le **Dockerfile** de `ms-joueur` (et de `eureka-server`, `api-gateway`).
- Générer le `.jar`, construire l'image, lancer un conteneur en local.
- **Taguer** et **pousser** l'image sur Docker Hub, puis la tester sur **KillerCoda**.

## Ce qui a changé depuis l'atelier 05

| Fichier | Contenu |
|---|---|
| `ms-joueur/Dockerfile` | `FROM eclipse-temurin:17-jre`, `EXPOSE 8084`, `ADD target/ms-joueur-0.0.1-SNAPSHOT.jar app.jar`, `ENTRYPOINT` |
| `eureka-server/Dockerfile`, `api-gateway/Dockerfile` | Même principe (ports 8761 et 8080) |
| `*/.dockerignore` | Seul le `.jar` est envoyé au moteur Docker |

```dockerfile
FROM eclipse-temurin:17-jre
EXPOSE 8084
ADD target/ms-joueur-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## Partie I : Docker en local

1. **Générer le .jar** (Maven *clean* puis *install*, ou en ligne de commande) :
   ```bash
   cd ms-joueur
   mvn clean install
   ```
2. **Construire l'image** (dans le dossier qui contient le Dockerfile) :
   ```bash
   docker build -t korabook-joueur .
   ```
   ou IntelliJ : *Run → Edit Configurations → + → Docker → Dockerfile*, image `korabook-joueur`, décocher *Run built image*.
3. **Lancer un conteneur** (port 9084 sur le PC → 8084 dans le conteneur) :
   ```bash
   docker run -p 9084:8084 -e EUREKA_CLIENT_ENABLED=false -e SPRING_MONGODB_URI=mongodb://host.docker.internal:27017/joueur_db --name joueurContainer korabook-joueur
   ```
4. Tester : http://localhost:9084/actuator/health et http://localhost:9084/actuator/info → `UP`.
   `GET http://localhost:9084/api/joueurs` renvoie **401** : normal, l'API est sécurisée depuis l'atelier 05
   (avec un jeton Keycloak, on obtient 200).

## Partie II : Docker Hub et KillerCoda

1. Se connecter : Docker Desktop → *Sign in*, ou `docker login`.
2. **Taguer** puis **pousser** :
   ```bash
   docker tag korabook-joueur <username-dockerhub>/korabook-joueur:1.0
   docker push <username-dockerhub>/korabook-joueur:1.0
   ```
3. Vérifier l'image sur https://hub.docker.com.
4. **KillerCoda** : https://killercoda.com → *Playgrounds* → *Ubuntu* :
   ```bash
   docker pull <username-dockerhub>/korabook-joueur:1.0
   docker images
   docker run -d -p 8084:8084 -e EUREKA_CLIENT_ENABLED=false --name joueur1 <username-dockerhub>/korabook-joueur:1.0
   docker ps
   curl http://localhost:8084/actuator/health
   ```
   Puis menu en haut à droite → *Traffic / Ports* → *Custom port* `8084` → *Access*, et ajouter `/actuator/info` à l'adresse.

   > Sur KillerCoda, lancer d'abord MongoDB dans le même réseau : `docker network create kb && docker run -d --network kb --name mongo-joueur mongo:8`, puis ajouter `--network kb -e SPRING_MONGODB_URI=mongodb://mongo-joueur:27017/joueur_db` à la commande `docker run`.

> Remplacer `<username-dockerhub>` par **ton** nom d'utilisateur Docker Hub.

## Captures à faire (rendu)

- `docker build` réussi et l'image dans Docker Desktop (*Images → Local*).
- Le conteneur en cours d'exécution et `/actuator/health` → UP.
- L'image sur Docker Hub.
- Le terminal KillerCoda (`docker ps`, `curl`) et la page ouverte via *Traffic / Ports*.

## Pousser cet atelier sur GitHub

Depuis la racine du dépôt, **avec ton propre compte Git** :
```bash
git pull --rebase
git add Khaled/06-docker
git commit -m "feat(ms-joueur): atelier 06 - dockerisation et Docker Hub"
git push
```
