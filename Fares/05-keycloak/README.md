# Atelier 05 : Sécurité avec Keycloak

**Membre :** Fares Gargouri  
**Microservice :** `ms-reservation` (port 8082)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif (ateliers « Sécurisation d'un microservice » et « Sécurisation d'une API Gateway » avec Keycloak)

- Créer le realm **korabook**, le client **`reservation-service`** avec les rôles `user` et `admin`, et deux utilisateurs.
- Sécuriser `ms-reservation` (OAuth2 Resource Server) : jeton obligatoire, autorisations par rôle (`@PreAuthorize`).
- Sécuriser la **Gateway** (client **`gateway`**) : aucune requête n'atteint le service sans jeton valide.
- Générer un jeton avec Postman et tester.

## Ce qui a changé depuis l'atelier 04

| Fichier | Modification |
|---|---|
| `keycloak/korabook-realm.json` | Realm prêt à importer (clients, rôles, utilisateurs) |
| `ms-reservation/pom.xml` | `spring-boot-starter-security-oauth2-resource-server` (nom Spring Boot 4 du starter) |
| `ms-reservation/config/SecurityConfig.java` | `@EnableMethodSecurity`, `/actuator/**` et Swagger publics, tout le reste authentifié |
| `ms-reservation/config/KeycloakRolesConverter.java` | Lit les rôles du client `reservation-service` dans le jeton → `ROLE_user`, `ROLE_admin` |
| `ms-reservation/controller/*` | `@PreAuthorize("hasAnyRole('user','admin')")` en lecture, `hasRole('admin')` pour les opérations sensibles |
| `ms-reservation/.../application.properties` | `spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8180/realms/korabook` |
| `api-gateway/config/SecurityConfig.java` | `@EnableWebFluxSecurity`, `/eureka/**` public, tout le reste authentifié |
| `postman/` | Collection avec authentification OAuth 2.0 déjà configurée |

## 1. Démarrer Keycloak (port 8180)

Avec Docker :
```bash
docker run -d --name keycloak -p 8180:8180 -e KC_BOOTSTRAP_ADMIN_USERNAME=admin -e KC_BOOTSTRAP_ADMIN_PASSWORD=admin quay.io/keycloak/keycloak:26.3.1 start-dev --http-port=8180
```
Ou Keycloak installé : `bin\kc.bat start-dev --http-port=8180`. Console : http://localhost:8180 (admin / admin).

## 2. Créer le realm

**Méthode rapide :** *Create realm* → *Browse* → `keycloak/korabook-realm.json` → *Create*.

**Méthode de l'atelier (à faire au moins une fois pour la comprendre) :**
1. *Create realm* : `korabook`.
2. *Clients → Create client* : Client ID `reservation-service` ; *Client authentication* **ON** ; cocher
   *Standard flow*, *Direct access grants* et *Service accounts roles*.
3. Dans le client, onglet *Roles* : créer `user` et `admin`.
4. *Users* : créer `admin1` et `user1` ; onglet *Credentials* : mot de passe (`admin123`, `user123`), *Temporary* **OFF**.
5. *Users → Role mapping → Assign role → Client roles* : `admin1` → `admin` + `user` ; `user1` → `user` (client `reservation-service`).
6. Client **`gateway`** (même configuration, Root URL `http://localhost:8080`).

| Élément | Valeur |
|---|---|
| Realm | `korabook` |
| Client du microservice | `reservation-service` (secret dans *Credentials* ; dans le JSON : `reservation-secret`) |
| Client de la Gateway | `gateway` (secret : `gateway-secret`) |
| Utilisateurs | `admin1` / `admin123` (rôles admin + user), `user1` / `user123` (rôle user) |
| Token endpoint | `http://localhost:8180/realms/korabook/protocol/openid-connect/token` |

## 3. Tester la sécurité de `ms-reservation` (atelier 1)

1. Lancer `eureka-server` puis `ms-reservation`.
2. `GET http://localhost:8082/api/reservations` **sans jeton** → **401 Unauthorized**.
3. Postman, onglet *Authorization* → *OAuth 2.0* → *Configure New Token* :
   - Grant type : **Password Credentials**
   - Access Token URL : le *token_endpoint* (*Realm settings → Endpoints → OpenID Endpoint Configuration*)
   - Client ID `reservation-service`, Client Secret (onglet *Credentials* du client)
   - Username `admin1`, Password `admin123`
   - *Get New Access Token* → *Proceed* → *Use Token*
4. Renvoyer la requête → **200**. Avec le jeton de `user1`, une opération réservée à l'admin renvoie **403 Forbidden**.

## 4. Tester la sécurité de la Gateway (atelier 2)

1. Lancer `eureka-server`, `ms-reservation`, `api-gateway`.
2. `GET http://localhost:8080/api/reservations` sans jeton → **401**.
3. Postman : *Grant type* **Client Credentials**, Client ID `gateway`, Client Secret `gateway-secret`,
   *Client Authentication* : *Send as Basic Auth header*, *Scope* vide → *Get New Access Token*.
4. Renvoyer la requête → **200**. La Gateway valide le jeton, puis le transmet au microservice qui vérifie les rôles
   (le compte de service du client `gateway` a le rôle `user`).

La collection `postman/KoraBook-ms-reservation.postman_collection.json` contient déjà l'authentification (Password Credentials, `admin1`).

## Captures à faire (rendu)

- 401 sans jeton (microservice puis Gateway).
- Le jeton généré dans Postman, puis la réponse 200.
- Un 403 avec l'utilisateur `user1` sur une opération admin.

## Pousser cet atelier sur GitHub

Depuis la racine du dépôt, **avec ton propre compte Git** :
```bash
git pull --rebase
git add Fares/05-keycloak
git commit -m "feat(ms-reservation): atelier 05 - securite Keycloak (microservice et Gateway)"
git push
```
