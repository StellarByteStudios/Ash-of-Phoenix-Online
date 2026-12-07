# Architektur von AoP-Online

Dieses Dokument erklärt **warum** die Anwendung so aufgebaut ist, wie sie aufgebaut ist - nicht
nur **was** gebaut wurde. Für die reine Code-Struktur siehe die Javadoc-Kommentare in den
jeweiligen Klassen.

## Inhaltsverzeichnis

1. [Grundprinzip: Server-seitiges Rendering statt Single-Page-Application](#1)
2. [Technologiewahl: Java/Spring Boot/Gradle](#2)
3. [Datenmodell](#3)
4. [Schichtenarchitektur](#4)
5. [Template-Technik (Thymeleaf)](#5)
6. [Sicherheit](#6)
7. [Rich-Text-Sicherheit (CKEditor + Sanitizing)](#7)
8. [CKEditor-Integration](#8)
9. [LaTeX in Fließtext vs. Charakterbogen-PDF](#9)
10. [Icon-/Tag-System](#10)
11. [Tabellenfilter](#11)
12. [DM/Player-View](#12)
13. [Mehrsprachigkeit (i18n)](#13)
14. [Suche](#14)
15. [Bild-Uploads](#15)
16. [Testarchitektur](#16)
17. [Deployment-Überlegungen](#17)

---

<a name="1"></a>
## 1. Grundprinzip: Server-seitiges Rendering statt Single-Page-Application

**Entscheidung:** Thymeleaf (serverseitiges HTML-Rendering) statt React/Vue/Angular + REST-API.

**Begründung:**
- Die Aufgabenstellung fordert explizit *echte, einzeln ladbare Unterseiten* ("nicht alles auf
  einer Seite", "Kapitel sollen eigene Unterseiten bekommen") - das ist der Normalfall für
  serverseitiges Rendering und erfordert bei einer SPA zusätzlichen Aufwand (Client-Routing,
  Server-Side-Rendering/Hydration für SEO, …) ohne echten Mehrwert für dieses Projekt.
- Zielumgebung ist ein Raspberry Pi mit begrenzten Ressourcen - ein zusätzlicher Node/Vite-Build-
  und Deployment-Prozess für ein separates Frontend wäre zusätzliche Komplexität ohne Nutzen.
- Spring Security lässt sich pfadbasiert (`/editor/**`) sehr einfach konfigurieren, wenn der
  Server selbst die Seiten ausliefert - bei einer SPA müsste Autorisierung zusätzlich im Client
  nachgebildet werden (nur kosmetisch, da die eigentliche Durchsetzung ohnehin serverseitig
  erfolgen muss).
- Die Inhalte sind zu großen Teilen Text + Tabellen (siehe Dokumentenanalyse) - klassische,
  dokumentenlastige Inhalte, für die serverseitiges Rendering historisch entwickelt wurde.

**Kompromiss:** Interaktive Elemente (Tabellenfilter, LaTeX-Vorschau, Rich-Text-Editor) werden
gezielt mit Vanilla-JavaScript "progressiv" nachgerüstet (progressive enhancement) - ohne
JavaScript bleibt die Seite lesbar, mit JavaScript wird sie komfortabler.

---

<a name="2"></a>
## 2. Technologiewahl: Java / Spring Boot / Gradle

- **Java 21 (LTS):** Records (genutzt für alle DTOs, siehe `dto`-Paket), Pattern Matching,
  Text Blocks (genutzt u.a. in `InlineTagResolverService` und `CharacterSheetController` für
  mehrzeiliges HTML/LaTeX) - moderner, lesbarerer Code als mit älteren LTS-Versionen.
- **Spring Boot 3.3:** Größtes Java-Web-Ökosystem, exzellente Dokumentation, direkte Unterstützung
  für alles, was gebraucht wird (Security, JPA, Thymeleaf, Validation) ohne Fremdintegrationen.
- **Gradle statt Maven:** Kotlin-DSL-Build-Skripte sind kompakter und IDE-freundlicher als
  Maven-XML; das Plugin-Ökosystem für SCSS-Kompilierung (siehe `docs/SCSS_PIPELINE.md`) ist für
  Gradle ausgereifter nutzbar.

---

<a name="3"></a>
## 3. Datenmodell

```
Chapter (Baumstruktur: parent/children, slug/slugPath, visibility, structuralOnly)
   │
   ├── PageContent (1:n, EIN Eintrag pro Sprache = "locale") - der eigentliche HEAD-Inhalt
   │
   ├── PageVersion (1:n) - historische Schnappschüsse VOR jeder Überschreibung von PageContent
   │
   └── DataTable (1:n) - strukturierte, filter-/sortierbare Tabellen (Spalten+Zeilen als JSON)

Tag - wiederverwendbare Icon-Referenzen (BURN, POISON, ARMOR, ...), referenziert ein Chapter
      als Sprungziel

EditorAccount - echte Benutzerkonten NUR für Bearbeitungsrechte (Spring Security)
```

**Warum Chapter (Struktur) und PageContent (Inhalt) trennen?**
Damit derselbe Baum mehrsprachig befüllt werden kann (siehe Abschnitt 13), ohne die Baumstruktur
zu duplizieren. Ein Kapitel "existiert" unabhängig davon, ob für eine bestimmte Sprache bereits
ein Text vorliegt.

**Warum eine separate PageVersion-Tabelle statt z.B. Hibernate Envers?**
Envers ist mächtig, aber für den hier geforderten einfachen Anwendungsfall
("Wikipedia-artige Versionshistorie") overkill und bringt eigene Lernkurve/Overhead mit. Eine
simple, selbst geschriebene Snapshot-Tabelle ist leichter nachvollziehbar - was explizit als Ziel
("umfangreiche Kommentare, damit ich als Mensch gut nachvollziehen kann") genannt wurde.

**Warum DataTable als JSON statt eines starren relationalen Schemas pro Tabellentyp?**
Die Dokumentenanalyse (siehe `docs/CONTENT_MIGRATION.md`) hat ergeben, dass unterschiedliche
Tabellenarten (Waffen, Tränke, Zauber, Monsterwerte) **unterschiedliche Spaltenanzahlen und
-bedeutungen** haben. Ein generisches Spalten/Zeilen-als-JSON-Modell erlaubt es, für jede
Tabellenart im Editor die passenden Spalten zu definieren, ohne für jede neue Tabellenart eine
Schemaänderung (neue Flyway-Migration + neue Entity-Klasse) vornehmen zu müssen. Der Preis dafür:
keine SQL-seitige Validierung einzelner Zellwerte - das wird daher in `DataTableService` (noch zu
implementieren, siehe Meilensteinplan) auf Anwendungsebene geprüft.

---

<a name="4"></a>
## 4. Schichtenarchitektur

```
web (Controller, Thymeleaf-Templates)
   │   verwendet NUR Services + DTOs, NIE Repositories oder Entitäten direkt
   ▼
service (Fachlogik: Navigation, Sanitizing, Tag-Auflösung, Editing, Suche, LaTeX-Rendering)
   │   verwendet Repositories, wandelt Entitäten in DTOs um
   ▼
repository (Spring-Data-JPA-Interfaces, reiner Datenzugriff, KEINE Fachlogik)
   │
   ▼
domain (JPA-Entitäten - "dumm", kennen nur sich selbst, keine Abhängigkeit nach oben)
```

Diese Regel wird NICHT nur durch Konvention, sondern durch einen automatisierten Test erzwungen:
`architecture/LayeredArchitectureTest.java` (ArchUnit) schlägt fehl, sobald z.B. ein Controller
versehentlich direkt ein Repository injiziert.

**Warum Controller nur DTOs (nicht Entities) ans Template reichen** (siehe `dto`-Paket):
1. Vermeidet `LazyInitializationException` durch Zugriff auf lazy-geladene Collections außerhalb
   der Transaktion (Thymeleaf rendert NACH Rückkehr aus dem Controller/Service).
2. Der dem Besucher gezeigte Baum unterscheidet sich vom gespeicherten Baum (DM-Filterung) -
   die DTOs sind bereits "fertig gefiltert", das Template muss keine Sichtbarkeitslogik kennen.
3. Entkoppelt das Datenbankschema von der HTML-Struktur - eine spätere Schemaänderung muss nicht
   zwingend alle Templates berühren.

---

<a name="5"></a>
## 5. Template-Technik (Thymeleaf)

Statt einer zusätzlichen Bibliothek wie `thymeleaf-layout-dialect` wird das seit Thymeleaf 3.1
native Feature "parametrisierte Fragmente" genutzt (siehe `layout/base.html` sowie jede Seite
unter `templates/pages/`): Eine Seite ruft
`th:replace="~{layout/base :: layout(${titel}, ~{::section})}"` auf und übergibt dabei ihren
eigenen `<section>`-Inhalt als Platzhalter. Das hält die Abhängigkeitsliste klein und die Technik
komplett innerhalb des offiziellen Thymeleaf-Funktionsumfangs.

Die rekursive Navigationsleiste (`fragments/sidebar.html`) nutzt eine selbstreferenzierende
Fragment-Definition (ein Fragment ruft sich über `th:replace="~{this :: navItems(...)}"` selbst
erneut auf) - das ist der Standardweg, beliebig tief verschachtelte Bäume (Rassen → Elfen →
Mondelfen) in Thymeleaf abzubilden, ohne die Verschachtelungstiefe im Code hart zu codieren.

---

<a name="6"></a>
## 6. Sicherheit

- **Lesen ist immer öffentlich** (keine Benutzerkonten für Spieler nötig) - nur `/editor/**` ist
  durch Spring Security (Formular-Login, BCrypt-Passwort-Hashes) geschützt.
- **"Defense in depth":** Zugriffsschutz ist sowohl in `SecurityConfig` (URL-basiert) als auch
  zusätzlich per `@PreAuthorize` auf den Controllern selbst hinterlegt - ein versehentlich
  geänderter URL-Pattern-Eintrag in `SecurityConfig` würde dadurch NICHT automatisch alle
  Schreibzugriffe öffnen.
- **Kein hart codiertes Administrator-Passwort:** `InitialAdminSeeder` legt beim allerersten
  Start ein Konto NUR aus Umgebungsvariablen an (siehe Javadoc dort) - kein Passwort-Hash landet
  in einer Git-eingecheckten SQL-Datei.
- **CSRF-Schutz:** ist mit Spring Security + klassischen HTML-`<form>`-Submits standardmäßig
  aktiv (Spring Security erzeugt automatisch ein verstecktes CSRF-Token-Feld über den
  Thymeleaf-Spring-Security-Dialekt).

---

<a name="7"></a>
## 7. Rich-Text-Sicherheit (CKEditor + Sanitizing)

Jede Bearbeitung durchläuft **serverseitig beim Speichern** `RichTextSanitizationService`
(Jsoup-Safelist). Das ist die einzige Stelle im System, an der entschieden wird, welches HTML
als "sicher genug" gilt, um später ungeprüft per `th:utext` ausgegeben zu werden. Siehe die
ausführliche Begründung direkt im Javadoc der Klasse.

---

<a name="8"></a>
## 8. CKEditor-Integration

CKEditor 5 wird NICHT über ein öffentliches CDN eingebunden, sondern als **selbst gehosteter,
individuell zusammengestellter Build** erwartet (unter
`src/main/resources/static/js/vendor/ckeditor5/`). Gründe:
1. **Offline-Fähigkeit/Robustheit:** Ein Raspberry-Pi-Hobby-Server soll nicht von der
   Verfügbarkeit eines fremden CDNs abhängen.
2. **Eigenes Plugin für Formelnotation:** Damit Editoren LaTeX-Formeln direkt im Rich-Text-Editor
   einfügen können (dargestellt via KaTeX, siehe Abschnitt 9), wird das offizielle
   `@ckeditor/ckeditor5-math`-Plugin benötigt - das erfordert ohnehin einen eigenen
   Build-Schritt (CKEditor 5 erlaubt seit Version 36 "Custom Builds" nur noch über deren eigene
   Online-Build-Oberfläche oder einen eigenen Build mit `@ckeditor/ckeditor5-package-generator` /
   Vite). Diese Build-Pipeline ist NICHT Teil dieses Repositories, da sie ein eigenständiges
   Node-Projekt ist (siehe `tools/` für einen Platzhalter-Ordner mit Anleitung).

`static/js/richtext-editor-init.js` ersetzt das `<textarea>` NUR, falls `ClassicEditor` global
verfügbar ist (progressive enhancement) - fehlt der CKEditor-Build, bleibt ein normales,
funktionierendes Textfeld übrig.

---

<a name="9"></a>
## 9. LaTeX in Fließtext vs. Charakterbogen-PDF

Die Aufgabenstellung nennt LaTeX an ZWEI unterschiedlichen Stellen, die hier bewusst mit
unterschiedlichen Mechanismen gelöst werden:

| | Formelnotation IM Fließtext (z.B. "Schaden: `\(2W6+3\)`") | Ganzer Charakterbogen als PDF |
|---|---|---|
| Mechanismus | **KaTeX** (clientseitiges JavaScript) | **echte LaTeX-Distribution (TeXLive)**, serverseitig |
| Wo? | `static/js/render-math.js`, eingebunden in `layout/base.html` | `LatexRenderingService` + `CharacterSheetController` |
| Warum? | Schnell, kein Server-Rundtrip, reicht für einzelne Formelausdrücke | Charakterbögen brauchen echtes Seitenlayout (Tabellen, Kopf-/Fußzeilen, mehrseitige Dokumente) - das kann KaTeX NICHT, eine komplette LaTeX-Engine schon |

Sicherheitsmaßnahmen für das serverseitige LaTeX-Rendering sind ausführlich im Javadoc von
`LatexRenderingService` dokumentiert (kein `\write18`-Shell-Escape, Timeout, isoliertes
Temp-Verzeichnis pro Anfrage).

---

<a name="10"></a>
## 10. Icon-/Tag-System

Ein Editor schreibt im Fließtext einen stabilen Kurzcode (`[[tag:BURN]]`), der beim ANZEIGEN
(nicht beim Speichern!) durch `InlineTagResolverService` in Icon + Link auf das aktuelle
Zielkapitel aufgelöst wird. Dadurch bleibt ein Verweis auch dann korrekt, wenn das Zielkapitel
später umbenannt oder verschoben wird (nur der `Tag`-Datensatz muss aktualisiert werden, nicht
jede einzelne Textstelle, die auf den Effekt verweist).

---

<a name="11"></a>
## 11. Tabellenfilter

Siehe Design-Entscheidung im Javadoc von `DataTable`. Die eigentliche Filter-/Sortierlogik läuft
bewusst **client-seitig in Vanilla-JavaScript** (`static/js/table-filter.js`):
- Die komplette Tabelle liegt bereits beim ersten Laden vollständig im HTML (gut für Lesbarkeit
  ohne JavaScript und für die Suchmaschinenindexierung/Textsuche).
- Bei den zu erwartenden Tabellengrößen (zweistellige bis niedrige dreistellige Zeilenzahl pro
  Tabelle) ist eine serverseitige Filter-API unnötiger Mehraufwand.

---

<a name="12"></a>
## 12. DM/Player-View

**Bewusste Entscheidung GEGEN echte Benutzerkonten für Spieler:** Die Aufgabenstellung beschreibt
eine Heimrunden-Situation (eine Gruppe, ein Spielleiter) - ein vollständiges
Mehrbenutzer-Rechtesystem mit Registrierung wäre unverhältnismäßiger Aufwand. Stattdessen:
- `Visibility` (PLAYER / DM_ONLY) pro Kapitel.
- Der Ansichtsmodus ("sehe ich DM-Inhalte?") liegt als einfaches Flag in der HTTP-Session
  (`ViewModeSupport`), aktiviert über eine gemeinsame, gehashte Kennung (NICHT Teil von Spring
  Security - siehe Javadoc von `ViewModeController`).
- Eingeloggte Editoren sehen automatisch IMMER alles (siehe `ViewModeSupport.isDmModeActive`).
- DM-only-Kapitel werden Spielern gegenüber als **404, nicht 403** ausgeliefert (siehe
  `ChapterContentService`) - ein Spieler soll nicht einmal erfahren, DASS es diese Seite gibt.

---

<a name="13"></a>
## 13. Mehrsprachigkeit (i18n)

Zwei UNABHÄNGIGE Mechanismen (siehe `I18nConfig`):
1. **UI-Texte** (Buttons, Labels): klassische Spring-`messages_xx.properties`-Dateien.
2. **Inhaltstexte:** `PageContent` existiert pro Kapitel einmal JE SPRACHE. Fehlt eine
   Übersetzung, fällt `ChapterContentService` automatisch auf Deutsch zurück und zeigt einen
   Hinweisbanner (`page.usingFallbackLocale`).

Um später eine neue Sprache zu ergänzen, ist AM DATENMODELL NICHTS zu ändern - nur neue
`messages_xx.properties` sowie (nach und nach) neue `PageContent`-Zeilen.

---

<a name="14"></a>
## 14. Suche

**Milestone 1 (aktueller Stand):** einfache `LIKE`-Abfrage über Titel und HTML-Text
(`PageContentRepository.searchByTerm`) - funktioniert identisch auf H2 (Tests) und PostgreSQL
(Produktion), ist aber weder besonders performant noch nach Relevanz sortiert.

**Vorgesehener Ausbau (siehe Entwicklungsplan):** PostgreSQL-Volltextsuche (`tsvector`-Spalte +
GIN-Index + `ts_rank` für Relevanz-Sortierung). Das ist ein reiner Service-/Repository-interner
Austausch - `SearchController` und das Template `search-results.html` müssten dafür NICHT
geändert werden (sauber geschnittene Schicht zahlt sich hier aus).

---

<a name="15"></a>
## 15. Bild-Uploads

Bilder werden im lokalen Dateisystem des Raspberry Pi abgelegt (siehe Aufgabenstellung), NICHT
in der Datenbank (`WebConfig` bindet das konfigurierte Verzeichnis unter `/uploads/**` ein). Das
hält die Datenbank klein und schnell zu sichern (reines `pg_dump` ohne große Binärdaten).

---

<a name="16"></a>
## 16. Testarchitektur

| Ebene | Werkzeug | Beispiel | Zweck |
|---|---|---|---|
| Unit | JUnit 5 + Mockito + AssertJ | `NavigationServiceTest`, `RichTextSanitizationServiceTest` | Einzelne Klassen OHNE Spring-Kontext, OHNE Datenbank - schnell, isoliert |
| Web-Schicht | `@WebMvcTest` + MockMvc | `PageControllerWebMvcTest` | HTTP-/Rendering-Verhalten EINES Controllers, Services gemockt |
| Architektur | ArchUnit | `LayeredArchitectureTest` | Erzwingt die Schichtenregeln automatisiert bei jedem Testlauf |
| Integration | `@SpringBootTest` + Testcontainers (echtes PostgreSQL) | `ChapterContentIntegrationTest` | Prüft Flyway-Migrationen + echten SQL-Dialekt |
| Integration (schnell) | `@SpringBootTest` + H2 | `SecurityIntegrationTest` | Prüft Zugriffsschutz ohne Docker-Abhängigkeit |
| Ende-zu-Ende | HtmlUnit (statt Selenium) | `EndToEndNavigationHtmlUnitTest` | Simuliert einen Browser gegen die VOLLSTÄNDIG gestartete Anwendung |

**Warum HtmlUnit statt Selenium/Playwright für die E2E-Tests?** Ein echter Browser (Chrome via
Selenium) ist für einen Raspberry-Pi-tauglichen, ressourcenschonenden CI-Lauf unverhältnismäßig
schwergewichtig. HtmlUnit ist ein headless, in Java eingebetteter Browser-Motor, der echtes
gerendertes HTML/Links prüft, ohne einen vollständigen Chromium-Prozess zu benötigen.

---

<a name="17"></a>
## 17. Deployment-Überlegungen

Siehe `docs/DEPLOYMENT.md` für die vollständige Anleitung. Kernpunkte:
- Multi-Stage-Dockerfile (Build-Stage mit Gradle, Laufzeit-Stage mit JRE + TeXLive).
- Eigenes Docker-Netzwerk `proxyweb` (extern, bereits vorhanden) für die Kommunikation mit dem
  bestehenden nginx; EIN WEITERES, rein internes Netzwerk ausschließlich zwischen Anwendung und
  eigener PostgreSQL-Datenbank (die Datenbank ist NICHT im `proxyweb`-Netz, also von außen bzw.
  von anderen Containern am Proxy aus nicht erreichbar).
- `ddl-auto: validate`: Hibernate darf das Schema NIE eigenständig verändern - jede
  Schemaänderung läuft nachvollziehbar über eine neue, nummerierte Flyway-Migration.
