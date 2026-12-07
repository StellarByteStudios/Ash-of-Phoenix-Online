# Content-Import-Hilfsskripte

Diese Python-Skripte wurden genutzt, um die Vorlagen-Dokumente
(https://github.com/StellarByteStudios/Ash-of-Phoenix-Online/tree/main/Vorlagen-Dokumente) zu
analysieren (siehe docs/CONTENT_MIGRATION.md für die Ergebnisse). Sie sind bewusst als
EINFACHE, eigenständige Python-Skripte gehalten (kein Teil der Spring-Boot-Anwendung) und dienen
als Ausgangspunkt für das in docs/ENTWICKLUNGSPLAN.md (M11) beschriebene Content-Migrations-Tool.

## Voraussetzungen

```bash
pip install python-docx odfpy --break-system-packages
```

## Skripte

- `inspect_docx.py` - listet Überschriften (Formatvorlagen "Heading *") und Tabellenanzahl in
  .docx-Dateien (z.B. Character-Sheet.docx).
- `inspect_odt.py` - dasselbe für .odt-Dateien (LibreOffice-Format), inkl. Gliederungsebene je
  Überschrift.
- `summarize_odt.py` - kompakte Zusammenfassung (Anzahl Überschriften/Tabellen) je Datei.
- `top_headings.py` - listet nur die obersten 1-2 Gliederungsebenen ausgewählter Dokumente, um
  schnell einen Überblick über die reale Kapitelstruktur zu bekommen.

## Nächster Ausbauschritt

Ein echtes Importskript sollte zusätzlich:
1. Je Überschrift den nachfolgenden Fließtext (bis zur nächsten Überschrift derselben oder einer
   höheren Ebene) extrahieren und nach einfachem HTML konvertieren.
2. Tabellenzellen auslesen und als `DataTable`-JSON (siehe `DataTable`-Entity) aufbereiten.
3. Das Ergebnis NICHT direkt in die Produktionsdatenbank schreiben, sondern als Vorschlag
   (z.B. JSON-Datei) ausgeben, die anschließend manuell im Rich-Text-Editor durchgesehen und
   freigegeben wird (siehe docs/CONTENT_MIGRATION.md, Abschnitt 4 für die Begründung).
