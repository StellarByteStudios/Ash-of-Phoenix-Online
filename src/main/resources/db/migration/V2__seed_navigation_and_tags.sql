-- ================================================================================================
-- AoP-Online – Seed-Daten: Navigationsgerüst
-- ------------------------------------------------------------------------------------------------
-- Bildet EXAKT die in der Aufgabenstellung vorgegebene Kapitelstruktur als leeres Gerüst ab.
-- Die eigentlichen Fließtexte fehlen hier bewusst (Platzhalter "noch zu befüllen") - das Einlesen
-- der realen Inhalte aus den Word/LibreOffice-Vorlagen ist ein EIGENES Folge-Milestone
-- (siehe docs/CONTENT_MIGRATION.md und tools/content-import), da es eine inhaltliche Prüfung durch
-- den Regelwerksautor erfordert und nicht blind automatisiert werden sollte.
--
-- Sichtbarkeits-Hinweis: "kreaturen-und-sonstige-wesen", "npcs" sowie "gegenstaende/fallen" wurden
-- HIER BEISPIELHAFT als DM_ONLY vorbelegt (typische Spielleiter-Geheiminformationen wie
-- Monsterwerte/Fallen-Mechanik). Dies ist lediglich ein sinnvoller Startwert - die endgültige
-- Einstufung jeder Seite obliegt dem Regelwerksautor und kann jederzeit im Editor geändert werden.
-- ================================================================================================

-- Hilfsfunktion (als wiederkehrendes Muster): INSERT ... parent per Subquery auf slug_path.
-- Damit ist die Reihenfolge der INSERTs unabhängig von konkreten IDs - robust gegenüber
-- künftigen manuellen Ergänzungen.

-- ---------- 1. Grundmechaniken ----------
INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('grundmechaniken', 'grundmechaniken', NULL, 0, 'PLAYER', TRUE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('geld', 'grundmechaniken/geld', (SELECT id FROM chapter WHERE slug_path='grundmechaniken'), 0, 'PLAYER', FALSE),
 ('kampfsystem', 'grundmechaniken/kampfsystem', (SELECT id FROM chapter WHERE slug_path='grundmechaniken'), 1, 'PLAYER', TRUE),
 ('waffen-grundlagen', 'grundmechaniken/waffen-grundlagen', (SELECT id FROM chapter WHERE slug_path='grundmechaniken'), 2, 'PLAYER', FALSE),
 ('resistenzen-und-immunitaeten', 'grundmechaniken/resistenzen-und-immunitaeten', (SELECT id FROM chapter WHERE slug_path='grundmechaniken'), 3, 'PLAYER', FALSE),
 ('ohnmacht-und-tod', 'grundmechaniken/ohnmacht-und-tod', (SELECT id FROM chapter WHERE slug_path='grundmechaniken'), 4, 'PLAYER', FALSE),
 ('zusatzeffekte', 'grundmechaniken/zusatzeffekte', (SELECT id FROM chapter WHERE slug_path='grundmechaniken'), 5, 'PLAYER', TRUE),
 ('skillthrows', 'grundmechaniken/skillthrows', (SELECT id FROM chapter WHERE slug_path='grundmechaniken'), 6, 'PLAYER', TRUE),
 ('reisen', 'grundmechaniken/reisen', (SELECT id FROM chapter WHERE slug_path='grundmechaniken'), 7, 'PLAYER', TRUE),
 ('leveln', 'grundmechaniken/leveln', (SELECT id FROM chapter WHERE slug_path='grundmechaniken'), 8, 'PLAYER', FALSE),
 ('inventar', 'grundmechaniken/inventar', (SELECT id FROM chapter WHERE slug_path='grundmechaniken'), 9, 'PLAYER', FALSE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('aktionen', 'grundmechaniken/kampfsystem/aktionen', (SELECT id FROM chapter WHERE slug_path='grundmechaniken/kampfsystem'), 0, 'PLAYER', FALSE),
 ('trefferwuerfe', 'grundmechaniken/kampfsystem/trefferwuerfe', (SELECT id FROM chapter WHERE slug_path='grundmechaniken/kampfsystem'), 1, 'PLAYER', FALSE),
 ('schaden', 'grundmechaniken/kampfsystem/schaden', (SELECT id FROM chapter WHERE slug_path='grundmechaniken/kampfsystem'), 2, 'PLAYER', FALSE),
 ('waffenloser-angriff', 'grundmechaniken/kampfsystem/waffenloser-angriff', (SELECT id FROM chapter WHERE slug_path='grundmechaniken/kampfsystem'), 3, 'PLAYER', FALSE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('rettungswuerfe', 'grundmechaniken/zusatzeffekte/rettungswuerfe', (SELECT id FROM chapter WHERE slug_path='grundmechaniken/zusatzeffekte'), 0, 'PLAYER', FALSE),
 ('verbrennung', 'grundmechaniken/zusatzeffekte/verbrennung', (SELECT id FROM chapter WHERE slug_path='grundmechaniken/zusatzeffekte'), 1, 'PLAYER', FALSE),
 ('gift', 'grundmechaniken/zusatzeffekte/gift', (SELECT id FROM chapter WHERE slug_path='grundmechaniken/zusatzeffekte'), 2, 'PLAYER', FALSE),
 ('blutung', 'grundmechaniken/zusatzeffekte/blutung', (SELECT id FROM chapter WHERE slug_path='grundmechaniken/zusatzeffekte'), 3, 'PLAYER', FALSE),
 ('gefrieren', 'grundmechaniken/zusatzeffekte/gefrieren', (SELECT id FROM chapter WHERE slug_path='grundmechaniken/zusatzeffekte'), 4, 'PLAYER', FALSE),
 ('laehmung', 'grundmechaniken/zusatzeffekte/laehmung', (SELECT id FROM chapter WHERE slug_path='grundmechaniken/zusatzeffekte'), 5, 'PLAYER', FALSE),
 ('stun', 'grundmechaniken/zusatzeffekte/stun', (SELECT id FROM chapter WHERE slug_path='grundmechaniken/zusatzeffekte'), 6, 'PLAYER', FALSE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('vor-und-nachteilswuerfe', 'grundmechaniken/skillthrows/vor-und-nachteilswuerfe', (SELECT id FROM chapter WHERE slug_path='grundmechaniken/skillthrows'), 0, 'PLAYER', FALSE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('schlaf', 'grundmechaniken/reisen/schlaf', (SELECT id FROM chapter WHERE slug_path='grundmechaniken/reisen'), 0, 'PLAYER', FALSE),
 ('essen', 'grundmechaniken/reisen/essen', (SELECT id FROM chapter WHERE slug_path='grundmechaniken/reisen'), 1, 'PLAYER', FALSE);

-- ---------- 2. Attribute / Charaktererstellung / Charakterbogen ----------
INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('attribute', 'attribute', NULL, 1, 'PLAYER', FALSE),
 ('charaktererstellung', 'charaktererstellung', NULL, 2, 'PLAYER', FALSE),
 ('charakterbogen', 'charakterbogen', NULL, 3, 'PLAYER', TRUE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('zauberbuch', 'charakterbogen/zauberbuch', (SELECT id FROM chapter WHERE slug_path='charakterbogen'), 0, 'PLAYER', FALSE),
 ('kraeutersaeckchen', 'charakterbogen/kraeutersaeckchen', (SELECT id FROM chapter WHERE slug_path='charakterbogen'), 1, 'PLAYER', FALSE);

-- ---------- 3. Rassen ----------
INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('rassen', 'rassen', NULL, 4, 'PLAYER', TRUE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('elfen', 'rassen/elfen', (SELECT id FROM chapter WHERE slug_path='rassen'), 0, 'PLAYER', TRUE),
 ('halblinge', 'rassen/halblinge', (SELECT id FROM chapter WHERE slug_path='rassen'), 1, 'PLAYER', FALSE),
 ('menschen', 'rassen/menschen', (SELECT id FROM chapter WHERE slug_path='rassen'), 2, 'PLAYER', FALSE),
 ('katzenmenschen', 'rassen/katzenmenschen', (SELECT id FROM chapter WHERE slug_path='rassen'), 3, 'PLAYER', FALSE),
 ('orks', 'rassen/orks', (SELECT id FROM chapter WHERE slug_path='rassen'), 4, 'PLAYER', FALSE),
 ('vampire', 'rassen/vampire', (SELECT id FROM chapter WHERE slug_path='rassen'), 5, 'PLAYER', FALSE),
 ('zwerge', 'rassen/zwerge', (SELECT id FROM chapter WHERE slug_path='rassen'), 6, 'PLAYER', FALSE),
 ('alpha', 'rassen/alpha', (SELECT id FROM chapter WHERE slug_path='rassen'), 7, 'PLAYER', FALSE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('hochelfen', 'rassen/elfen/hochelfen', (SELECT id FROM chapter WHERE slug_path='rassen/elfen'), 0, 'PLAYER', FALSE),
 ('mondelfen', 'rassen/elfen/mondelfen', (SELECT id FROM chapter WHERE slug_path='rassen/elfen'), 1, 'PLAYER', FALSE),
 ('nacht-elfen', 'rassen/elfen/nacht-elfen', (SELECT id FROM chapter WHERE slug_path='rassen/elfen'), 2, 'PLAYER', FALSE),
 ('waldelfen', 'rassen/elfen/waldelfen', (SELECT id FROM chapter WHERE slug_path='rassen/elfen'), 3, 'PLAYER', FALSE);

-- ---------- 4. Klassen ----------
INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('klassen', 'klassen', NULL, 5, 'PLAYER', TRUE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('krieger', 'klassen/krieger', (SELECT id FROM chapter WHERE slug_path='klassen'), 0, 'PLAYER', TRUE),
 ('magier', 'klassen/magier', (SELECT id FROM chapter WHERE slug_path='klassen'), 1, 'PLAYER', FALSE),
 ('kampfmagus', 'klassen/kampfmagus', (SELECT id FROM chapter WHERE slug_path='klassen'), 2, 'PLAYER', FALSE),
 ('kleriker', 'klassen/kleriker', (SELECT id FROM chapter WHERE slug_path='klassen'), 3, 'PLAYER', TRUE),
 ('waelderer', 'klassen/waelderer', (SELECT id FROM chapter WHERE slug_path='klassen'), 4, 'PLAYER', TRUE),
 ('schurke', 'klassen/schurke', (SELECT id FROM chapter WHERE slug_path='klassen'), 5, 'PLAYER', FALSE),
 ('manatiker', 'klassen/manatiker', (SELECT id FROM chapter WHERE slug_path='klassen'), 6, 'PLAYER', TRUE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('kaempfer', 'klassen/krieger/kaempfer', (SELECT id FROM chapter WHERE slug_path='klassen/krieger'), 0, 'PLAYER', FALSE),
 ('waechter', 'klassen/krieger/waechter', (SELECT id FROM chapter WHERE slug_path='klassen/krieger'), 1, 'PLAYER', FALSE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('weg-des-lichts', 'klassen/kleriker/weg-des-lichts', (SELECT id FROM chapter WHERE slug_path='klassen/kleriker'), 0, 'PLAYER', FALSE),
 ('weg-der-dunkelheit', 'klassen/kleriker/weg-der-dunkelheit', (SELECT id FROM chapter WHERE slug_path='klassen/kleriker'), 1, 'PLAYER', FALSE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('waldlaeufer', 'klassen/waelderer/waldlaeufer', (SELECT id FROM chapter WHERE slug_path='klassen/waelderer'), 0, 'PLAYER', FALSE),
 ('schamane', 'klassen/waelderer/schamane', (SELECT id FROM chapter WHERE slug_path='klassen/waelderer'), 1, 'PLAYER', FALSE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('physio-semita', 'klassen/manatiker/physio-semita', (SELECT id FROM chapter WHERE slug_path='klassen/manatiker'), 0, 'PLAYER', FALSE),
 ('psychio-semita', 'klassen/manatiker/psychio-semita', (SELECT id FROM chapter WHERE slug_path='klassen/manatiker'), 1, 'PLAYER', FALSE);

-- ---------- 5. Lore ----------
INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('lore', 'lore', NULL, 6, 'PLAYER', TRUE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('sprachen', 'lore/sprachen', (SELECT id FROM chapter WHERE slug_path='lore'), 0, 'PLAYER', FALSE),
 ('astralebenen', 'lore/astralebenen', (SELECT id FROM chapter WHERE slug_path='lore'), 1, 'PLAYER', FALSE),
 ('magie-und-mana', 'lore/magie-und-mana', (SELECT id FROM chapter WHERE slug_path='lore'), 2, 'PLAYER', FALSE),
 ('zusaetzliche-lore', 'lore/zusaetzliche-lore', (SELECT id FROM chapter WHERE slug_path='lore'), 3, 'PLAYER', TRUE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('goetter', 'lore/zusaetzliche-lore/goetter', (SELECT id FROM chapter WHERE slug_path='lore/zusaetzliche-lore'), 0, 'PLAYER', FALSE),
 ('mythologien', 'lore/zusaetzliche-lore/mythologien', (SELECT id FROM chapter WHERE slug_path='lore/zusaetzliche-lore'), 1, 'PLAYER', TRUE),
 ('weltenaufbau-und-natur', 'lore/zusaetzliche-lore/weltenaufbau-und-natur', (SELECT id FROM chapter WHERE slug_path='lore/zusaetzliche-lore'), 2, 'PLAYER', FALSE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('menschen-mythologie', 'lore/zusaetzliche-lore/mythologien/menschen-mythologie', (SELECT id FROM chapter WHERE slug_path='lore/zusaetzliche-lore/mythologien'), 0, 'PLAYER', FALSE);

-- ---------- 6. Tränke / Gegenstände ----------
INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('traenke', 'traenke', NULL, 7, 'PLAYER', FALSE),
 ('gegenstaende', 'gegenstaende', NULL, 8, 'PLAYER', TRUE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('waffen', 'gegenstaende/waffen', (SELECT id FROM chapter WHERE slug_path='gegenstaende'), 0, 'PLAYER', FALSE),
 ('ruestung', 'gegenstaende/ruestung', (SELECT id FROM chapter WHERE slug_path='gegenstaende'), 1, 'PLAYER', FALSE),
 ('fallen', 'gegenstaende/fallen', (SELECT id FROM chapter WHERE slug_path='gegenstaende'), 2, 'DM_ONLY', FALSE),
 ('ausruestung-und-sonstige-gegenstaende', 'gegenstaende/ausruestung-und-sonstige-gegenstaende', (SELECT id FROM chapter WHERE slug_path='gegenstaende'), 3, 'PLAYER', FALSE);

-- ---------- 7. Kreaturen und sonstige Wesen (Standard: DM_ONLY, siehe Hinweis oben) ----------
INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('kreaturen-und-sonstige-wesen', 'kreaturen-und-sonstige-wesen', NULL, 9, 'DM_ONLY', TRUE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('humanoide', 'kreaturen-und-sonstige-wesen/humanoide', (SELECT id FROM chapter WHERE slug_path='kreaturen-und-sonstige-wesen'), 0, 'DM_ONLY', TRUE),
 ('tiere', 'kreaturen-und-sonstige-wesen/tiere', (SELECT id FROM chapter WHERE slug_path='kreaturen-und-sonstige-wesen'), 1, 'DM_ONLY', TRUE),
 ('mystische-geschoepfe', 'kreaturen-und-sonstige-wesen/mystische-geschoepfe', (SELECT id FROM chapter WHERE slug_path='kreaturen-und-sonstige-wesen'), 2, 'DM_ONLY', TRUE),
 ('astrale-gestalten', 'kreaturen-und-sonstige-wesen/astrale-gestalten', (SELECT id FROM chapter WHERE slug_path='kreaturen-und-sonstige-wesen'), 3, 'DM_ONLY', TRUE),
 ('drachenartige', 'kreaturen-und-sonstige-wesen/drachenartige', (SELECT id FROM chapter WHERE slug_path='kreaturen-und-sonstige-wesen'), 4, 'DM_ONLY', TRUE);

INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('drachen', 'kreaturen-und-sonstige-wesen/drachenartige/drachen', (SELECT id FROM chapter WHERE slug_path='kreaturen-und-sonstige-wesen/drachenartige'), 0, 'DM_ONLY', TRUE),
 ('drachenverwandte', 'kreaturen-und-sonstige-wesen/drachenartige/drachenverwandte', (SELECT id FROM chapter WHERE slug_path='kreaturen-und-sonstige-wesen/drachenartige'), 1, 'DM_ONLY', TRUE);

-- ---------- 8. NPCs ----------
INSERT INTO chapter (slug, slug_path, parent_id, order_index, visibility, structural_only) VALUES
 ('npcs', 'npcs', NULL, 10, 'DM_ONLY', FALSE);

-- ================================================================================================
-- Platzhalter-Seiteninhalte (deutsch) für ALLE oben angelegten Kapitel.
-- Jede Seite bekommt einen klar erkennbaren Hinweistext, damit im Betrieb sofort auffällt,
-- welche Kapitel schon echten Inhalt haben und welche noch migriert werden müssen.
-- ================================================================================================
INSERT INTO page_content (chapter_id, locale, title, body_html, updated_at, updated_by)
SELECT c.id, 'de', INITCAP(REPLACE(c.slug, '-', ' ')),
       '<p><em>Dieser Abschnitt wurde als Platzhalter angelegt und noch nicht mit Inhalt aus den '
       || 'Vorlagen-Dokumenten befüllt. Siehe docs/CONTENT_MIGRATION.md.</em></p>',
       CURRENT_TIMESTAMP, 'system-seed'
FROM chapter c;

-- Ein Beispiel wird bewusst "scharf" (mit echtem Beispieltext) ausgefüllt, um die Darstellung
-- von Tags/Icons direkt nach dem ersten Start demonstrieren zu können.
UPDATE page_content
SET title = 'Verbrennung',
    body_html = '<p>Verbrennung ist ein Zusatzeffekt, der am Ende jeder eigenen Runde Schaden '
             || 'verursacht, bis ein erfolgreicher Rettungswurf den Effekt beendet. '
             || 'Zugehöriges Icon: [[tag:BURN]]</p>'
WHERE chapter_id = (SELECT id FROM chapter WHERE slug_path = 'grundmechaniken/zusatzeffekte/verbrennung')
  AND locale = 'de';

UPDATE page_content
SET title = 'Gift',
    body_html = '<p>Gift fügt über mehrere Runden hinweg Schaden zu und kann je nach Giftstärke '
             || 'zusätzliche Effekte wie eine Schwächung der Konstitution auslösen. '
             || 'Zugehöriges Icon: [[tag:POISON]]</p>'
WHERE chapter_id = (SELECT id FROM chapter WHERE slug_path = 'grundmechaniken/zusatzeffekte/gift')
  AND locale = 'de';

-- ================================================================================================
-- Icon-Tags (siehe Aufgabenstellung: Flamme=Verbrennung, grüne Flasche=Vergiftung,
-- Kettenhemd=Rüstung, Hände=Ein-/Zweihandwaffen)
-- ================================================================================================
INSERT INTO tag (tag_key, label_de, label_en, icon_ref, target_chapter_id) VALUES
 ('BURN',     'Verbrennung', 'Burning',   'flame.svg',     (SELECT id FROM chapter WHERE slug_path = 'grundmechaniken/zusatzeffekte/verbrennung')),
 ('POISON',   'Vergiftung',  'Poisoned',  'poison-vial.svg', (SELECT id FROM chapter WHERE slug_path = 'grundmechaniken/zusatzeffekte/gift')),
 ('BLEEDING', 'Blutung',     'Bleeding',  'blood-drop.svg', (SELECT id FROM chapter WHERE slug_path = 'grundmechaniken/zusatzeffekte/blutung')),
 ('FROZEN',   'Gefrieren',   'Frozen',    'ice-crystal.svg', (SELECT id FROM chapter WHERE slug_path = 'grundmechaniken/zusatzeffekte/gefrieren')),
 ('STUN',     'Betäubt',     'Stunned',   'stun-stars.svg', (SELECT id FROM chapter WHERE slug_path = 'grundmechaniken/zusatzeffekte/stun')),
 ('ARMOR',    'Rüstung',     'Armor',     'chainmail.svg', (SELECT id FROM chapter WHERE slug_path = 'gegenstaende/ruestung')),
 ('ONE_HAND', 'Einhändig',   'One-handed','hand-one.svg',  (SELECT id FROM chapter WHERE slug_path = 'grundmechaniken/waffen-grundlagen')),
 ('TWO_HAND', 'Zweihändig',  'Two-handed','hand-two.svg',  (SELECT id FROM chapter WHERE slug_path = 'grundmechaniken/waffen-grundlagen'));
