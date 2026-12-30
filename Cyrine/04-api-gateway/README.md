# Atelier 04 : API Gateway

**Membre :** Cyrine Ben Razzek  
**Microservice :** `ms-complexe` (port 8081)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif (atelier n°6 « Implémentation API Gateway »)

- Créer une **API Gateway** (Spring Cloud Gateway, port **8080**), point d'entrée unique.
- Configuration **statique** et **dynamique** (Eureka, `lb://`), avec les deux méthodes (classe Java / fichier properties).
- Observer le **load balancing** et tester l'algorithme **Random**.
- Documenter l'API avec **OpenAPI / Swagger** et agréger la doc dans la Gateway ; tester avec **Postman**.
- Bonus : **circuit breaker** avec réponse de repli.

## Ce qui a changé depuis l'atelier 03

| Fichier | Modification |
|---|---|
| `api-gateway/` | Nouveau projet : `spring-cloud-starter-gateway-server-webflux` + client Eureka |
| `api-gateway/.../application-dynamic.properties` | Méthode 2 **dynamique** (`lb://ms-complexe`) + circuit breaker : **utilisée par défaut** |
| `api-gateway/.../application-static.properties` | Méthode 2 **statique** (`http://localhost:8081`) |
| `api-gateway/.../config/JavaRoutesConfig.java` | Méthode 1 (classe) statique (profil `static-java`) et dynamique (profil `dynamic-java`) |
| `api-gateway/.../config/LoadBalancerConfig.java` | Question 3 : algorithme Random pour `ms-complexe` uniquement (profil `random-lb`) |
| `api-gateway/.../controller/FallbackController.java` | Bonus : réponse de repli du circuit breaker |
| `ms-complexe/pom.xml` | `springdoc-openapi-starter-webmvc-ui` 3.0.1 |
| `ms-complexe/controller/*` | Annotations `@Tag`, `@Operation`, `@ApiResponse` |
| `ms-complexe/config/InstanceLogFilter.java` | Affiche `[instance :port]` pour chaque requête (observation du load balancing) |
| `postman/` | Collection Postman exportée (rendu de la partie 4) |

> Avec Spring Cloud 2025.1.6, le starter s'appelle `spring-cloud-starter-gateway-server-webflux` et les routes se
> déclarent sous `spring.cloud.gateway.server.webflux.routes[...]` (l'ancien `spring.cloud.gateway.routes` vu en cours
> correspond aux versions précédentes ; le principe est identique).

## Lancer

1. `eureka-server` → 2. `ms-complexe` (port 8081) → 3. deuxième instance de `ms-complexe` (`-Dserver.port=8091`) → 4. `api-gateway`.

Tester via la Gateway : http://localhost:8080/api/complexes

### Choisir la configuration de la Gateway (profil Spring)

| Profil à activer | Configuration |
|---|---|
| *(aucun)* → `dynamic` | Méthode 2, **dynamique** avec Eureka (par défaut) |
| `static` | Méthode 2, **statique** (URI en dur, Eureka désactivé) |
| `static-java` | Méthode 1, statique (classe `JavaRoutesConfig`) |
| `dynamic-java` | Méthode 1, dynamique (classe `JavaRoutesConfig`) |
| `dynamic,random-lb` | Dynamique + algorithme **Random** pour `ms-complexe` |

IntelliJ : *Edit Configurations → Active profiles*. Maven : `mvn spring-boot:run -Dspring-boot.run.profiles=dynamic,random-lb`

## Réponses aux livrables

**Question 2.b : algorithme utilisé par défaut.**
Envoyer 6 fois `GET http://localhost:8080/api/complexes` et regarder les consoles des deux instances
(lignes `[instance :8081]` et `[instance :8091]`) : les requêtes **alternent** une fois sur deux entre les deux
instances. C'est l'algorithme **Round Robin** (`RoundRobinLoadBalancer`), stratégie par défaut de Spring Cloud LoadBalancer.

**Question 3 : autres algorithmes et test de Random.**
Autres stratégies : **Random** (`RandomLoadBalancer`), **Weighted** (répartition selon un poids par instance,
`withWeighted()`), **Zone Preference** (instances de la même zone d'abord), **Same Instance Preference**
(revenir sur la même instance), **Health-Check** (seulement les instances en bonne santé) ; historiquement avec
Netflix Ribbon : *Weighted Response Time*, *Zone Avoidance*, *Best Available*.
Configuration : la classe `LoadBalancerConfig` applique `@LoadBalancerClient(name = "ms-complexe", configuration =
RandomLoadBalancerConfig.class)` ; la classe `RandomLoadBalancerConfig` renvoie un `RandomLoadBalancer`.
Elle n'est volontairement **pas** annotée `@Configuration`, sinon Random s'appliquerait à tous les services.
Relancer la Gateway avec les profils `dynamic,random-lb` et renvoyer 10 requêtes : l'ordre des ports devient
**aléatoire** (ex. 8081, 8081, 8091, 8081, 8091, 8091…). *Capture des logs à joindre.*

**Partie 4 : documentation et tests.**
- Swagger de `ms-complexe` : http://localhost:8081/swagger-ui.html et http://localhost:8081/v3/api-docs
- **Portail Swagger unifié** de la Gateway : http://localhost:8080/swagger-ui.html (route `/ms-complexe/v3/api-docs`
  réécrite vers `/v3/api-docs` du service) → *capture à faire*.
- **Postman** : importer `postman/KoraBook-ms-complexe.postman_collection.json` (*Import → File*), lancer la collection (*Run*) :
  toutes les requêtes passent par la Gateway (port 8080) → exporter / rendre ce fichier `.json`.

**Bonus : circuit breaker.**
La route dynamique contient le filtre `CircuitBreaker=name=complexeCB,fallbackUri=forward:/fallback/complexe`.
Arrêter les deux instances de `ms-complexe`, renvoyer des requêtes via la Gateway : réponse **503** avec
`{"message": "Service ... temporairement indisponible", "degraded": true}` au lieu d'une erreur brute.
État du circuit : http://localhost:8080/actuator/health

## Captures à faire (rendu)

- Logs des deux instances montrant l'alternance (Round Robin), puis l'ordre aléatoire (Random).
- Portail Swagger unifié http://localhost:8080/swagger-ui.html.
- Exécution de la collection Postman (fichier `.json` dans `postman/`).

## Pousser cet atelier sur GitHub

Depuis la racine du dépôt, **avec ton propre compte Git** :
```bash
git pull --rebase
git add Cyrine/04-api-gateway
git commit -m "feat(ms-complexe): atelier 04 - API Gateway, load balancing, Swagger"
git push
```
