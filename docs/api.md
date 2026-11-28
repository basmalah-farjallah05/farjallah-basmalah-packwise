# Contrat de l'API PackWise

Généré à partir de la description OpenAPI (`/api-docs`, copie dans `openapi.json`). La documentation interactive complète (descriptions, exemples, schémas) est sur **http://localhost:8080/swagger**.

Authentification : en-tête `Authorization: Bearer <jeton JWT>` obtenu par `POST /api/auth/login`.
Format d'erreur commun (`ApiError`) : `{ "status": 400, "message": "Données invalides", "fieldErrors": { "endDate": "..." }, "timestamp": "..." }`.

## 1. Authentification et profil

| Méthode | Chemin | Résumé | Paramètres | Corps | Jeton | Codes |
|---|---|---|---|---|---|---|
| `POST` | `/api/auth/login` | Se connecter |  | Oui | Non | 200, 400, 401 |
| `GET` | `/api/auth/me` | Profil de l'utilisateur connecté |  |  | Oui | 200, 401 |
| `POST` | `/api/auth/register` | Créer un compte |  | Oui | Non | 201, 400, 409 |
| `PUT` | `/api/users/me` | Modifier mon profil et mes préférences |  | Oui | Oui | 200, 400, 401 |

## 2. Voyages

| Méthode | Chemin | Résumé | Paramètres | Corps | Jeton | Codes |
|---|---|---|---|---|---|---|
| `GET` | `/api/dashboard` | Tableau de bord |  |  | Oui | 200, 401 |
| `GET` | `/api/trips` | Lister mes voyages | status, q |  | Oui | 200, 401 |
| `POST` | `/api/trips` | Créer un voyage |  | Oui | Oui | 201, 400, 401, 404 |
| `DELETE` | `/api/trips/{id}` | Supprimer un voyage | id |  | Oui | 204, 401, 403, 404 |
| `GET` | `/api/trips/{id}` | Détail d'un voyage | id |  | Oui | 200, 401, 403, 404 |
| `PUT` | `/api/trips/{id}` | Modifier un voyage | id | Oui | Oui | 200, 400, 401, 403, 404 |
| `GET` | `/api/trips/{id}/advice` | Conseils de voyage (Skills + RAG) | id |  | Oui | 200, 401, 403, 404 |
| `POST` | `/api/trips/{id}/generate` | (Re)générer la valise | id |  | Oui | 200, 401, 403, 404 |

## 3. Objets de la valise

| Méthode | Chemin | Résumé | Paramètres | Corps | Jeton | Codes |
|---|---|---|---|---|---|---|
| `DELETE` | `/api/items/{id}` | Supprimer un objet | id |  | Oui | 204, 401, 403, 404 |
| `GET` | `/api/items/{id}` | Détail d'un objet | id |  | Oui | 200, 401, 403, 404 |
| `PUT` | `/api/items/{id}` | Modifier un objet | id | Oui | Oui | 200, 400, 401, 403, 404 |
| `GET` | `/api/items/{id}/alternatives` | Alternatives d'un objet | id |  | Oui | 200, 401, 403, 404 |
| `POST` | `/api/items/{id}/alternatives/{alternativeId}` | Choisir une alternative | id, alternativeId |  | Oui | 200, 400, 401, 403, 404 |
| `PATCH` | `/api/items/{id}/owned` | Signaler un objet manquant / possédé | id, value |  | Oui | 200, 401, 403, 404 |
| `PATCH` | `/api/items/{id}/packed` | Cocher / décocher un objet | id, value |  | Oui | 200, 401, 403, 404 |
| `GET` | `/api/trips/{tripId}/items` | Lister les objets d'un voyage | tripId, missing |  | Oui | 200, 401, 403, 404 |
| `POST` | `/api/trips/{tripId}/items` | Ajouter un objet | tripId | Oui | Oui | 201, 400, 401, 403, 404 |

## 4. Serveur MCP

| Méthode | Chemin | Résumé | Paramètres | Corps | Jeton | Codes |
|---|---|---|---|---|---|---|
| `GET` | `/mcp` | Flux SSE (non proposé) |  |  | Non | 405 |
| `POST` | `/mcp` | Message JSON-RPC MCP |  | Oui | Non | 200, 202 |

## 5. Référentiel

| Méthode | Chemin | Résumé | Paramètres | Corps | Jeton | Codes |
|---|---|---|---|---|---|---|
| `GET` | `/api/activities` | Lister les activités |  |  | Non | 200 |
| `GET` | `/api/categories` | Lister les catégories d'objets |  |  | Non | 200 |
| `GET` | `/api/destinations` | Lister les destinations |  |  | Non | 200 |
| `GET` | `/api/destinations/{id}/photo` | Photo de couverture d'une destination | id |  | Non | 200, 204, 404 |
| `GET` | `/api/health` | État de l'API |  |  | Non | 200 |
