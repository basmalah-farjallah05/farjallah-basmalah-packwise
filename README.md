# PackWise — Assistant intelligent de préparation des bagages

> *Prepare smarter. Travel lighter.*
> Projet individuel du module **Développement Angular** — Basmalah FARJALLAH.

PackWise permet à un voyageur de créer un voyage (40 destinations, plusieurs types de voyage à la fois), d'obtenir
une valise générée selon le **climat attendu aux dates du voyage**, la durée, les activités et les types de voyage, de la préparer en suivant sa progression (pourcentage et poids) et de recevoir des
**alternatives** pour chaque objet qu'il ne possède pas.

![Tableau de bord](docs/captures/02-accueil.png)

---

## 1. Prérequis

| Outil | Version | Usage |
|---|---|---|
| Docker Desktop (ou Docker Engine + plugin Compose) | Docker 24+ / Compose v2 | **seul prérequis** pour lancer le projet |
| Node.js *(facultatif)* | 22 | développement du frontend hors Docker |
| JDK *(facultatif)* | 21 | développement du backend hors Docker (Maven Wrapper non requis : `mvn`) |

Ports utilisés : **4200** (application), **8080** (API / Swagger). PostgreSQL n'est pas exposé sur la machine hôte.

## 2. Lancement (une seule commande)

```bash
docker compose up --build
```

Le premier démarrage télécharge les images et les dépendances (quelques minutes). Les services démarrent dans l'ordre
grâce aux *healthchecks* : PostgreSQL → API Spring Boot → frontend Nginx.

Configuration facultative : `cp .env.example .env` puis modifier les valeurs (mot de passe de la base, secret JWT,
clé LLM). Sans fichier `.env`, des valeurs de développement par défaut sont utilisées.

Arrêt : `docker compose down` (ajouter `-v` pour effacer aussi la base de données).

## 3. URL d'accès

| Service | URL |
|---|---|
| Application Angular | http://localhost:4200 |
| Swagger UI | http://localhost:8080/swagger (aussi http://localhost:4200/swagger) |
| Description OpenAPI (JSON) | http://localhost:8080/api-docs |
| Serveur MCP (JSON-RPC, Streamable HTTP) | http://localhost:8080/mcp |
| Santé de l'API | http://localhost:8080/api/health |

**Compte de démonstration** (créé au premier démarrage, avec 3 voyages réels en base) :
`demo@packwise.fr` / `Demo1234!` — on peut aussi créer son propre compte via « Inscription ».

## 4. Fonctionnalités

| Fonctionnalité | Backlog | Écran |
|---|---|---|
| Inscription, connexion, déconnexion, profil | US01, US12 | Connexion / Inscription, Mon profil |
| Tableau de bord : nombre de voyages, valises prêtes, préparation moyenne, objets manquants, prochains voyages | US11 | Accueil |
| Voyages : CRUD complet, filtre par statut, recherche | US02, US05, US06, US07 | Mes voyages, Créer un voyage (4 étapes), Détails |
| Génération de la checklist (Skills + RAG + règles) | US03 | Étape 4 « Générer ma valise magique » |
| Préparation : cocher, pourcentage, poids, compteur par catégorie, badge « Prêt à partir ! », alerte de surpoids | US04 | Ma valise intelligente |
| Objets : CRUD, catégorie, quantité, poids, refus au-delà du poids maximum | US08 | Ma valise intelligente |
| Objet manquant (« Je ne l'ai pas »), filtre, annulation | US09 | Ma valise intelligente |
| Alternatives classées selon les activités, explication des différences, choisir ou garder | US10 | Suggestions d'alternatives |
| Conseils selon le pays et la saison, sources documentaires | US13, US15 | Détails → Infos utiles |
| Version mobile (menu repliable, écrans adaptés à 420 px) | US14 | toutes |
| 40 destinations (pays, villes, régions), groupées par pays, avec image de couverture | — | Créer un voyage, Mes voyages, Détails |
| Climat des dates du voyage (températures, nuits, gel, pluie, neige) pris en compte par la valise, graphique annuel | US18 (partiel) | Créer un voyage, Détails → Infos utiles |
| Types de voyage en sélection multiple (Aventure, Culture, Détente, Découverte, Famille, Affaires) | — | Créer un voyage, Mon profil |

Hors périmètre (Won't du backlog) : connexion Google/GitHub (US16), partage de valise (US17).

### Climat pris en compte

À la création ou à la modification d'un voyage, le backend calcule un **profil climatique des dates exactes** :

1. voyage dans les 15 jours : **prévisions** Open-Meteo pour ces dates ;
2. sinon : **observations** Open-Meteo (réanalyse ERA5) aux mêmes dates sur les trois dernières années ;
3. sans Internet ou en cas d'erreur : **normales mensuelles** intégrées à la base (40 × 12 valeurs), pondérées jour par jour.

Le profil (moyennes des maximales et minimales, minimale absolue, jours de pluie) est stocké avec le voyage et sa
**source est affichée** dans l'application. Il produit des conditions (`chaud`, `doux`, `froid`, `nuits_fraiches`,
`gel`, `pluie`, `neige`, `long`) qui activent les objets des Skills : bonnet et gants s'il gèle, parapluie s'il
pleut, bottes de neige, lessive de voyage pour 7 jours ou plus, etc. Les **types de voyage** activent leurs propres
Skills (`type-affaires`, `type-culture`, `type-detente`, `type-famille`).

### Images de couverture

Chaque destination a une illustration vectorielle dessinée pour le projet (Tour Eiffel, Big Ben, désert, torii,
pyramides, fjord, aurores boréales…). Si `PHOTOS_ENABLED=true` et qu'Internet est disponible, le backend cherche
une **photo libre** sur Wikimedia Commons (images de qualité, paysage, licence CC BY, CC BY-SA, CC0 ou domaine
public), la mémorise en base et l'affiche par-dessus l'illustration avec **l'auteur et la licence**. Sans photo,
l'illustration reste affichée.

## 5. Architecture

```
PackWise/
├── frontend/                 Angular 22 (standalone, Signals) + Dockerfile (Node → Nginx) + nginx.conf
│   └── src/app/
│       ├── core/             models.ts, services/ (HTTP), state/ (stores Signals), guards/, interceptors/
│       ├── shared/           components/ réutilisables, pipes/, validators/
│       ├── layout/           ShellComponent (barre latérale + barre supérieure)
│       └── pages/            auth, dashboard, trips, trip-form, trip-detail, packing, alternatives, profile…
├── backend/                  Spring Boot 3.5 (Java 21) + Dockerfile (Maven → JRE)
│   └── src/main/
│       ├── java/com/packwise/
│       │   ├── controller/   contrôleurs REST documentés (OpenAPI)
│       │   ├── service/      logique métier (TripService, PackingItemService, AlternativeService…)
│       │   ├── repository/   Spring Data JPA
│       │   ├── entity/       User, Trip, PackingItem, Category, Activity, Destination, Alternative
│       │   ├── dto/          objets échangés avec le frontend (records)
│       │   ├── ai/           skills/ (Agent Skills), rag/ (RAG TF-IDF), llm/ (client LLM facultatif), ChecklistGenerator
│       │   ├── climate/      ClimateService + client Open-Meteo (climat des dates)
│       │   ├── photo/        PhotoService (photos libres Wikimedia Commons)
│       │   ├── mcp/          serveur MCP (JSON-RPC)
│       │   ├── security/     JWT, filtre d'authentification
│       │   ├── validation/   validateur personnalisé @ValidDateRange
│       │   └── exception/    gestion centralisée des erreurs
│       └── resources/
│           ├── db/migration/ migrations Flyway (schéma + données de référence)
│           ├── skills/       10 fichiers SKILL.md
│           └── knowledge/    13 documents Markdown de la base RAG
├── docs/                     conception.md, api.md, ia-skills-rag-mcp.md, captures/
├── rapport/                  rapport PDF
├── presentation/             support de soutenance (PowerPoint + PDF), speech et guide de préparation
├── docker-compose.yml        db (PostgreSQL 16) + backend + frontend
├── .env.example              variables de configuration, sans secret
└── .dockerignore
```

Le navigateur ne parle qu'à Nginx (port 4200) : Nginx sert l'application Angular et relaie `/api`, `/swagger`,
`/api-docs` et `/mcp` vers le conteneur `backend`. Détails : [docs/conception.md](docs/conception.md).

### Base de données

PostgreSQL 16, schéma versionné par **Flyway** (`V1__schema.sql`, `V2__reference_data.sql`,
`V3__destinations_climat_types.sql` : 40 destinations avec coordonnées et normales, types multiples, climat du voyage) ; Hibernate se contente
de vérifier le schéma (`ddl-auto: validate`). Entités : `app_user`, `trip`, `trip_activity`, `trip_type_choice`, `packing_item`,
`category`, `activity`, `destination`, `alternative`. Les deux entités en CRUD complet exigées sont **Trip** et
**PackingItem**. Les données persistent dans le volume Docker `pgdata`.

## 6. Principes Angular mis en œuvre (où les trouver)

| Exigence | Implémentation |
|---|---|
| Composants réutilisables `@Input` / `@Output` | `shared/components/` : `TripCardComponent`, `ItemRowComponent`, `AlternativeCardComponent`, `ChipSelectComponent`, `ConfirmDialogComponent`, `ProgressRingComponent`, `StatCardComponent`, `LandscapeComponent` |
| Directives structurelles | nouvelle syntaxe `@if`, `@for`, `@switch` dans tous les templates |
| Pipes personnalisés | `WeightPipe` (850 → « 850 g », 7200 → « 7,2 kg »), `TripStatusPipe` (EN_COURS → « En cours ») |
| Services et injection de dépendances | `core/services/` (`TripService`, `ItemService`, `AuthService`, `ReferenceService`, `NotificationService`) injectés avec `inject()` |
| Routage avec paramètres | `app.routes.ts` : `/voyages/:id`, `/voyages/:id/valise`, `/voyages/:id/objets/:itemId/alternatives`, `?q=` ; chargement paresseux (`loadComponent`) |
| Formulaires réactifs + validateur personnalisé | assistant 4 étapes (`trip-form.page.ts`, un `FormGroup` par étape), `dateRangeValidator`, `matchValidator` |
| HttpClient et CRUD complet | Trip : GET/POST/PUT/DELETE ; PackingItem : GET/POST/PUT/PATCH/DELETE |
| Gestion d'état avec Services et Signals | `core/state/trip.store.ts` et `packing.store.ts` (`signal`, `computed`, mise à jour optimiste) |
| Tests unitaires | 9 fichiers `*.spec.ts`, 28 tests (service, composants, pipes, validateur, store) |
| **Bonus** Guards | `authGuard` (pages privées), `guestGuard` (page de connexion) |
| **Bonus** Interceptors | `authInterceptor` (jeton JWT), `errorInterceptor` (401, 403, 404, 5xx centralisés) |

**Repérer les notions dans le code** : chaque notion ci-dessus est signalée par un commentaire `★ NOTION <code>`
(A1 à A11 pour Angular, B1 à B9 pour Spring Boot, D1 pour Docker). Recherche : `grep -rn "NOTION" frontend/src backend/src`.
Le guide [presentation/PackWise-Guide-Soutenance.pdf](presentation/PackWise-Guide-Soutenance.pdf) explique chacune
avec l'extrait de code, la démarche de travail, les choix techniques et les questions probables du jury.

## 7. API REST et Swagger

Documentation interactive : http://localhost:8080/swagger. Chaque endpoint a un résumé, une description, ses
paramètres, son corps de requête (avec exemples) et ses codes de réponse. Bouton **Authorize** : coller le jeton
renvoyé par `POST /api/auth/login`. Liste complète : [docs/api.md](docs/api.md).

![Swagger UI](docs/captures/swagger-ui.png)

## 8. Skills, RAG et MCP

Les trois mécanismes sont **réels, locaux et testables**, sans service payant. Explications détaillées :
[docs/ia-skills-rag-mcp.md](docs/ia-skills-rag-mcp.md).

- **Agent Skills** — `backend/src/main/resources/skills/<nom>/SKILL.md` : un fichier par activité (randonnée,
  camping, plage, ski, visite culturelle), un par type de voyage (affaires, culture, détente, famille) plus `essentiels`, au format des Agent Skills (frontmatter `name` /
  `description` + instructions). Le `SkillRegistry` les charge et active ceux qui correspondent aux activités du
  voyage ; leurs listes d'objets (avec règles de quantité et de climat) et leurs conseils alimentent la valise.
- **RAG** — `resources/knowledge/*.md` (13 documents, 36 sections) indexés en **TF-IDF** au démarrage ; pour chaque
  voyage, la requête (destination, saison, climat, activités, bagage) récupère les sections les plus proches
  (similarité cosinus). Ces passages **ajoutent des objets** à la valise (lignes `@objet:`) et sont affichés avec
  leur score dans « Infos utiles ».
- **MCP** — `POST /mcp` implémente le protocole Model Context Protocol (JSON-RPC 2.0, transport Streamable HTTP
  sans état) avec 7 outils : `list_destinations`, `get_destination_info`, `list_activities`, `get_activity_skill`,
  `list_categories`, `search_travel_knowledge`, `preview_checklist`.

```bash
curl -s http://localhost:8080/mcp -H 'Content-Type: application/json' \
  -d '{"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"search_travel_knowledge","arguments":{"query":"prise électrique Japon"}}}'
```

- **LLM facultatif** — par défaut, PackWise fonctionne en **mode local** : les conseils affichés sont les passages
  documentaires retrouvés et les conseils des Skills, présentés comme tels (« 📚 Mode local »). Si `LLM_API_KEY`
  est renseignée dans `.env`, l'API Claude d'Anthropic (SDK Java officiel, modèle réglable par `LLM_MODEL`) rédige
  en plus une synthèse à partir de ces passages (« 🤖 Synthèse IA »). En cas d'erreur, l'application revient au
  mode local. La génération de la valise n'utilise jamais le LLM : elle reste déterministe et explicable.

## 9. Tests

```bash
# Backend : 32 tests (JUnit 5, MockMvc, H2 en mode PostgreSQL)
cd backend && mvn test
# Frontend : 28 tests (Vitest via le builder Angular)
cd frontend && npm ci && npx ng test --watch=false
```

Backend : règles de génération de la checklist, Skills, RAG, puis tests d'intégration de l'API (authentification,
CRUD Trip et PackingItem, validations, 401/403/404, poids maximum, alternatives, conseils, serveur MCP, Swagger),
climat (normales pondérées, repli hors ligne, prévisions et archives Open-Meteo simulées par un petit serveur HTTP
local de test) et photos (filtrage des licences et des formats sur une réponse Commons enregistrée).
Frontend : `TripService` (HttpTestingController), `ItemRowComponent`, `ProgressRingComponent`, `PackingStore`,
`WeightPipe`, `TripStatusPipe`, `dateRangeValidator`, `ClimateChartComponent`, `DestinationCoverComponent`.
Un parcours navigateur de bout en bout (29 vérifications, Puppeteer) a aussi été exécuté sur la pile Docker.

## 10. Développement sans Docker

```bash
# Base locale : créer l'utilisateur et la base "packwise" (mot de passe "packwise") dans PostgreSQL
cd backend && mvn spring-boot:run           # API sur http://localhost:8080
cd frontend && npm ci && npx ng serve       # http://localhost:4200 (proxy /api -> :8080, proxy.conf.json)
```

## 11. Sources externes et outils

- Documentation officielle : [Angular](https://angular.dev), [Spring Boot](https://docs.spring.io/spring-boot/),
  [springdoc-openapi](https://springdoc.org), [Flyway](https://documentation.red-gate.com/fd),
  [jjwt](https://github.com/jwtk/jjwt), [Model Context Protocol](https://modelcontextprotocol.io/specification),
  [Agent Skills](https://docs.anthropic.com/) (format SKILL.md), [SDK Java Anthropic](https://github.com/anthropics/anthropic-java).
- Méthode TF-IDF / similarité cosinus : cours classiques de recherche d'information (Salton & McGill).
- Les textes de la base documentaire (`knowledge/*.md`) sont des résumés rédigés pour le projet, à valeur indicative.

### Données, images et licences

| Élément | Source | Licence / statut |
|---|---|---|
| Climat réel (prévisions et observations ERA5) | [Open-Meteo](https://open-meteo.com) — API gratuite, sans clé, usage non commercial | Données **CC BY 4.0** : attribution requise ; la source « Open-Meteo » est affichée avec le climat de chaque voyage |
| Normales climatiques mensuelles (repli) | Valeurs moyennes arrondies saisies pour PackWise à partir de climatologies publiques | Indicatives, non officielles ; la source « Normales climatiques… » est affichée quand elles sont utilisées |
| Photos de couverture | [Wikimedia Commons](https://commons.wikimedia.org) via son API publique | Licence propre à chaque photo (CC BY, CC BY-SA, CC0 ou domaine public uniquement) ; **auteur, licence et lien** affichés sur chaque photo |
| Illustrations de destinations | SVG dessinés dans le code (`LandscapeComponent`) | Créées pour le projet |
| Icônes de la présentation | [Font Awesome](https://fontawesome.com) via react-icons | CC BY 4.0 (icônes) |
| Coordonnées des destinations | Coordonnées géographiques publiques, arrondies | Faits géographiques |

### Utilisation d'un assistant IA

Conformément à la consigne de citer les sources externes, je précise que ce projet a été réalisé avec l'aide
d'un assistant IA, **Claude (Anthropic)**.

| Domaine | Rôle de l'assistant IA |
|---|---|
| Code backend et frontend | Propositions de code, relues, testées et adaptées |
| Documentation (README, `docs/`) | Aide à la rédaction et à la structuration |
| Rapport et présentation | Aide à la mise en forme |
| Organisation Git / GitHub | Préparation des branches, Pull Requests et Issues |

Je suis en mesure d'expliquer et de justifier chaque choix technique ; ils sont détaillés dans le rapport.
