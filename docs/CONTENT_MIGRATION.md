# Content-Migration: von Word/LibreOffice zu AoP-Online

Dieses Dokument fasst die Analyse der vorhandenen Vorlagen-Dokumente
([GitHub: Vorlagen-Dokumente](https://github.com/StellarByteStudios/Ash-of-Phoenix-Online/tree/main/Vorlagen-Dokumente))
zusammen und beschreibt, wie ihre Inhalte in die Datenbank von AoP-Online überführt werden sollen.

## 1. Vorgefundene Dokumente

| Datei | Format | Überschriften | Tabellen |
|---|---|---|---|
| Attribute und Charaktererstellung.odt | ODT | 20 | 4 |
| Die Lore.odt | ODT | 5 | 1 |
| Eigenes Zusatzlore.odt | ODT | 18 | 1 |
| Gegenstände.odt | ODT | 31 | 22 |
| Grund Mechanics.odt | ODT | 37 | 6 |
| Klassen.odt | ODT | 37 | 57 |
| Kreaturen und Sonstige Wesen.odt | ODT | 111 | 70 |
| Kräutersäckchen.odt | ODT | 10 | 4 |
| NPCs.odt | ODT | 4 | 1 |
| Rassen.odt | ODT | 12 | 12 |
| Tränkebuch (Nach Biomen).odt | ODT | 32 | 6 |
| Zauberbuch Vorlage.odt | ODT | 10 | 2 |
| Character-Sheet.docx | DOCX | - | 5 |
| Hilfsbogen für DM.docx | DOCX | - | 22 |

**Wichtigste Erkenntnis:** Die beiden Formular-Dokumente (Character-Sheet, Hilfsbogen für DM)
bestehen fast ausschließlich aus Tabellen (als Layout-Mittel für ein Papier-Formular) - das
bestätigt die Design-Entscheidung, den Charakterbogen-Editor NICHT mit demselben
CKEditor-Rich-Text-Mechanismus wie normale Kapitel umzusetzen, sondern mit einem dedizierten
LaTeX-Editor (siehe `docs/ARCHITECTURE.md`, Abschnitt 9), da ein Web-Rich-Text-Editor für so
layoutlastige, formularartige Dokumente ungeeignet wäre.

## 2. Tatsächlich vorgefundene Gliederung (Auszug)

Die automatisierte Überschriften-Analyse (siehe `inspect_odt.py`-Hilfsskript, Ergebnis unten)
bestätigt die in der Aufgabenstellung vorgegebene Struktur WEITGEHEND, zeigt aber zusätzliche
Detailtiefe, die beim eigentlichen Content-Import berücksichtigt werden sollte:

- **Klassen.odt:** Krieger → Kämpfer/Wächter; Kleriker → Weg des Lichts/Weg der Dunkelheit;
  Wälderer → Waldläufer/Schamane; Manatiker → Physio Semita/Psychio Semita - deckt sich exakt mit
  der vorgegebenen Navigationsstruktur.
- **Rassen.odt:** Elfen → Hochelfen/Mondelfen/Nacht-Elfen (Nekala)/Waldelfen; außerdem Halblinge,
  Menschen, Katzenmenschen/Nekos, Orks, Vampire, Zwerge, Alpha.
- **Gegenstände.odt:** "Waffen" gliedert sich real in Schwerter, Äxte, Dolche und Messer,
  Keulen/Kolben und Hammer, Stangen und Stöcke, Fernwaffen, Magische Waffen, Besondere Waffen -
  **feiner** als die im Seed-Gerüst aktuell angelegte einzelne "Waffen"-Seite. "Rüstung" gliedert
  sich in Körper/Schilder/Kopf/Ringe.
- **Kreaturen und Sonstige Wesen.odt:** mit 111 Überschriften das mit Abstand umfangreichste
  Dokument - zusätzlich zu den vier vorgegebenen Hauptkategorien existiert eine fünfte Kategorie
  "Boss-Charaktere" (u.a. Drachen, Basilisk, **Phönix** - passend zum Namen des Regelwerks!),
  die in der Zielstruktur sinnvoll unter "Drachenartige" bzw. als eigene Kategorie einsortiert
  werden sollte (Entscheidung liegt beim Regelwerksautor, siehe Abschnitt 4).

## 3. Was dieses Grundgerüst bereits enthält (siehe `V2__seed_navigation_and_tags.sql`)

Das komplette, in der Aufgabenstellung vorgegebene Kapitelgerüst wurde bereits als
**leere Struktur** (Navigationsbaum mit Platzhaltertexten) angelegt - jede Seite ist unter der
exakt vorgesehenen URL erreichbar (z.B. `/wiki/klassen/krieger/kaempfer`). Zwei Beispielseiten
("Verbrennung", "Gift") und eine Beispiel-Tabelle (Nahkampfwaffen) wurden testweise mit
Platzhalter-/Beispielinhalt befüllt, um die Darstellung (Icons, Tabellenfilter) direkt nach dem
ersten Start zu demonstrieren.

## 4. Was noch zu tun ist (eigenständiges Folge-Milestone)

Eine automatisierte, blinde Übernahme der Originaltexte wird **bewusst nicht** vorgenommen, weil:
- Word/LibreOffice-Formatierungen (manuelle Einrückungen, Tabs als Tabellenersatz, inkonsistente
  Formatvorlagen - siehe z.B. die doppelt vorkommenden Überschriften wie "Kämpfer:" in
  Klassen.odt) nicht 1:1 in sauberes HTML übersetzbar sind, ohne Qualitätsverlust oder falsche
  Interpretation zu riskieren.
- Die endgültige Einstufung jeder Seite als PLAYER oder DM_ONLY eine inhaltliche
  Design-Entscheidung des Regelwerksautors ist (siehe die in V2 beispielhaft vorbelegten,
  aber ausdrücklich zu überprüfenden Annahmen für "Kreaturen und sonstige Wesen", "NPCs" und
  "Fallen").

**Empfohlenes Vorgehen (nächstes Milestone):**
1. Je Dokument ein kleines Importskript (Kotlin/Java-Testklasse oder das hier bereits als Basis
   genutzte `tools/content-import`-Python-Hilfsskript) schreiben, das Überschriften + Tabellen
   ausliest und als Vorschlag (NICHT automatisch final) in die Datenbank schreibt.
2. Jede importierte Seite im neuen Rich-Text-Editor manuell durchsehen und freigeben.
3. Tabellen (siehe Abschnitt 1) in das `DataTable`-JSON-Format überführen - die Spaltenköpfe
   der Originaldokumente (z.B. "Waffe", "Typ", "Stil", "Schaden", "Effekt", "Gew.", "Wert",
   "Besonderes" bei Waffen) sind dafür bereits eine gute Vorlage für die `columns_json`-Struktur.
