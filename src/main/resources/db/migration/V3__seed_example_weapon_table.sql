-- ================================================================================================
-- Demonstriert das in docs/ARCHITECTURE.md beschriebene DataTable-Konzept anhand einer
-- (inhaltlich beispielhaften, NICHT aus den echten Regeln übernommenen) Waffentabelle.
-- Die Spaltennamen orientieren sich an der in den Vorlagen-Dokumenten vorgefundenen Struktur
-- ("Waffe", "Typ", "Stil", "Schaden", "Effekt", "Gew.", "Wert", "Besonderes" - siehe
-- docs/CONTENT_MIGRATION.md), die konkreten Werte sind Platzhalter.
-- ================================================================================================
INSERT INTO data_table (chapter_id, caption, order_index, columns_json, rows_json)
VALUES (
  (SELECT id FROM chapter WHERE slug_path = 'gegenstaende/waffen'),
  'Beispiel: Nahkampfwaffen (Platzhalterdaten)',
  0,
  '[
     {"key":"waffe","label":"Waffe","filterable":false,"sortable":true},
     {"key":"typ","label":"Typ","filterable":true,"sortable":true},
     {"key":"stil","label":"Stil","filterable":true,"sortable":true},
     {"key":"schaden","label":"Schaden","filterable":false,"sortable":true},
     {"key":"gewicht","label":"Gew.","filterable":false,"sortable":true}
   ]',
  '[
     {"waffe":"Kurzschwert","typ":"Schwert","stil":"Einhändig","schaden":"1W6","gewicht":"2"},
     {"waffe":"Langschwert","typ":"Schwert","stil":"Einhändig","schaden":"1W8","gewicht":"3"},
     {"waffe":"Streitkolben","typ":"Keule","stil":"Einhändig","schaden":"1W6","gewicht":"4"},
     {"waffe":"Hellebarde","typ":"Stangenwaffe","stil":"Zweihändig","schaden":"1W10","gewicht":"6"},
     {"waffe":"Großaxt","typ":"Axt","stil":"Zweihändig","schaden":"1W12","gewicht":"7"}
   ]'
);
