# Entwicklungsplan

Status-Legende: ✅ erledigt · 🚧 Grundgerüst vorhanden, nicht abschließend geprüft · ⬜ offen

## M0 – Projekt-Grundgerüst
✅ Gradle-Projektstruktur (Kotlin DSL), Paketaufteilung (`domain`/`repository`/`service`/`web`/
`dto`/`config`/`security`), Dockerfile, `docker-compose.example.yml`, `.gitignore`.

## M1 – Datenmodell & Persistenz
✅ Entitäten (`Chapter`, `PageContent`, `PageVersion`, `Tag`, `DataTable`, `EditorAccount`),
Spring-Data-Repositories, Flyway-Migrationen V1-V3 inkl. des vollständigen, in der
Aufgabenstellung vorgegebenen Navigationsgerüsts als Seed-Daten.
⬜ Produktionsreife Validierung der `DataTable`-JSON-Struktur beim Speichern (aktuell nur beim
Lesen über Jackson geparst) - geplanter `DataTableService` mit Schema-Validierung.

## M2 – Grundlegendes Rendering
✅ Thymeleaf-Layout (Wikipedia-artiger Rahmen), rekursive Navigationsleiste, generische
Kapitelseite inkl. Breadcrumbs, strukturierter Tabellen und Icon-Auflösung.
🚧 Darstellung wurde NICHT in einem echten Browser geprüft (siehe
`docs/BEKANNTE_EINSCHRAENKUNGEN.md`).

## M3 – SCSS/Optik
✅ Variablen-/Basis-/Layout-/Komponenten-SCSS (Mobile-First), Gradle-Integration der
SCSS-Kompilierung, 8 Beispiel-Icons (Flamme, Gifttrank, Kettenhemd, Ein-/Zweihand, Blutung,
Gefrieren, Betäubung).

## M4 – Authentifizierung & Rollen
✅ Spring-Security-Konfiguration, Editor-Login, `InitialAdminSeeder` (Bootstrap ohne
Hardcoded-Passwort), DM/Player-Ansichtsumschaltung per gemeinsamer Kennung.
⬜ Passwort-Änderung/Benutzerverwaltung im Browser (aktuell nur über Datenbank-Zugriff möglich).

## M5 – Content-Editor
✅ Rich-Text-Editor-Formular inkl. Versionshistorie beim Speichern, Formular zum Anlegen neuer
Kapitel.
⬜ Tatsächliche CKEditor-5-Build-Integration (Node/Vite-Build mit Mathe-Plugin) - siehe
`docs/ARCHITECTURE.md` Abschnitt 8; aktuell nur als funktionierendes `<textarea>`-Fallback aktiv.
⬜ Bild-Upload-Dialog im Editor (Backend-Verzeichnisbindung ist vorbereitet, siehe `WebConfig`,
aber noch kein Upload-Endpunkt/UI).

## M6 – Tabellenfilter
✅ `table-filter.js` (Sortierung + Mehrfachfilter), eine Beispieltabelle (Waffen) als Seed-Daten.

## M7 – Icon-/Tag-System
✅ `Tag`-Entität, `InlineTagResolverService`, acht vorbelegte Effekt-Tags.

## M8 – Verlinkung & Suche
✅ Suchseite + einfache LIKE-basierte Suche.
⬜ Ausbau auf PostgreSQL-Volltextsuche (`tsvector`/`ts_rank`), siehe `docs/ARCHITECTURE.md`
Abschnitt 14.

## M9 – Mehrsprachigkeit
✅ Infrastruktur (Session-Locale, `messages_de/en.properties`, Fallback-Mechanismus in
`ChapterContentService`). Es existieren bewusst (noch) keine englischen Inhaltstexte.

## M10 – Charakterbogen-Editor (LaTeX → PDF)
✅ `LatexRenderingService` (ProcessBuilder-basierte `pdflatex`-Kompilierung inkl.
Sicherheitsmaßnahmen), `CharacterSheetController`, Editor-Seite mit Live-Vorschau.
⬜ Vorlagen für die tatsächlichen Charakterbogen-/Hilfsbogen-Layouts (siehe
`Character-Sheet.docx`/`Hilfsbogen für DM.docx`) als fertige LaTeX-Dokumentklassen nachbilden.

## M11 – Content-Migration
🚧 Analyse abgeschlossen (siehe `docs/CONTENT_MIGRATION.md`), Navigationsgerüst steht.
⬜ Tatsächliche Textübernahme aus den Vorlagen-Dokumenten (bewusst NICHT automatisiert, siehe
dortige Begründung).

## M12 – Tests
✅ Unit-Tests (Service-Schicht), Web-Schicht-Test (`@WebMvcTest`), Architektur-Test (ArchUnit),
Integrationstests (Testcontainers-PostgreSQL + schneller H2-Security-Test), ein
Ende-zu-Ende-Test (HtmlUnit), ein Anwendungskontext-Smoke-Test.
⬜ **Keiner dieser Tests wurde in dieser Umgebung tatsächlich ausgeführt** (siehe
`docs/BEKANNTE_EINSCHRAENKUNGEN.md`) - das ist der nächste, zwingend notwendige Schritt, bevor
mit den übrigen offenen Punkten fortgefahren wird.

## M13 – Dokumentation
✅ `README.md`, `docs/ARCHITECTURE.md`, `docs/SCSS_PIPELINE.md`, `docs/CONTENT_MIGRATION.md`,
`docs/DEPLOYMENT.md`, dieser Entwicklungsplan, umfangreiche Javadoc-/Inline-Kommentare im
gesamten Code.

## M14 – Deployment auf dem Raspberry Pi
🚧 Dockerfile + Beispiel-Compose-Datei + `docs/DEPLOYMENT.md` liegen vor, wurden aber **nicht**
auf echter Raspberry-Pi-Hardware getestet.

---

## Empfohlene nächste Schritte (in dieser Reihenfolge)

1. **Lokal (mit vollem Internetzugriff) kompilieren und die komplette Testsuite ausführen** -
   siehe `docs/BEKANNTE_EINSCHRAENKUNGEN.md` für den genauen Befehl. Alle hier gefundenen Fehler
   beheben.
2. CKEditor-5-Build (M5) erstellen und einbinden.
3. Mit dem eigentlichen Regelwerksautor die DM/Player-Sichtbarkeits-Vorbelegung (siehe
   `docs/CONTENT_MIGRATION.md`, Abschnitt 4) durchgehen und bei Bedarf anpassen.
4. Inhalte Kapitel für Kapitel aus den Vorlagen-Dokumenten übernehmen (M11).
5. Auf echter Raspberry-Pi-Hardware deployen (M14) und mit der Spielgruppe testen.
