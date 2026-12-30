# Atelier 01 : API REST

**Membre :** Cyrine Ben Razzek  
**Microservice :** `ms-complexe` (port 8081)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif

Développer le microservice `ms-complexe` comme une **API REST** autonome : entités, repository, service (règles métier),
DTO, contrôleur, validation des données et gestion des erreurs avec les bons codes HTTP (chapitre 2).

## Contenu

```
01-api-rest/
└── ms-complexe/          projet Spring Boot (Maven)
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

**MySQL** (XAMPP ou WAMP) sur le port 3306, utilisateur `root` sans mot de passe.
La base `complexe_db` est créée automatiquement au premier démarrage (`createDatabaseIfNotExist=true`).

> **Sans base installée ?** Lancer avec le profil `h2` (base en mémoire) :
> IntelliJ → *Edit Configurations* → *Active profiles* = `h2`, ou
> `mvn spring-boot:run -Dspring-boot.run.profiles=h2`

## Lancer

Ouvrir le dossier `ms-complexe` dans IntelliJ IDEA, attendre le chargement Maven, puis lancer la classe `*Application`.
Ou en ligne de commande : `mvn spring-boot:run`.

## API

| Méthode | URI | Rôle | Codes |
|---|---|---|---|
| GET | `/api/complexes?ville=` | Lister les complexes | 200 |
| GET | `/api/complexes/{id}` | Détail d'un complexe | 200, 404 |
| POST | `/api/complexes` | Créer (EN_ATTENTE_VALIDATION) | 201, 400 |
| PUT | `/api/complexes/{id}` | Modifier | 200, 400, 404 |
| PATCH | `/api/complexes/{id}/statut` | Valider / suspendre | 200, 400, 404 |
| DELETE | `/api/complexes/{id}` | Supprimer | 204, 404 |
| GET / POST | `/api/complexes/{id}/terrains` | Terrains d'un complexe / ajouter | 200 / 201 |
| GET | `/api/terrains/{id}` | Détail d'un terrain + tarifs | 200, 404 |
| PATCH | `/api/terrains/{id}/statut` | DISPONIBLE / MAINTENANCE / FERME | 200, 400, 404 |
| PUT | `/api/terrains/{id}/tarifs` | Remplacer la grille tarifaire | 200, 400, 404 |
| GET | `/api/terrains/{id}/tarif?date=&heure=` | Prix et disponibilité d'un créneau | 200, 404 |

### Exemple à tester avec Postman

```
POST http://localhost:8081/api/complexes
{
  "nom": "Menzah Padel Club",
  "ville": "Ariana",
  "gerantId": "gerant3",
  "heureOuverture": "08:00",
  "heureFermeture": "23:00"
}
```
Résultat attendu : 201 Created, statut `EN_ATTENTE_VALIDATION`. Sans `nom` : **400** avec le détail des champs invalides.

## Tests automatiques

`mvn test` : tests du contrôleur (codes 201, 400, 404, 409) et des règles métier.

## Captures à faire

- La réponse d'un `GET` et d'un `POST` dans Postman.
- Une erreur 400 (données invalides) et une erreur 409 ou 404.

## Pousser cet atelier sur GitHub

Depuis la racine du dépôt, **avec ton propre compte Git** :
```bash
git pull --rebase
git add Cyrine/01-api-rest
git commit -m "feat(ms-complexe): atelier 01 - API REST"
git push
```
