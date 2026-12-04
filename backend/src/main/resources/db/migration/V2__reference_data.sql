-- =====================================================================
-- PackWise : données de référence chargées au démarrage
-- (catalogue géré en base : pas de rôle administrateur ce semestre)
-- =====================================================================

INSERT INTO category (name, icon, sort_order) VALUES
 ('Vêtements',    '👕', 1),
 ('Chaussures',   '👟', 2),
 ('Accessoires',  '🕶️', 3),
 ('Toilette',     '🧴', 4),
 ('Électronique', '🔌', 5),
 ('Documents',    '📄', 6),
 ('Santé',        '💊', 7),
 ('Équipement',   '🎒', 8);

INSERT INTO activity (code, name, icon) VALUES
 ('RANDONNEE',         'Randonnée',         '🥾'),
 ('CAMPING',           'Camping',           '⛺'),
 ('PLAGE',             'Plage',             '🏖️'),
 ('SKI',               'Ski',               '⛷️'),
 ('VISITE_CULTURELLE', 'Visite culturelle', '🏛️');

-- Températures moyennes saisonnières (°C) : valeurs climatiques indicatives, pas une météo en temps réel.
INSERT INTO destination (code, name, flag, hemisphere, plug_type, temp_winter, temp_spring, temp_summer, temp_autumn, tips, image_theme) VALUES
 ('JP', 'Japon',      '🇯🇵', 'NORD', 'A (100 V)',     6, 14, 26, 18, 'Prévoir un adaptateur type A. Beaucoup de commerces n''acceptent que les espèces. On se déchausse dans les maisons et ryokans.', 'blossom'),
 ('IT', 'Italie',     '🇮🇹', 'NORD', 'C, F, L (230 V)', 8, 15, 27, 18, 'Tenue couvrant épaules et genoux pour les églises. Réserver les grands musées à l''avance.', 'coast'),
 ('MA', 'Maroc',      '🇲🇦', 'NORD', 'C, E (220 V)',  13, 19, 28, 21, 'Nuits froides dans le désert et l''Atlas. Prévoir des dirhams en espèces pour les souks.', 'desert'),
 ('FR', 'France',     '🇫🇷', 'NORD', 'C, E (230 V)',   5, 12, 21, 13, 'Pas d''adaptateur nécessaire pour les appareils européens.', 'countryside'),
 ('ES', 'Espagne',    '🇪🇸', 'NORD', 'C, F (230 V)',  10, 16, 27, 19, 'Les repas se prennent tard (21 h - 22 h). Forte chaleur l''été dans le sud.', 'coast'),
 ('GR', 'Grèce',      '🇬🇷', 'NORD', 'C, F (230 V)',  11, 17, 28, 20, 'Soleil intense en été : protection solaire indispensable. Ferries très demandés en août.', 'coast'),
 ('TN', 'Tunisie',    '🇹🇳', 'NORD', 'C, E (230 V)',  12, 18, 29, 22, 'Grands écarts de température dans le sud saharien. Pas d''adaptateur nécessaire.', 'desert'),
 ('IS', 'Islande',    '🇮🇸', 'NORD', 'C, F (230 V)',   0,  4, 11,  5, 'Météo très changeante : veste et pantalon imperméables. Maillot pour les sources chaudes.', 'snow'),
 ('CH', 'Suisse',     '🇨🇭', 'NORD', 'J (230 V)',      1,  9, 19, 10, 'Prises de type J : un adaptateur peut être nécessaire. Le franc suisse est la monnaie locale.', 'mountain'),
 ('CA', 'Canada',     '🇨🇦', 'NORD', 'A, B (120 V)',  -8,  7, 21,  9, 'Adaptateur type A/B nécessaire. Hivers très froids : s''habiller en couches.', 'snow'),
 ('US', 'États-Unis', '🇺🇸', 'NORD', 'A, B (120 V)',   3, 14, 25, 15, 'Autorisation ESTA obligatoire. Assurance santé fortement conseillée.', 'city'),
 ('TH', 'Thaïlande',  '🇹🇭', 'NORD', 'A, B, C, O (230 V)', 27, 30, 29, 28, 'Climat tropical, saison des pluies de mai à octobre. Répulsif anti-moustiques recommandé.', 'tropical'),
 ('BR', 'Brésil',     '🇧🇷', 'SUD',  'N, C (127/220 V)', 22, 25, 27, 24, 'Saisons inversées (hémisphère sud). Adaptateur type N conseillé.', 'tropical'),
 ('AU', 'Australie',  '🇦🇺', 'SUD',  'I (230 V)',     12, 18, 25, 19, 'Saisons inversées. Soleil très fort : chapeau et crème indispensables. Adaptateur type I.', 'coast');

-- Alternatives : item_name doit correspondre au nom de l'objet recommandé (Skills / RAG).
INSERT INTO alternative (item_name, name, description, qualities, drawback, weight_grams, icon, activity_codes) VALUES
 ('Lampe frontale', 'Petite lanterne rechargeable', 'Idéale pour le camping et la randonnée : éclaire toute la tente.', 'Compacte,Polyvalente', 'Il faut la tenir à la main pendant la marche.', 150, '🏮', 'CAMPING,RANDONNEE'),
 ('Lampe frontale', 'Lampe torche compacte', 'Parfaite pour les déplacements nocturnes.', 'Légère,Pratique', 'Moins pratique qu''une frontale pour cuisiner ou monter la tente.', 120, '🔦', 'RANDONNEE,VISITE_CULTURELLE'),
 ('Lampe frontale', 'Lampe du smartphone', 'Solution de dépannage déjà dans votre poche.', 'Gratuite,Sans poids', 'Vide rapidement la batterie du téléphone.', 0, '📱', 'VISITE_CULTURELLE'),
 ('Chaussures de randonnée', 'Baskets de trail', 'Bonne accroche sur les sentiers, plus légères que des chaussures montantes.', 'Légère,Respirante', 'Moins de maintien de la cheville sur terrain rocailleux.', 600, '👟', 'RANDONNEE'),
 ('Chaussures de randonnée', 'Chaussures de marche basses', 'Convient aux sentiers faciles et aux visites.', 'Confortable,Polyvalente', 'Pas imperméables en général.', 650, '🥿', 'RANDONNEE,VISITE_CULTURELLE'),
 ('Sac de couchage', 'Drap de sac + couverture polaire', 'Suffisant pour des nuits douces au-dessus de 15 °C.', 'Léger,Lavable', 'Insuffisant pour les nuits froides.', 700, '🛏️', 'CAMPING'),
 ('Sac de couchage', 'Location sur place', 'Beaucoup de campings et de refuges louent du couchage.', 'Sans poids,Économique', 'Disponibilité à vérifier avant le départ.', 0, '🏕️', 'CAMPING,RANDONNEE'),
 ('Tente', 'Hamac avec moustiquaire', 'Pour les nuits chaudes en forêt.', 'Léger,Compact', 'Nécessite deux arbres et ne protège pas du froid.', 900, '🌴', 'CAMPING'),
 ('Tente', 'Hébergement en refuge', 'Dormir en refuge ou en gîte évite de porter une tente.', 'Sans poids,Confortable', 'Réservation obligatoire en haute saison.', 0, '🏠', 'CAMPING,RANDONNEE'),
 ('Veste imperméable', 'Poncho de pluie', 'Couvre aussi le sac à dos.', 'Très léger,Économique', 'Peu efficace en cas de vent fort.', 150, '🧥', 'RANDONNEE,VISITE_CULTURELLE'),
 ('Veste imperméable', 'Coupe-vent déperlant', 'Protège du vent et des averses légères.', 'Compact,Respirant', 'Pas totalement imperméable sous une forte pluie.', 200, '🌬️', 'RANDONNEE,PLAGE'),
 ('Masque de ski', 'Lunettes de soleil catégorie 4', 'Protection UV maximale en altitude.', 'Légères,Polyvalentes', 'Protègent moins du vent et de la neige.', 30, '🕶️', 'SKI,RANDONNEE'),
 ('Gants de ski', 'Gants polaires + sous-gants', 'Superposition chaude pour les journées sèches.', 'Polyvalents,Légers', 'Non imperméables : à éviter par neige humide.', 120, '🧤', 'SKI'),
 ('Gourde', 'Bouteille réutilisable pliable', 'Se plie une fois vide.', 'Compacte,Légère', 'Moins robuste qu''une gourde rigide.', 40, '🧴', 'RANDONNEE,PLAGE,VISITE_CULTURELLE'),
 ('Gourde', 'Poche à eau', 'Permet de boire sans s''arrêter.', 'Pratique,Grande contenance', 'Plus difficile à nettoyer.', 180, '💧', 'RANDONNEE'),
 ('Serviette de plage', 'Paréo', 'Sert de serviette, de jupe ou de foulard.', 'Léger,Polyvalent', 'Absorbe moins bien l''eau.', 150, '🧣', 'PLAGE'),
 ('Serviette de plage', 'Serviette microfibre', 'Sèche très vite et se plie petit.', 'Compacte,Séchage rapide', 'Moins douce au toucher.', 200, '🏳️', 'PLAGE,CAMPING,RANDONNEE'),
 ('Adaptateur prise type A', 'Adaptateur universel', 'Fonctionne dans plus de 150 pays.', 'Polyvalent,Réutilisable', 'Plus encombrant qu''un adaptateur simple.', 120, '🔌', ''),
 ('Adaptateur prise type A', 'Achat sur place (konbini)', 'Les supérettes japonaises en vendent.', 'Sans poids,Disponible', 'Il faut en trouver un dès l''arrivée.', 0, '🏪', ''),
 ('Adaptateur prise type A/B', 'Adaptateur universel', 'Fonctionne dans plus de 150 pays.', 'Polyvalent,Réutilisable', 'Plus encombrant qu''un adaptateur simple.', 120, '🔌', ''),
 ('Appareil photo', 'Smartphone avec bon capteur', 'Les smartphones récents suffisent pour la plupart des photos.', 'Sans poids,Partage facile', 'Zoom et qualité de nuit limités.', 0, '📱', 'VISITE_CULTURELLE,RANDONNEE'),
 ('Batterie externe', 'Câble + chargeur rapide', 'Recharger pendant les pauses au café ou à l''hôtel.', 'Léger,Économique', 'Dépend d''une prise électrique.', 80, '⚡', ''),
 ('Bâtons de randonnée', 'Bâton télescopique unique', 'Aide dans les descentes, se range dans le sac.', 'Léger,Compact', 'Moins d''équilibre qu''une paire.', 250, '🦯', 'RANDONNEE'),
 ('Sac à dos de jour', 'Sac pliable ultra-léger', 'Se range dans la valise et se déplie pour la journée.', 'Très léger,Compact', 'Pas de dos rembourré, moins confortable chargé.', 100, '🎒', 'RANDONNEE,VISITE_CULTURELLE,PLAGE'),
 ('Crème solaire', 'Vêtements anti-UV', 'Protection sans produit à réappliquer.', 'Durable,Sans liquide', 'Ne protège pas le visage.', 150, '👕', 'PLAGE,RANDONNEE'),
 ('Réchaud de camping', 'Repas froids et lyophilisés', 'Pas de cuisson nécessaire.', 'Sans gaz,Autorisé en avion', 'Pas de repas chaud.', 0, '🥪', 'CAMPING');
