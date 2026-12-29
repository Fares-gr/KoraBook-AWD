# Atelier 01 : API REST

**Membre :** Fares Gargouri  
**Microservice :** `ms-reservation` (port 8082)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif

Développer le microservice `ms-reservation` comme une **API REST** autonome : entités, repository, service (règles métier),
DTO, contrôleur, validation des données et gestion des erreurs avec les bons codes HTTP (chapitre 2).

## Contenu

```
01-api-rest/
└── ms-reservation/          projet Spring Boot (Maven)
```

| Couche | Rôle |
|---|---|
| `entity/` | Entités JPA / documents MongoDB |
| `repository/` | Accès à la base (Spring Data) |
| `dto/` | Objets échangés avec le client (records) et mapper |
| `service/` | Règles métier |
| `controller/` | Ressources REST |
| `exception/` | Erreurs au format *Problem Details* (404, 409, 400 avec le détail des champs) |
| `config/DataInitializer` | Données de démonstration insérées au premier démarrage |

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

## Lancer

Ouvrir le dossier `ms-reservation` dans IntelliJ IDEA, attendre le chargement Maven, puis lancer la classe `*Application`.
Ou en ligne de commande : `mvn spring-boot:run`.

## API

| Méthode | URI | Rôle | Codes |
|---|---|---|---|
| POST | `/api/reservations` | Réserver un créneau | 201, 400, 409 |
| GET | `/api/reservations?joueurId=&statut=` | Lister les réservations | 200 |
| GET | `/api/reservations/{id}` | Détail d'une réservation | 200, 404 |
| PATCH | `/api/reservations/{id}/annulation` | Annuler (≥ 24 h avant) | 200, 404, 409 |
| PATCH | `/api/reservations/{id}/confirmation` | Confirmer après paiement | 200, 404, 409 |
| DELETE | `/api/reservations/{id}` | Supprimer | 204, 404 |
| GET | `/api/creneaux?terrainId=&date=` | Créneaux libres / pris d'une journée | 200 |

### Exemple à tester avec Postman

```
POST http://localhost:8082/api/reservations
{
  "terrainId": 1,
  "joueurId": "joueur1",
  "date": "2027-02-15",
  "heureDebut": "20:00"
}
```
Résultat attendu : 201 Created + réservation `EN_ATTENTE_PAIEMENT`, acompte = 30 % du prix. Renvoyer la même requête : **409 Conflict** (créneau déjà pris).

## Tests automatiques

`mvn test` : tests du contrôleur (codes 201, 400, 404, 409) et des règles métier.

## Captures à faire

- La réponse d'un `GET` et d'un `POST` dans Postman.
- Une erreur 400 (données invalides) et une erreur 409 ou 404.

## Pousser cet atelier sur GitHub

Depuis la racine du dépôt, **avec ton propre compte Git** :
```bash
git pull --rebase
git add Fares/01-api-rest
git commit -m "feat(ms-reservation): atelier 01 - API REST"
git push
```
