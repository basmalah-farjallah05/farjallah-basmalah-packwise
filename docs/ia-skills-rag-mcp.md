# Skills, RAG et MCP dans PackWise

Objectif : des mécanismes **réels, explicables et testables**, sans dépendre d'un service payant. Rien n'est
présenté comme de l'IA générative tant qu'aucun modèle de langage n'est réellement appelé.

## 1. Agent Skills

**Où** : `backend/src/main/resources/skills/<nom>/SKILL.md` — `essentiels`, `randonnee`, `camping`, `plage`, `ski`,
`visite-culturelle`. **Code** : `ai/skills/SkillRegistry.java`.

Un skill suit le format des Agent Skills (Anthropic) : un en-tête YAML (`name`, `description`, et ici `activity`)
suivi d'instructions en Markdown. PackWise y ajoute deux sections lisibles par le programme :

```markdown
## Objets
- Chaussures de randonnée | Chaussures | 900 | 1 | toutes
- Polaire | Vêtements | 350 | 1 | froid,doux
## Conseils
- Indiquez votre itinéraire à un proche avant chaque randonnée.
```

- *Quantité* : un nombre, `jour` (1 par jour, plafonné à 7 : au-delà on fait une lessive) ou `jour/N`.
- *Condition* : `toutes` ou une liste parmi `chaud` (maximales ≥ 24 °C), `doux` (moyenne 10-22 °C), `froid` (moyenne < 12 °C),
  `nuits_fraiches` (minimales < 10 °C), `gel` (minimale ≤ 2 °C), `pluie` (≥ 1 jour sur 4), `neige` (pluie et maximales ≤ 2 °C),
  `long` (≥ 7 jours). Ces conditions sont calculées à partir du **climat des dates du voyage** (Open-Meteo, sinon normales
  mensuelles intégrées) et plusieurs peuvent être vraies en même temps. Les Skills `type-*` s'activent selon les types de voyage.
  La température est la moyenne de la saison à destination (saison déduite du mois et de l'hémisphère).

Fonctionnement : au démarrage, le registre lit tous les `SKILL.md`. Pour un voyage, `activate()` retient
`essentiels` (toujours actif) et un skill par activité. Les objets et conseils de ces skills seulement sont utilisés
(principe de « divulgation progressive » des skills : on ne charge que ce qui est pertinent). Les **instructions**
servent de consignes au LLM lorsqu'il est activé, et l'outil MCP `get_activity_skill` expose le fichier complet.

Ajouter une activité = ajouter une ligne dans la table `activity` + un dossier `skills/<nom>/SKILL.md`. Aucun code à modifier.

## 2. RAG (Retrieval-Augmented Generation)

**Où** : `resources/knowledge/*.md` (13 documents : pays, sécurité en montagne, plage, camping, bagage cabine, santé).
**Code** : `ai/rag/RagService.java`.

1. **Découpage** : chaque section `## …` d'un document devient un passage (36 au total). Un document de pays porte
   `country: JP` dans son en-tête ; les lignes `@objet: Nom | Catégorie | Poids | Quantité` sont des objets suggérés.
2. **Indexation TF-IDF** : texte normalisé (minuscules, sans accents, sans mots vides, pluriel simplifié), puis
   poids = `(1 + log tf) × idf` avec `idf = ln((N+1)/(df+1)) + 1`. Un mot rare (« prise », « onsen ») pèse plus
   qu'un mot fréquent.
3. **Récupération** : la requête du voyage (`Japon printemps doux Randonnée Visite culturelle bagage cabine…`) est
   vectorisée de la même façon ; on calcule la **similarité cosinus** avec chaque passage, on garde ceux dont le
   score ≥ 0,12, on écarte les documents d'un autre pays, puis les 5 meilleurs.
4. **Génération augmentée** : les objets `@objet` des passages retenus sont ajoutés à la valise (source « RAG »),
   et les passages sont affichés avec leur document, leur section et leur score (Détails → Infos utiles).

Pourquoi TF-IDF plutôt que des embeddings ? Aucun modèle à télécharger ni API payante, résultat déterministe,
calcul expliquable à la main pendant la soutenance. La limite (pas de synonymes) est acceptable pour un petit corpus
dont on maîtrise le vocabulaire.

## 3. Serveur MCP (Model Context Protocol)

**Où** : `POST http://localhost:8080/mcp`. **Code** : `mcp/McpController.java`, `mcp/McpTools.java`.

Le serveur implémente le transport **Streamable HTTP** en mode sans état : chaque message JSON-RPC 2.0 est envoyé
en POST et la réponse revient en JSON. Méthodes : `initialize` (négociation de version, capacité `tools`),
`notifications/initialized` (202), `ping`, `tools/list`, `tools/call`. GET renvoie 405 (pas de flux serveur).

| Outil | Rôle |
|---|---|
| `list_destinations` | destinations connues |
| `get_destination_info` | climat par saison, prises, conseils (`country` = code ou nom) |
| `list_activities` | activités et skill associé |
| `get_activity_skill` | contenu du `SKILL.md` d'une activité |
| `list_categories` | catégories d'objets |
| `search_travel_knowledge` | recherche RAG dans la base documentaire |
| `preview_checklist` | aperçu de la valise d'un voyage (sans enregistrement) |

Tester :

```bash
# Avec curl
curl -s localhost:8080/mcp -H 'Content-Type: application/json' -d '{"jsonrpc":"2.0","id":1,"method":"tools/list"}'
curl -s localhost:8080/mcp -H 'Content-Type: application/json' \
  -d '{"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"preview_checklist","arguments":{"country":"Islande","activities":["RANDONNEE"],"start_date":"2027-07-01","days":6}}}'

# Avec l'inspecteur officiel (interface web)
npx @modelcontextprotocol/inspector    # transport « Streamable HTTP », URL http://localhost:8080/mcp
```

Pour Claude Desktop, ajouter dans `claude_desktop_config.json` :

```json
{ "mcpServers": { "packwise": { "command": "npx", "args": ["-y", "mcp-remote", "http://localhost:8080/mcp"] } } }
```

Les outils MCP sont en lecture seule et ne donnent accès à aucune donnée personnelle (pas de voyages d'utilisateurs).

## 4. LLM facultatif

`ai/llm/LlmClient.java` utilise le SDK Java officiel d'Anthropic **uniquement si** `LLM_API_KEY` est défini.

| | Mode local (par défaut) | Mode LLM |
|---|---|---|
| Valise | Skills + RAG + règles | identique (le LLM ne modifie jamais la valise) |
| Conseils | conseils des Skills et passages RAG, affichés tels quels | + synthèse rédigée par le modèle à partir des mêmes passages |
| Libellé à l'écran | « 📚 Mode local » | « 🤖 Synthèse IA » + nom du modèle |
| Coût | aucun | facturé par Anthropic |

Le prompt contient les instructions des skills activés et les passages récupérés, et demande de citer les sources
sans rien inventer. En cas d'erreur réseau ou de clé invalide, la réponse revient au mode local avec un message.
