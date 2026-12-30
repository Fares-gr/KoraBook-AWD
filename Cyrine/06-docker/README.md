# Atelier 06 : Dockerisation d'un microservice

**Membre :** Cyrine Ben Razzek  
**Microservice :** `ms-complexe` (port 8081)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif (atelier « Micro Service avec Docker »)

- Écrire le **Dockerfile** de `ms-complexe` (et de `eureka-server`, `api-gateway`).
- Générer le `.jar`, construire l'image, lancer un conteneur en local.
- **Taguer** et **pousser** l'image sur Docker Hub, puis la tester sur **KillerCoda**.

## Ce qui a changé depuis l'atelier 05

| Fichier | Contenu |
|---|---|
| `ms-complexe/Dockerfile` | `FROM eclipse-temurin:17-jre`, `EXPOSE 8081`, `ADD target/ms-complexe-0.0.1-SNAPSHOT.jar app.jar`, `ENTRYPOINT` |
| `eureka-server/Dockerfile`, `api-gateway/Dockerfile` | Même principe (ports 8761 et 8080) |
| `*/.dockerignore` | Seul le `.jar` est envoyé au moteur Docker |

```dockerfile
FROM eclipse-temurin:17-jre
EXPOSE 8081
ADD target/ms-complexe-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## Partie I : Docker en local

1. **Générer le .jar** (Maven *clean* puis *install*, ou en ligne de commande) :
   ```bash
   cd ms-complexe
   mvn clean install
   ```
2. **Construire l'image** (dans le dossier qui contient le Dockerfile) :
   ```bash
   docker build -t korabook-complexe .
   ```
   ou IntelliJ : *Run → Edit Configurations → + → Docker → Dockerfile*, image `korabook-complexe`, décocher *Run built image*.
3. **Lancer un conteneur** (port 9081 sur le PC → 8081 dans le conteneur) :
   ```bash
   docker run -p 9081:8081 -e SPRING_PROFILES_ACTIVE=h2 -e EUREKA_CLIENT_ENABLED=false --name complexeContainer korabook-complexe
   ```
4. Tester : http://localhost:9081/actuator/health et http://localhost:9081/actuator/info → `UP`.
   `GET http://localhost:9081/api/complexes` renvoie **401** : normal, l'API est sécurisée depuis l'atelier 05
   (avec un jeton Keycloak, on obtient 200).

## Partie II : Docker Hub et KillerCoda

1. Se connecter : Docker Desktop → *Sign in*, ou `docker login`.
2. **Taguer** puis **pousser** :
   ```bash
   docker tag korabook-complexe <username-dockerhub>/korabook-complexe:1.0
   docker push <username-dockerhub>/korabook-complexe:1.0
   ```
3. Vérifier l'image sur https://hub.docker.com.
4. **KillerCoda** : https://killercoda.com → *Playgrounds* → *Ubuntu* :
   ```bash
   docker pull <username-dockerhub>/korabook-complexe:1.0
   docker images
   docker run -d -p 8081:8081 -e SPRING_PROFILES_ACTIVE=h2 -e EUREKA_CLIENT_ENABLED=false --name complexe1 <username-dockerhub>/korabook-complexe:1.0
   docker ps
   curl http://localhost:8081/actuator/health
   ```
   Puis menu en haut à droite → *Traffic / Ports* → *Custom port* `8081` → *Access*, et ajouter `/actuator/info` à l'adresse.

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
git add Cyrine/06-docker
git commit -m "feat(ms-complexe): atelier 06 - dockerisation et Docker Hub"
git push
```
