# Conception de PackWise

## 1. Architecture générale

```mermaid
flowchart LR
  U[Navigateur] -->|http://localhost:4200| N[Nginx<br/>conteneur frontend]
  N -->|fichiers statiques| A[Application Angular]
  N -->|/api /swagger /api-docs /mcp| B[API Spring Boot<br/>conteneur backend :8080]
  B -->|JPA / Flyway| P[(PostgreSQL 16<br/>conteneur db)]
  B --> S[Agent Skills<br/>skills/*/SKILL.md]
  B --> R[RAG TF-IDF<br/>knowledge/*.md]
  B -.->|facultatif, si LLM_API_KEY| L[API Claude]
  C[Client MCP<br/>Inspector, Claude Desktop…] -->|JSON-RPC POST /mcp| B
```

Organisation en couches côté API : **contrôleur** (HTTP, validation `@Valid`, documentation OpenAPI) → **service**
(règles métier, contrôle du propriétaire, transactions) → **repository** (Spring Data JPA) → **entité**.
Les DTO (records Java) séparent le modèle exposé du modèle persistant.

Côté Angular : **pages** (une par route, chargées à la demande) → **stores** (état en Signals) → **services**
(HttpClient) ; les **composants partagés** ne font que de l'affichage et communiquent par `@Input` / `@Output`.

## 2. Modèle de données

```mermaid
erDiagram
  APP_USER ||--o{ TRIP : possède
  DESTINATION ||--o{ TRIP : "est la destination de"
  TRIP }o--o{ ACTIVITY : "trip_activity"
  TRIP ||--|{ TRIP_TYPE_CHOICE : "types (1 ou plus)"
  TRIP ||--o{ PACKING_ITEM : contient
  CATEGORY ||--o{ PACKING_ITEM : classe
  ALTERNATIVE }o..|| PACKING_ITEM : "remplace (par nom)"

  APP_USER { bigint id PK; varchar name; varchar email UK; varchar password_hash; varchar preferred_trip_types; varchar luggage_type; varchar language }
  TRIP { bigint id PK; bigint user_id FK; bigint destination_id FK; varchar title; varchar city; date start_date; date end_date; varchar luggage_type; numeric max_weight_kg; boolean draft; varchar notes; numeric climate_high; numeric climate_low; numeric climate_min; numeric climate_rain_days; varchar climate_source }
  TRIP_TYPE_CHOICE { bigint trip_id FK; varchar trip_type }
  PACKING_ITEM { bigint id PK; bigint trip_id FK; bigint category_id FK; varchar name; int quantity; int weight_grams; boolean packed; boolean owned; varchar source; varchar source_detail; varchar replaced_from }
  DESTINATION { bigint id PK; varchar code UK; varchar name; varchar country; varchar country_code; varchar region; numeric latitude; numeric longitude; varchar hemisphere; varchar plug_type; varchar climate_high; varchar climate_low; varchar climate_rain_days; varchar tips; varchar photo_query; varchar photo_url; varchar photo_author; varchar photo_license; varchar photo_page; timestamp photo_checked_at }
  ACTIVITY { bigint id PK; varchar code UK; varchar name }
  CATEGORY { bigint id PK; varchar name UK; int sort_order }
  ALTERNATIVE { bigint id PK; varchar item_name; varchar name; varchar qualities; varchar drawback; int weight_grams; varchar activity_codes }
```

Choix justifiés :
- **Statut calculé** : seul « Brouillon » est stocké (`draft`). Planifié / En cours / Terminé sont déduits des dates
  (`Trip#statusAt`) : impossible d'avoir un statut incohérent avec les dates.
- **Poids en grammes (entier)** : pas d'erreur d'arrondi ; le pipe `weight` convertit à l'affichage.
- **Contraintes en base** en plus des validations Java : `CHECK (end_date >= start_date)`, `CHECK (quantity > 0)`,
  `ON DELETE CASCADE` des objets quand un voyage est supprimé.
- **Climat figé dans le voyage** : le profil climatique (et sa source) est calculé à l'enregistrement et stocké
  dans `trip` : la valise reste explicable et reproductible même si la source externe ne répond plus.
- **Normales en texte (12 valeurs)** : `climate_high` = `"7,8,12,…"` ; simple à lire et à saisir, converti par `Destination#highOf(mois)`.
- **Alternatives liées par nom d'objet** : les objets viennent de fichiers (Skills, documents RAG) et non d'un
  catalogue en base ; le nom sert donc de clé fonctionnelle.

## 3. Génération de la valise (séquence)

```mermaid
sequenceDiagram
  actor V as Voyageur
  participant F as Angular (assistant)
  participant T as TripService (API)
  participant G as ChecklistGenerator
  participant S as SkillRegistry
  participant R as RagService
  participant DB as PostgreSQL
  V->>F: « Générer ma valise magique »
  F->>T: POST /api/trips (TripRequest)
  T->>DB: INSERT trip (+ activités)
  T->>G: generate(contexte : pays, saison, °C, durée, activités, bagage)
  G->>S: activate(codes d'activités)
  S-->>G: essentiels + skills des activités
  G->>R: retrieve(requête, k=5, score ≥ 0,12)
  R-->>G: passages (filtrés sur le pays)
  G-->>T: objets dédoublonnés (source BASE / SKILL / RAG)
  T->>DB: INSERT packing_item (sauf doublons d'objets manuels)
  T-->>F: 201 TripDto (progression, poids)
  F-->>V: écran « Ma valise intelligente »
```

## 4. Sécurité

- Mots de passe hachés avec **BCrypt** ; authentification **sans état** par jeton **JWT** (HS256, 24 h).
- `JwtAuthFilter` lit l'en-tête `Authorization` ; toute route non publique sans jeton valide renvoie **401**.
- Chaque accès à un voyage ou à un objet passe par `findOwned()` : **404** s'il n'existe pas, **403** s'il appartient
  à un autre utilisateur.
- Aucun secret dans le dépôt : tout passe par des variables d'environnement (`.env`, voir `.env.example`).

## 5. Correspondance backlog → réalisation

| US / UC | Réalisation |
|---|---|
| US01 / UC1-UC2 | `AuthController`, `AuthPage`, `authGuard`, déconnexion = suppression du jeton |
| US02 / UC3 | `TripFormPage` (4 `FormGroup`), `TripRequest` + `@ValidDateRange`, statut Planifié |
| US03 / UC7 | `ChecklistGenerator` (Skills + RAG + règle d'adaptateur), régénération sans doublon |
| US04 / UC8 | `PackingStore` (computed : %, poids, compteurs), badge, alerte de surpoids |
| US05 / UC4 | `TripsPage` : filtre statut, recherche, état vide |
| US06 / UC5 | `TripDetailPage`, page d'erreur 403 / 404 |
| US07 / UC6 | formulaire pré-rempli, suppression confirmée en cascade, store mis à jour sans rechargement |
| US08 / UC9 | CRUD `PackingItem`, refus au-delà du poids max (`PackingItemService#checkWeight`) |
| US09 / UC10 | `PATCH /items/{id}/owned`, filtre « Objets manquants », « Je l'ai » pour annuler |
| US10 / UC11 | `AlternativeService` : tri par activités puis poids, explication, choisir / garder |
| US11 / UC13 | `DashboardPage` + `TripStore` (computed) ; endpoint `GET /api/dashboard` équivalent côté API |
| US12 / UC14 | `ProfilePage`, préférences qui pré-remplissent l'assistant |
| US13 / UC12 | `AdviceService` : conseils pays + saison, carte masquée sans conseil |
| US14 | CSS responsive, menu latéral repliable |
| US15 | RAG local + LLM facultatif |
| US16-US18 | hors périmètre (Won't) |
