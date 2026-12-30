# Atelier 01 : API REST

**Membre :** Wissal Saidi  
**Microservice :** `ms-paiement` (port 8083)  
**Stack :** Spring Boot 4.1.1, Spring Cloud 2025.1.6, Java 17

## Objectif

Développer le microservice `ms-paiement` comme une **API REST** autonome : entités, repository, service (règles métier),
DTO, contrôleur, validation des données et gestion des erreurs avec les bons codes HTTP (chapitre 2).

## Contenu

```
01-api-rest/
└── ms-paiement/          projet Spring Boot (Maven)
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

**PostgreSQL** sur le port 5433, base `paiement_db`, utilisateur `korabook` / `korabook`.
Le plus simple avec Docker Desktop :
```bash
docker run -d --name postgres-paiement -e POSTGRES_DB=paiement_db -e POSTGRES_USER=korabook -e POSTGRES_PASSWORD=korabook -p 5433:5432 postgres:17
```
(ou PostgreSQL installé avec pgAdmin : créer la base `paiement_db` et l'utilisateur `korabook`).

> **Sans base installée ?** Lancer avec le profil `h2` (base en mémoire) :
> IntelliJ → *Edit Configurations* → *Active profiles* = `h2`, ou
> `mvn spring-boot:run -Dspring-boot.run.profiles=h2`

## Lancer

Ouvrir le dossier `ms-paiement` dans IntelliJ IDEA, attendre le chargement Maven, puis lancer la classe `*Application`.
Ou en ligne de commande : `mvn spring-boot:run`.

## API

| Méthode | URI | Rôle | Codes |
|---|---|---|---|
| POST | `/api/paiements (+ en-tête Idempotency-Key)` | Payer un acompte | 201, 200, 400, 409 |
| GET | `/api/paiements?reservationId=&joueurId=` | Lister les paiements | 200 |
| GET | `/api/paiements/{id}` | Détail d'un paiement | 200, 404 |
| POST | `/api/paiements/{id}/remboursements` | Rembourser tout ou partie | 201, 404, 409 |
| GET | `/api/paiements/{id}/remboursements` | Remboursements d'un paiement | 200, 404 |

### Exemple à tester avec Postman

```
POST http://localhost:8083/api/paiements   (en-tête Idempotency-Key: test-1)
{
  "reservationId": 2,
  "joueurId": "joueur1",
  "montant": 24,
  "methode": "CARTE_BANCAIRE"
}
```
Résultat attendu : 201 Created (statut `REUSSI`). Même requête avec la même clé : **200** et le même paiement (pas de double débit). Autre clé : **409** (acompte déjà payé). Montant > 500 : statut `ECHOUE`.

## Tests automatiques

`mvn test` : tests du contrôleur (codes 201, 400, 404, 409) et des règles métier.

## Captures à faire

- La réponse d'un `GET` et d'un `POST` dans Postman.
- Une erreur 400 (données invalides) et une erreur 409 ou 404.

## Pousser cet atelier sur GitHub

Depuis la racine du dépôt, **avec ton propre compte Git** :
```bash
git pull --rebase
git add Wissal/01-api-rest
git commit -m "feat(ms-paiement): atelier 01 - API REST"
git push
```
