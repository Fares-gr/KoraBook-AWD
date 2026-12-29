# Atelier 03 : Observabilité avec Actuator

**Membre :** Fares Gargouri  
**Microservice :** `ms-reservation` (port 8082)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif (atelier « Observabilité avec Spring Boot Actuator »)

- Ajouter Actuator à `ms-reservation` et choisir les endpoints exposés.
- Lire `/actuator/health`, `/actuator/info`, `/actuator/metrics`, modifier les logs avec `/actuator/loggers`.
- Écrire un **HealthIndicator personnalisé**.
- Publier la santé dans Eureka : l'instance passe **DOWN** si la base tombe.

## Ce qui a changé depuis l'atelier 02

| Fichier | Modification |
|---|---|
| `ms-reservation/pom.xml` | `spring-boot-starter-actuator` |
| `application.properties` | `management.endpoints.web.exposure.include=health,info,metrics,loggers`, `show-details=always`, `eureka.client.healthcheck.enabled=true`, `info.app.*` |
| `health/*HealthIndicator.java` | Composant **`creneaux`** ajouté à `/actuator/health` |

## Lancer

`eureka-server`, puis `ms-reservation` (base démarrée : voir l'atelier 01).

## Tests à faire

1. http://localhost:8082/actuator/health : statut `UP` avec les composants `db`, `diskSpace`, `discoveryComposite`, `ping` et **`creneaux`** (notre indicateur).
2. **Panne de la base** : arrêter la base (`docker stop postgres-reservation`), rappeler `/actuator/health` :
   statut `DOWN` (code HTTP **503**). Dans le dashboard Eureka, `MS-RESERVATION` passe **DOWN** après quelques secondes.
   Redémarrer la base : le service repasse `UP`.
3. http://localhost:8082/actuator/info : nom, version, description et équipe. Le lien de l'instance dans le dashboard Eureka ouvre cette page.
4. http://localhost:8082/actuator/metrics puis `/actuator/metrics/jvm.memory.used`.
5. Appeler plusieurs fois `GET /api/...`, puis http://localhost:8082/actuator/metrics/http.server.requests
6. **Bonus loggers** : passer les logs de notre code en DEBUG sans redémarrer :
   ```
   POST http://localhost:8082/actuator/loggers/tn.esprit.korabook
   Content-Type: application/json

   {"configuredLevel": "DEBUG"}
   ```

## Question de l'atelier

> Combien de requêtes HTTP le service a-t-il traitées (mesure COUNT) ? Quelle est la durée de la requête la plus lente (mesure MAX) ? Que donne `/actuator/metrics/http.server.requests?tag=status:200` ?

**Comment lire la réponse :** dans `measurements`, `COUNT` = nombre de requêtes traitées, `TOTAL_TIME` = durée cumulée
(en secondes), `MAX` = durée de la requête la plus lente (en secondes, sur une fenêtre glissante récente).
Avec `?tag=status:200`, les mêmes mesures ne comptent **que les requêtes réussies** (code 200) :
le COUNT est donc plus petit si des erreurs (400, 404, 409) ont été provoquées.

**Réponse (à compléter avec vos valeurs) :** COUNT = ___ ; MAX = ___ s ; avec `status:200`, COUNT = ___.

## Partie 5 (travail en équipe) : santé du service Node.js

Routes `/health` et `/info` de `ms-notification` déclarées dans Eureka : voir `Equipe/03-actuator`.

## Captures à faire (rendu)

- `/actuator/health` UP avec le composant `creneaux`, puis DOWN quand la base est arrêtée.
- Le dashboard Eureka montrant `MS-RESERVATION` DOWN.
- `/actuator/info` et `/actuator/metrics/http.server.requests`.

## Pousser cet atelier sur GitHub

Depuis la racine du dépôt, **avec ton propre compte Git** :
```bash
git pull --rebase
git add Fares/03-actuator
git commit -m "feat(ms-reservation): atelier 03 - observabilite avec Actuator"
git push
```
