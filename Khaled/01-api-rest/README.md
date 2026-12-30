# Atelier 01 : API REST

**Membre :** Khaled Khamessi  
**Microservice :** `ms-joueur` (port 8084)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif

Développer le microservice `ms-joueur` comme une **API REST** autonome : entités, repository, service (règles métier),
DTO, contrôleur, validation des données et gestion des erreurs avec les bons codes HTTP (chapitre 2).

## Contenu

```
01-api-rest/
└── ms-joueur/          projet Spring Boot (Maven)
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

**MongoDB** sur le port 27017 (MongoDB Community Server + Compass, ou Docker) :
```bash
docker run -d --name mongo-joueur -p 27017:27017 mongo:8
```
La base `joueur_db` et ses collections sont créées automatiquement.

## Lancer

Ouvrir le dossier `ms-joueur` dans IntelliJ IDEA, attendre le chargement Maven, puis lancer la classe `*Application`.
Ou en ligne de commande : `mvn spring-boot:run`.

## API

| Méthode | URI | Rôle | Codes |
|---|---|---|---|
| POST | `/api/joueurs` | Créer un profil joueur | 201, 400, 409 |
| GET | `/api/joueurs?ville=` | Lister les joueurs | 200 |
| GET / PUT / DELETE | `/api/joueurs/{id}` | Détail / modifier / supprimer | 200, 204, 404 |
| POST | `/api/equipes` | Créer une équipe | 201, 400 |
| GET | `/api/equipes/{id}` | Détail d'une équipe | 200, 404 |
| POST | `/api/equipes/{id}/membres` | Ajouter un membre | 201, 409 |
| GET | `/api/annonces?ville=&sport=` | Matchs ouverts | 200 |
| POST | `/api/annonces` | Publier « il manque N joueurs » | 201, 400 |
| POST | `/api/annonces/{id}/participants` | Rejoindre un match | 201, 409 |
| DELETE | `/api/annonces/{id}/participants/{joueurId}` | Quitter un match | 204, 404 |

### Exemple à tester avec Postman

```
POST http://localhost:8084/api/annonces
{
  "auteurId": "joueur1",
  "reservationId": 1,
  "terrainNom": "Foot 5 - A",
  "ville": "Ariana",
  "sport": "FOOT5",
  "date": "2027-02-15",
  "heure": "20:00",
  "placesTotal": 2
}
```
Résultat attendu : 201 Created (`OUVERTE`). Puis `POST /api/annonces/{id}/participants` avec `{"joueurId":"joueur2"}` deux fois de suite pour deux joueurs : l'annonce passe `COMPLETE`, un 3ᵉ joueur reçoit **409**.

## Tests automatiques

`mvn test` : tests du contrôleur (codes 201, 400, 404, 409) et des règles métier.

## Captures à faire

- La réponse d'un `GET` et d'un `POST` dans Postman.
- Une erreur 400 (données invalides) et une erreur 409 ou 404.

## Pousser cet atelier sur GitHub

Depuis la racine du dépôt, **avec ton propre compte Git** :
```bash
git pull --rebase
git add Khaled/01-api-rest
git commit -m "feat(ms-joueur): atelier 01 - API REST"
git push
```
