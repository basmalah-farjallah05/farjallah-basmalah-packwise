-- =====================================================================
-- V3 : destinations enrichies (villes / régions), climat mensuel,
--      photos de couverture, types de voyage multiples, climat du voyage
-- =====================================================================

-- 1. Destinations : un lieu (pays, ville ou région) rattaché à un pays
ALTER TABLE destination ALTER COLUMN code SET DATA TYPE VARCHAR(10);
ALTER TABLE destination ADD COLUMN country VARCHAR(80);
ALTER TABLE destination ADD COLUMN country_code VARCHAR(2);
ALTER TABLE destination ADD COLUMN region VARCHAR(120) DEFAULT '' NOT NULL;
ALTER TABLE destination ADD COLUMN latitude DOUBLE PRECISION;
ALTER TABLE destination ADD COLUMN longitude DOUBLE PRECISION;
-- Normales climatiques : 12 valeurs (janvier -> décembre) séparées par des virgules
ALTER TABLE destination ADD COLUMN climate_high VARCHAR(80);        -- température maximale moyenne (°C)
ALTER TABLE destination ADD COLUMN climate_low VARCHAR(80);         -- température minimale moyenne (°C)
ALTER TABLE destination ADD COLUMN climate_rain_days VARCHAR(80);   -- jours de pluie (>= 1 mm) par mois
-- Photo de couverture (Wikimedia Commons), recherchée puis mise en cache par le backend
ALTER TABLE destination ADD COLUMN photo_query VARCHAR(120);
ALTER TABLE destination ADD COLUMN photo_url VARCHAR(500);
ALTER TABLE destination ADD COLUMN photo_author VARCHAR(200);
ALTER TABLE destination ADD COLUMN photo_license VARCHAR(80);
ALTER TABLE destination ADD COLUMN photo_page VARCHAR(500);
ALTER TABLE destination ADD COLUMN photo_checked_at TIMESTAMP;

-- Les anciennes températures saisonnières sont remplacées par les normales mensuelles
ALTER TABLE destination DROP COLUMN temp_winter;
ALTER TABLE destination DROP COLUMN temp_spring;
ALTER TABLE destination DROP COLUMN temp_summer;
ALTER TABLE destination DROP COLUMN temp_autumn;

-- Destinations existantes : coordonnées, normales climatiques mensuelles, photo
UPDATE destination SET name = 'Japon', country = 'Japon', country_code = 'JP', region = 'Tokyo · Kyoto · Osaka', latitude = 35.68, longitude = 139.69, climate_high = '10,10,14,19,23,26,30,31,27,22,17,12', climate_low = '1,2,5,10,15,19,23,24,21,15,9,4', climate_rain_days = '5,6,10,10,10,12,11,8,11,10,7,5', image_theme = 'blossom', photo_query = 'Mount Fuji cherry blossom' WHERE code = 'JP';
UPDATE destination SET name = 'Italie', country = 'Italie', country_code = 'IT', region = 'Rome · Florence · Côte amalfitaine', latitude = 41.9, longitude = 12.5, climate_high = '12,13,16,19,23,28,31,31,27,22,16,13', climate_low = '3,4,6,8,12,16,18,19,16,12,7,4', climate_rain_days = '7,7,7,7,5,3,2,3,5,7,9,8', image_theme = 'coast', photo_query = 'Amalfi coast Positano' WHERE code = 'IT';
UPDATE destination SET name = 'Maroc', country = 'Maroc', country_code = 'MA', region = 'Marrakech · Fès · Essaouira', latitude = 31.63, longitude = -8.0, climate_high = '19,20,23,25,29,33,37,37,32,28,23,20', climate_low = '6,8,10,12,15,18,21,21,19,15,10,7', climate_rain_days = '4,4,4,4,2,1,0,1,2,3,4,4', image_theme = 'desert', photo_query = 'Marrakech Koutoubia' WHERE code = 'MA';
UPDATE destination SET name = 'Côte d''Azur', country = 'France', country_code = 'FR', region = 'Nice · Cannes · Antibes', latitude = 43.7, longitude = 7.27, climate_high = '13,13,15,17,21,24,27,28,25,21,17,14', climate_low = '5,5,8,10,14,17,20,20,17,13,9,6', climate_rain_days = '6,5,6,7,5,3,2,3,5,7,8,6', image_theme = 'coast', photo_query = 'Nice Promenade des Anglais', tips = 'Pas d''adaptateur nécessaire pour les appareils européens. Plages de galets : prévoir des chaussures d''eau.' WHERE code = 'FR';
UPDATE destination SET name = 'Espagne', country = 'Espagne', country_code = 'ES', region = 'Madrid · Séville · Grenade', latitude = 40.42, longitude = -3.7, climate_high = '10,12,16,18,22,28,32,31,26,19,13,10', climate_low = '3,3,6,8,11,16,19,19,15,11,6,3', climate_rain_days = '6,5,4,6,5,2,1,1,3,6,6,6', image_theme = 'coast', photo_query = 'Plaza de España Seville' WHERE code = 'ES';
UPDATE destination SET name = 'Grèce', country = 'Grèce', country_code = 'GR', region = 'Athènes · Cyclades', latitude = 37.98, longitude = 23.73, climate_high = '13,14,17,20,26,31,34,34,29,24,19,15', climate_low = '7,7,9,12,16,21,24,24,20,16,12,9', climate_rain_days = '8,7,6,4,3,1,1,1,2,4,6,8', image_theme = 'coast', photo_query = 'Acropolis of Athens' WHERE code = 'GR';
UPDATE destination SET name = 'Tunisie', country = 'Tunisie', country_code = 'TN', region = 'Tunis · Hammamet · Sidi Bou Saïd', latitude = 36.8, longitude = 10.18, climate_high = '16,17,19,22,26,31,33,34,30,26,21,17', climate_low = '7,7,9,11,15,19,22,23,21,17,12,8', climate_rain_days = '8,7,7,5,3,1,0,1,4,6,7,8', image_theme = 'coast', photo_query = 'Sidi Bou Said' WHERE code = 'TN';
UPDATE destination SET name = 'Islande', country = 'Islande', country_code = 'IS', region = 'Reykjavik · Cercle d''or', latitude = 64.15, longitude = -21.94, climate_high = '3,3,4,6,10,12,14,14,11,7,4,3', climate_low = '-2,-2,-2,1,4,7,9,8,6,2,-1,-2', climate_rain_days = '14,13,14,12,10,10,10,11,13,14,13,14', image_theme = 'aurora', photo_query = 'Skogafoss waterfall' WHERE code = 'IS';
UPDATE destination SET name = 'Suisse', country = 'Suisse', country_code = 'CH', region = 'Zurich · Lucerne · Alpes bernoises', latitude = 47.37, longitude = 8.54, climate_high = '3,5,10,14,19,22,25,24,19,14,8,4', climate_low = '-2,-2,1,4,8,12,14,13,10,6,2,-1', climate_rain_days = '10,9,11,11,12,12,12,11,9,9,10,11', image_theme = 'mountain', photo_query = 'Lauterbrunnen valley' WHERE code = 'CH';
UPDATE destination SET name = 'Canada', country = 'Canada', country_code = 'CA', region = 'Montréal · Québec · Rocheuses', latitude = 45.5, longitude = -73.57, climate_high = '-5,-3,3,12,19,24,26,25,20,13,6,-2', climate_low = '-14,-12,-6,1,8,13,16,15,10,4,-2,-9', climate_rain_days = '13,10,11,11,12,12,11,10,10,12,12,13', image_theme = 'snow', photo_query = 'Moraine Lake Banff' WHERE code = 'CA';
UPDATE destination SET name = 'Californie', country = 'États-Unis', country_code = 'US', region = 'Los Angeles · San Francisco · Yosemite', latitude = 34.05, longitude = -118.24, climate_high = '20,20,21,22,23,25,28,29,28,26,23,20', climate_low = '9,10,11,12,14,16,18,18,17,15,11,9', climate_rain_days = '6,6,5,3,1,0,0,0,1,2,3,5', image_theme = 'coast', photo_query = 'Golden Gate Bridge' WHERE code = 'US';
UPDATE destination SET name = 'Thaïlande', country = 'Thaïlande', country_code = 'TH', region = 'Bangkok · Chiang Mai · îles du sud', latitude = 13.75, longitude = 100.5, climate_high = '32,33,34,35,34,33,33,32,32,32,32,31', climate_low = '22,24,26,27,26,26,26,25,25,25,24,22', climate_rain_days = '1,2,3,5,15,16,17,19,20,15,5,1', image_theme = 'tropical', photo_query = 'Phi Phi islands' WHERE code = 'TH';
UPDATE destination SET name = 'Brésil', country = 'Brésil', country_code = 'BR', region = 'Rio de Janeiro · Iguaçu', latitude = -22.9, longitude = -43.2, climate_high = '30,31,30,28,26,25,25,26,25,26,28,29', climate_low = '23,24,23,22,20,19,18,19,19,20,21,22', climate_rain_days = '11,8,9,8,7,5,5,4,6,8,10,11', image_theme = 'tropical', photo_query = 'Rio de Janeiro Sugarloaf' WHERE code = 'BR';
UPDATE destination SET name = 'Australie', country = 'Australie', country_code = 'AU', region = 'Sydney · Melbourne · Grande Barrière', latitude = -33.87, longitude = 151.21, climate_high = '26,26,25,23,20,18,17,18,20,22,24,25', climate_low = '19,19,18,15,12,10,8,9,11,13,16,17', climate_rain_days = '8,9,10,9,9,9,8,7,7,8,8,8', image_theme = 'coast', photo_query = 'Sydney Opera House' WHERE code = 'AU';

-- Nouvelles destinations (villes et régions)
INSERT INTO destination (code, name, country, country_code, flag, hemisphere, plug_type, region, latitude, longitude, climate_high, climate_low, climate_rain_days, image_theme, photo_query, tips) VALUES
 ('FR-PAR', 'Paris', 'France', 'FR', '🇫🇷', 'NORD', 'C, E (230 V)', 'Île-de-France', 48.86, 2.35, '7,8,12,16,20,23,25,25,21,16,11,8', '3,3,5,7,11,14,16,16,13,10,6,3', '10,9,10,9,9,8,7,7,8,10,10,11', 'paris', 'Eiffel Tower Paris', 'Beaucoup de marche : chaussures confortables indispensables. Musées très fréquentés, réserver en ligne. Averses fréquentes : un parapluie compact suffit.'),
 ('FR-ALP', 'Alpes françaises', 'France', 'FR', '🇫🇷', 'NORD', 'C, E (230 V)', 'Chamonix · Mont-Blanc', 45.92, 6.87, '2,4,9,12,17,21,24,23,19,14,7,3', '-8,-7,-3,0,4,8,10,10,6,2,-3,-7', '10,9,10,10,12,12,11,11,9,10,10,11', 'snow', 'Chamonix Mont Blanc', 'Météo de montagne changeante : vérifier les bulletins avant chaque sortie. Températures négatives la nuit même au printemps.'),
 ('GB-LON', 'Londres', 'Royaume-Uni', 'GB', '🇬🇧', 'NORD', 'G (230 V)', 'Angleterre', 51.51, -0.13, '8,9,12,15,18,22,24,23,20,16,11,9', '3,2,4,6,9,12,14,14,12,9,5,3', '11,9,9,9,8,8,8,8,8,10,10,10', 'london', 'Tower Bridge London', 'Prises de type G : adaptateur obligatoire. Passeport requis depuis le Brexit. Temps changeant : superposer les couches.'),
 ('ES-BCN', 'Barcelone', 'Espagne', 'ES', '🇪🇸', 'NORD', 'C, F (230 V)', 'Catalogne', 41.39, 2.17, '14,15,17,19,22,26,29,29,26,22,18,15', '5,6,8,10,14,18,21,21,18,14,9,6', '5,4,4,6,6,4,2,4,5,7,5,5', 'coast', 'Sagrada Familia Barcelona', 'Attention aux pickpockets sur les Ramblas. Tenue correcte pour entrer à la Sagrada Família.'),
 ('GR-SAN', 'Santorin', 'Grèce', 'GR', '🇬🇷', 'NORD', 'C, F (230 V)', 'Cyclades', 36.39, 25.46, '14,14,16,19,23,27,29,29,26,23,19,16', '9,9,10,13,16,20,22,22,20,17,13,11', '7,6,5,3,2,0,0,0,1,3,5,7', 'santorini', 'Oia Santorini', 'Vent fort (meltem) l''été : une couche légère pour le soir. Ruelles en escaliers : éviter la valise à roulettes trop lourde.'),
 ('NL-AMS', 'Amsterdam', 'Pays-Bas', 'NL', '🇳🇱', 'NORD', 'C, F (230 V)', 'Hollande-Septentrionale', 52.37, 4.9, '6,7,10,14,18,20,22,22,19,15,10,7', '1,1,3,5,9,11,14,13,11,8,5,2', '12,10,11,9,9,9,10,10,11,12,13,12', 'amsterdam', 'Amsterdam canal houses', 'On se déplace à vélo : veste coupe-vent et imperméable. Pluie fréquente toute l''année.'),
 ('PT-LIS', 'Lisbonne', 'Portugal', 'PT', '🇵🇹', 'NORD', 'C, F (230 V)', 'Estrémadure', 38.72, -9.14, '15,16,19,20,23,26,28,29,27,23,18,15', '8,9,11,12,14,17,18,19,18,15,11,9', '9,8,7,8,5,2,1,1,3,7,8,9', 'coast', 'Lisbon tram Alfama', 'Ville de collines et de pavés glissants : semelles adhérentes. Soirées fraîches en bord de mer.'),
 ('NO-FJO', 'Fjords norvégiens', 'Norvège', 'NO', '🇳🇴', 'NORD', 'C, F (230 V)', 'Bergen · Geiranger', 60.39, 5.32, '4,4,6,10,14,16,18,18,15,11,7,5', '-1,-1,0,3,7,10,12,12,10,6,3,0', '19,16,17,14,13,14,15,16,18,19,19,20', 'fjord', 'Geirangerfjord', 'Une des villes les plus pluvieuses d''Europe : vêtements imperméables indispensables. Jours très longs en été.'),
 ('FI-LAP', 'Laponie', 'Finlande', 'FI', '🇫🇮', 'NORD', 'C, F (230 V)', 'Rovaniemi · Cercle polaire', 66.5, 25.73, '-9,-8,-3,3,10,17,20,17,11,3,-3,-7', '-17,-17,-13,-5,1,7,10,8,4,-2,-9,-14', '11,9,8,7,7,8,10,10,10,11,11,11', 'aurora', 'Aurora borealis Lapland', 'Froid extrême en hiver (jusqu''à -30 °C) : système trois couches, protéger mains, pieds et visage. Aurores boréales de septembre à mars.'),
 ('TR-IST', 'Istanbul', 'Turquie', 'TR', '🇹🇷', 'NORD', 'C, F (230 V)', 'Rive européenne et asiatique', 41.01, 28.98, '9,9,12,16,21,26,28,29,25,20,15,11', '3,3,5,8,13,17,20,20,17,13,9,5', '12,10,9,7,5,4,2,3,4,7,9,12', 'istanbul', 'Blue Mosque Istanbul', 'Foulard et tenue couvrante pour visiter les mosquées. Prévoir des espèces pour les bazars.'),
 ('TN-SUD', 'Désert du Sud tunisien', 'Tunisie', 'TN', '🇹🇳', 'NORD', 'C, E (230 V)', 'Douz · Tozeur · Ksar Ghilane', 33.92, 8.13, '16,19,23,27,32,37,40,39,34,28,22,17', '5,6,9,13,17,22,25,25,21,16,10,6', '2,2,2,2,1,0,0,0,1,2,2,2', 'desert', 'Sahara dunes Tunisia', 'Fortes chaleurs le jour et nuits froides en hiver. Chèche contre le sable et le soleil, lunettes enveloppantes, beaucoup d''eau.'),
 ('TN-DJE', 'Djerba', 'Tunisie', 'TN', '🇹🇳', 'NORD', 'C, E (230 V)', 'Île de Djerba', 33.81, 10.85, '16,17,20,23,26,30,33,33,31,27,22,18', '9,9,12,15,18,22,24,25,23,19,14,10', '4,3,3,2,1,0,0,0,2,4,4,4', 'tropical', 'Djerba beach', 'Mer chaude de juin à octobre. Soleil fort : crème solaire et chapeau.'),
 ('MA-SAH', 'Désert de Merzouga', 'Maroc', 'MA', '🇲🇦', 'NORD', 'C, E (220 V)', 'Erg Chebbi', 31.1, -4.01, '18,21,25,29,33,39,43,41,35,28,22,18', '3,5,9,13,17,22,25,24,20,14,8,4', '1,1,1,1,1,0,0,1,1,1,1,1', 'desert', 'Erg Chebbi dunes', 'Bivouac dans les dunes : nuits très froides d''octobre à mars. Lampe frontale et sac de couchage chaud conseillés.'),
 ('EG', 'Égypte', 'Égypte', 'EG', '🇪🇬', 'NORD', 'C, F (220 V)', 'Le Caire · Louxor · Assouan', 25.69, 32.64, '23,25,29,35,39,41,41,41,39,35,29,24', '6,7,11,16,21,23,24,24,22,18,12,7', '0,0,0,0,0,0,0,0,0,0,0,0', 'pyramids', 'Giza pyramids', 'Chaleur sèche extrême l''été. Tenue couvrante pour les mosquées. Boire uniquement de l''eau en bouteille.'),
 ('KE', 'Kenya – safari', 'Kenya', 'KE', '🇰🇪', 'SUD', 'G (240 V)', 'Masai Mara · Amboseli', -1.5, 35.1, '26,27,27,25,24,23,23,23,25,26,25,25', '12,12,13,13,12,10,9,10,10,11,12,12', '7,7,11,16,11,6,5,6,6,8,12,9', 'savanna', 'Maasai Mara savanna', 'Safaris tôt le matin : polaire pour les départs à l''aube. Couleurs neutres (beige, kaki). Antipaludéen à discuter avec un médecin.'),
 ('ZA-CPT', 'Le Cap', 'Afrique du Sud', 'ZA', '🇿🇦', 'SUD', 'M, N (230 V)', 'Cap occidental', -33.92, 18.42, '26,27,25,23,20,18,18,18,19,21,24,25', '16,16,14,12,10,8,7,8,9,11,13,15', '3,3,4,7,10,11,11,11,8,6,4,3', 'coast', 'Table Mountain Cape Town', 'Hiver austral pluvieux et venteux (juin-août). Prises de type M : adaptateur indispensable.'),
 ('ID-BAL', 'Bali', 'Indonésie', 'ID', '🇮🇩', 'SUD', 'C, F (230 V)', 'Ubud · Seminyak · Uluwatu', -8.65, 115.22, '31,31,31,32,31,30,30,30,31,32,32,31', '24,24,24,24,24,23,23,23,23,24,24,24', '16,14,12,8,6,5,4,3,4,6,10,14', 'ricefield', 'Tegallalang rice terraces', 'Saison des pluies de novembre à mars. Sarong obligatoire dans les temples. Anti-moustiques indispensable.'),
 ('VN', 'Vietnam', 'Vietnam', 'VN', '🇻🇳', 'NORD', 'A, C (220 V)', 'Hanoï · Baie d''Ha Long · Hội An', 21.03, 105.85, '19,20,23,28,32,33,33,32,31,29,25,21', '14,15,18,22,25,26,26,26,25,22,19,15', '7,9,12,11,13,14,15,16,13,8,6,5', 'halong', 'Ha Long Bay', 'Nord frais et humide en hiver, chaud et pluvieux en été. Typhons possibles d''août à octobre.'),
 ('AE-DXB', 'Dubaï', 'Émirats arabes unis', 'AE', '🇦🇪', 'NORD', 'G (230 V)', 'Émirat de Dubaï', 25.2, 55.27, '24,25,28,33,38,40,41,41,39,35,30,26', '14,15,18,21,25,28,30,30,27,23,19,16', '2,2,2,1,0,0,0,0,0,0,1,2', 'dubai', 'Burj Khalifa', 'Chaleur extrême de mai à septembre, intérieurs très climatisés : un gilet léger. Tenue couvrante dans les lieux publics traditionnels.'),
 ('MV', 'Maldives', 'Maldives', 'MV', '🇲🇻', 'NORD', 'G (230 V)', 'Atolls de Malé', 4.17, 73.51, '30,31,31,32,31,31,30,30,30,30,30,30', '26,26,27,27,27,26,26,26,25,25,25,25', '6,3,5,9,15,13,12,13,14,15,13,11', 'tropical', 'Maldives beach', 'Pays musulman : maillot de bain réservé aux îles-hôtels. Soleil très fort, crème solaire respectueuse des coraux.'),
 ('NP', 'Népal', 'Népal', 'NP', '🇳🇵', 'NORD', 'C, D, M (230 V)', 'Katmandou · Annapurna', 27.7, 85.32, '19,21,25,28,29,29,28,28,28,27,23,20', '2,4,8,12,16,19,20,20,18,13,7,3', '2,3,4,7,13,19,26,25,17,5,1,1', 'mountain', 'Annapurna Himalaya', 'En trek, les températures chutent fortement avec l''altitude. Mousson de juin à septembre.'),
 ('US-NYC', 'New York', 'États-Unis', 'US', '🇺🇸', 'NORD', 'A, B (120 V)', 'Manhattan · Brooklyn', 40.71, -74.0, '4,6,10,17,22,27,29,29,25,18,12,7', '-3,-2,2,7,13,18,21,21,17,10,5,0', '10,9,11,11,11,10,10,9,8,9,9,10', 'newyork', 'Manhattan skyline', 'Autorisation ESTA obligatoire. Hivers froids et ventés, étés chauds et humides. Adaptateur type A/B.'),
 ('PE', 'Pérou', 'Pérou', 'PE', '🇵🇪', 'SUD', 'A, C (220 V)', 'Cusco · Machu Picchu', -13.53, -71.97, '20,20,20,21,21,20,20,21,21,22,22,21', '7,7,6,4,1,-1,-2,0,3,5,6,7', '18,15,13,8,3,1,1,2,5,9,11,15', 'machupicchu', 'Machu Picchu', 'Altitude élevée (3 400 m à Cusco) : s''acclimater. Soleil très fort le jour, nuits froides. Saison sèche de mai à septembre.'),
 ('MX-CUN', 'Cancún', 'Mexique', 'MX', '🇲🇽', 'NORD', 'A, B (127 V)', 'Riviera maya', 21.16, -86.85, '28,29,30,31,32,33,33,33,32,31,30,28', '20,20,21,23,24,25,25,25,24,23,22,21', '7,4,3,3,6,11,9,10,14,13,9,8', 'tropical', 'Tulum beach', 'Saison des ouragans de juin à novembre. Crème solaire biodégradable exigée dans les cénotes.'),
 ('AR-PAT', 'Patagonie', 'Argentine', 'AR', '🇦🇷', 'SUD', 'C, I (220 V)', 'El Calafate · El Chaltén', -50.34, -72.27, '19,19,16,12,7,4,3,6,10,13,16,18', '6,6,4,1,-2,-4,-5,-3,-1,2,4,5', '4,3,4,5,5,6,6,5,4,3,3,4', 'glacier', 'Perito Moreno glacier', 'Vent très violent toute l''année : coupe-vent indispensable. Saisons inversées, meilleure période de novembre à mars.'),
 ('NZ', 'Nouvelle-Zélande', 'Nouvelle-Zélande', 'NZ', '🇳🇿', 'SUD', 'I (230 V)', 'Queenstown · Fiordland', -45.03, 168.66, '22,22,19,15,11,8,8,10,13,16,18,21', '10,9,7,4,2,-1,-1,0,2,4,6,9', '8,7,8,8,9,9,9,9,9,10,9,9', 'mountain', 'Lake Wakatipu Queenstown', 'Saisons inversées. Contrôles biosécurité stricts : nettoyer chaussures de randonnée avant l''arrivée. Adaptateur type I.');

ALTER TABLE destination ALTER COLUMN country SET NOT NULL;
ALTER TABLE destination ALTER COLUMN country_code SET NOT NULL;
ALTER TABLE destination ALTER COLUMN climate_high SET NOT NULL;
ALTER TABLE destination ALTER COLUMN climate_low SET NOT NULL;
ALTER TABLE destination ALTER COLUMN climate_rain_days SET NOT NULL;

-- 2. Types de voyage : sélection multiple (table d'association)
CREATE TABLE trip_type_choice (
    trip_id   BIGINT      NOT NULL REFERENCES trip(id) ON DELETE CASCADE,
    trip_type VARCHAR(20) NOT NULL,
    PRIMARY KEY (trip_id, trip_type)
);
INSERT INTO trip_type_choice (trip_id, trip_type) SELECT id, trip_type FROM trip;
ALTER TABLE trip DROP COLUMN trip_type;

-- 3. Climat calculé pour les dates du voyage (enregistré à la génération)
ALTER TABLE trip ADD COLUMN climate_high NUMERIC(4,1);
ALTER TABLE trip ADD COLUMN climate_low NUMERIC(4,1);
ALTER TABLE trip ADD COLUMN climate_min NUMERIC(4,1);
ALTER TABLE trip ADD COLUMN climate_rain_days NUMERIC(4,1);
ALTER TABLE trip ADD COLUMN climate_source VARCHAR(250);
