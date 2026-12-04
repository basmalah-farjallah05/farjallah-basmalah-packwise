# PackWise — Speech de soutenance

13 diapositives · environ 14 minutes. La dernière phrase de chaque diapositive (en italique) sert de transition.


## Diapositive 1 — PackWise (45 s)

Bonjour à toutes et à tous. Je m'appelle Basmalah FARJALLAH et je vais vous présenter PackWise, une application web qui aide à préparer sa valise.

L'idée est simple : à partir de la destination, des dates, du type de voyage et des activités prévues, PackWise propose une liste d'objets adaptée, puis accompagne le voyageur jusqu'au départ.

*C'est un projet full stack : Angular pour l'interface, Spring Boot pour l'API, PostgreSQL pour les données, le tout lancé avec Docker. Je vais d'abord vous montrer le besoin, puis le fonctionnement, l'architecture, et enfin la qualité et les limites du projet.*


## Diapositive 2 — On oublie toujours quelque chose (1 min)

Commençons par le problème. Les listes de valise qu'on trouve en ligne sont génériques : elles ne savent pas s'il fera 30 degrés ou moins 15, s'il va pleuvoir, ni si l'on part randonner ou travailler.

Résultat : on oublie l'adaptateur, la lampe frontale, ou on emporte un manteau inutile. Et on ne connaît le poids de sa valise qu'à l'aéroport.

PackWise répond à ces trois points. La liste est calculée à partir du climat réel des dates du voyage. Le poids est suivi en continu par rapport à la limite cabine ou soute. Et quand on n'a pas un objet, l'application propose des alternatives.

*Voyons maintenant concrètement à quoi cela ressemble.*


## Diapositive 3 — Le parcours en 3 étapes (1 min 30)

Le parcours se fait en trois temps.

Premièrement, on crée le voyage avec un assistant en quatre étapes. On choisit parmi 40 destinations, les dates, puis un ou plusieurs types de voyage, par exemple Culture et Affaires en même temps, et les activités. Chaque étape est validée avant de passer à la suivante.

Deuxièmement, la valise est générée. On coche les objets au fur et à mesure ; le pourcentage de préparation et le poids se mettent à jour immédiatement.

Troisièmement, si un objet manque, un clic sur « Je ne l'ai pas » ouvre des alternatives classées selon les activités et le poids.

*Toutes ces actions sont réellement enregistrées dans PostgreSQL. Je vous propose maintenant de regarder ce qui se passe derrière l'écran.*


## Diapositive 4 — Architecture (1 min 15)

L'application suit une architecture trois tiers, conteneurisée avec Docker Compose.

Le navigateur ne parle qu'à Nginx, qui sert l'application Angular et transmet les appels d'API au backend Spring Boot. Il n'y a donc qu'une seule origine et pas de problème de CORS.

Le backend est organisé en couches : contrôleurs, services, repositories. Il ne renvoie jamais les entités, seulement des DTO. PostgreSQL est initialisé et mis à jour par des migrations Flyway.

En pointillés, deux services externes gratuits et sans clé : Open-Meteo pour le climat et Wikimedia Commons pour les photos. Ils sont facultatifs : sans Internet, l'application continue de fonctionner avec ses données intégrées.

*Justement, le climat est au cœur de la génération de la valise.*


## Diapositive 5 — Une valise calculée, pas devinée (1 min 30)

Voici comment la liste est construite, en quatre étapes.

D'abord le climat des dates exactes du voyage. Si le serveur a accès à Internet, il interroge Open-Meteo : les prévisions si le départ a lieu dans les quinze jours, sinon les observations des trois dernières années aux mêmes dates. Sans réseau, il utilise les normales climatiques mensuelles stockées pour chaque destination, pondérées jour par jour.

Ensuite, ce climat est traduit en conditions : chaud, doux, froid, nuits fraîches, gel, pluie ou neige. Plusieurs conditions peuvent être vraies en même temps, comme dans un désert, chaud le jour et froid la nuit.

Troisièmement, les Skills, des fichiers de règles par activité et par type de voyage, sélectionnent les objets selon ces conditions et calculent les quantités selon la durée. Le RAG ajoute les objets spécifiques au pays.

*Enfin, la liste est enregistrée, et chaque objet garde sa source. L'exemple suivant montre l'effet concret du climat.*


## Diapositive 6 — Le climat change la valise (1 min)

Sur ce graphique, les normales de Paris mois par mois : on voit tout de suite qu'un voyage en juillet et un voyage en janvier n'appellent pas la même valise.

À droite, trois voyages réels générés par l'application. Paris en juillet : short, sandales, une veste légère pour le soir. Le désert du Sud tunisien en janvier : il fait 16 degrés le jour mais 5 la nuit, donc PackWise ajoute un pull et un manteau. La Laponie en janvier : avec moins 17 degrés, il propose des sous-vêtements thermiques, des gants et des bottes de neige, et pas de parapluie, car à cette température il neige.

*Ces règles sont vérifiées par des tests automatiques. Passons maintenant aux destinations et à leurs images.*


## Diapositive 7 — 40 destinations illustrées (1 min)

La liste est passée de 14 pays à 40 destinations : des pays, mais aussi des villes et des régions comme Paris, Santorin, le désert du Sud tunisien ou la Laponie. Chacune a ses coordonnées, ses normales climatiques et ses conseils.

Pour les images, j'ai fait un choix en deux niveaux. Le backend recherche une photo libre de droits sur Wikimedia Commons, avec l'auteur et la licence, qui s'affichent sur la photo. Si aucune photo n'est disponible, par exemple hors ligne, l'application affiche une illustration vectorielle propre à la destination, dans le style de la maquette : la tour Eiffel pour Paris, les dunes pour le désert, les aurores boréales pour la Laponie.

*Je précise que l'environnement où j'ai développé n'avait pas accès à ces sites : la recherche de photos est testée avec des données simulées, et les captures montrent les illustrations.*


## Diapositive 8 — Les principes Angular dans le code (1 min 15)

Côté Angular, toutes les notions du cours sont présentes.

Des composants réutilisables communiquent par Input et Output, comme la ligne d'objet ou la carte de voyage. Les templates utilisent les directives structurelles du nouveau contrôle de flux. Il y a des pipes personnalisés, des services injectés, des routes avec paramètres, et des formulaires réactifs avec des validateurs personnalisés.

L'état est géré avec les Signals : la progression et le poids sont des valeurs calculées qui se mettent à jour toutes seules. En bonus, des guards protègent les pages privées et des intercepteurs ajoutent le jeton et traitent les erreurs.

*Ces écrans s'appuient sur une API que je vous présente maintenant.*


## Diapositive 9 — Une API REST documentée (1 min)

L'API Spring Boot expose 28 opérations, toutes documentées dans Swagger UI, que vous voyez ici.

Elle couvre l'authentification, le CRUD complet des voyages et des objets, la génération, les alternatives, et les données de référence comme les destinations et leurs photos.

La sécurité repose sur un jeton JWT sans état et des mots de passe chiffrés avec BCrypt. Chaque service vérifie que la ressource appartient bien à l'utilisateur connecté. Les erreurs sont centralisées et renvoyées en JSON, en français : 400, 401, 403, 404 ou 409.

*Au-delà du CRUD, le projet intègre trois briques liées à l'IA.*


## Diapositive 10 — Skills, RAG et MCP (1 min 15)

Les Skills sont dix fichiers de règles lisibles : un par activité, quatre pour les types de voyage et un pour les essentiels. Ils disent quoi emporter, en quelle quantité et dans quelles conditions climatiques.

Le RAG est une recherche documentaire locale : trente-six passages sur les pays et les thèmes du voyage, retrouvés par similarité TF-IDF. Les conseils affichés citent leurs sources.

Le serveur MCP expose sept outils qu'un assistant IA externe peut appeler, par exemple calculer une valise sans l'enregistrer.

*Point important : tout cela fonctionne sans IA générative. Un modèle de langage peut être branché en option avec une clé API, et l'écran indique toujours le mode utilisé. Je n'ai pas pu tester ce mode faute de clé.*


## Diapositive 11 — Qualité : tests et Docker (1 min)

Pour la qualité, trois niveaux de tests, tous réussis : 32 tests backend, dont le climat avec un faux serveur Open-Meteo, 28 tests frontend, et un parcours complet dans un vrai navigateur de 29 vérifications, de l'inscription à la suppression d'un voyage.

L'ensemble se lance avec une seule commande, docker compose up. Trois conteneurs : PostgreSQL, le backend et le frontend servi par Nginx, avec des contrôles de santé qui garantissent le bon ordre de démarrage. J'ai aussi vérifié la migration des données existantes vers la nouvelle version du schéma.

*Pour terminer, un bilan honnête.*


## Diapositive 12 — Bilan (1 min)

Ce qui est réalisé : les écrans de la maquette en responsive, un CRUD persistant, une valise adaptée au climat des dates, aux activités et aux types de voyage, ainsi que des Skills, un RAG et un serveur MCP réels et testés.

Les limites : le mode LLM et les appels réels à Open-Meteo et Wikimedia n'ont pas pu être testés depuis mon environnement, ils le sont avec des serveurs simulés. Les normales climatiques intégrées sont des valeurs arrondies. Il n'y a pas de connexion Google, et l'interface est seulement en français.

*Pour la suite, j'aimerais ajouter le partage de valise entre voyageurs et une recherche sémantique pour le RAG.*


## Diapositive 13 — Merci (30 s)

Merci pour votre attention. Je peux maintenant vous faire une démonstration en direct avec le compte de démonstration, et répondre à vos questions.
