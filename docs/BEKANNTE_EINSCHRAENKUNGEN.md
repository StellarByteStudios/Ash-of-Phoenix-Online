# Bekannte Einschränkungen dieses Entwicklungsstands

Dieses Dokument existiert, damit vollkommen klar ist, was in diesem Code-Grundgerüst geprüft
wurde und was **ausdrücklich nicht** - Transparenz hat hier Vorrang vor einem geschönten Bild
des Fortschritts.

## Was NICHT möglich war

Die Umgebung, in der dieses Grundgerüst entstanden ist, hatte **keinen Netzwerkzugriff auf Maven
Central oder die Gradle-Verteilungsserver** (nur GitHub, npm, PyPI und einige weitere Domains
waren erreichbar). Dadurch konnte:

- **kein `./gradlew build` / `./gradlew test` ausgeführt werden** - der Code wurde nicht
  kompiliert, keiner der geschriebenen Tests wurde tatsächlich ausgeführt.
- **keine Laufzeitprüfung der Thymeleaf-Templates** (fehlende/falsche Ausdrücke fallen in
  Thymeleaf oft erst beim tatsächlichen Rendern auf) stattfinden.
- **keine SCSS-Kompilierung** durchgeführt werden (korrekte Verschachtelung/Syntax wurde nur
  durch sorgfältiges manuelles Schreiben sichergestellt, nicht durch einen Compiler-Lauf
  bestätigt).
- **kein Docker-Image gebaut** werden (`docker build` benötigt ebenfalls Zugriff auf
  Paketquellen/Basis-Images in einem Umfang, der über die freigeschalteten Domains hinausgeht).

## Was DOCH geprüft wurde

- Das GitHub-Repository mit den Vorlagen-Dokumenten wurde tatsächlich geklont und mit
  `python-docx`/`odfpy` analysiert (siehe `docs/CONTENT_MIGRATION.md` für die Ergebnisse) -
  diese Daten sind real, keine Annahmen.
- Der Java-Code wurde nach bestem Wissen syntaktisch korrekt und konsistent mit den
  Spring-Boot-3.3-/Jakarta-EE-APIs geschrieben (keine javax.*-Altlasten), basierend auf
  bekannten, stabilen Mustern.
- Alle Dateien wurden auf Konsistenz zwischen Komponenten geprüft (z.B. werden alle
  Repository-Methodennamen, die ein Service aufruft, auch tatsächlich im jeweiligen
  Repository-Interface deklariert; alle in den Templates verwendeten Model-Attribute werden auch
  tatsächlich von den Controllern gesetzt).

## Konkret zu erwartende erste Fehler beim ersten echten Build (Einschätzung)

Auch bei sorgfältigem Schreiben ist bei einem Projekt dieser Größe ohne einen einzigen
Compiler-Lauf **nicht** mit einem fehlerfrei durchlaufenden ersten Build zu rechnen. Wahrscheinlich
betroffen:

1. **Lombok-Annotationsverarbeitung:** Reihenfolge/Zusammenspiel von `@Getter`/`@Setter`/
   `@NoArgsConstructor(access = AccessLevel.PROTECTED)` mit von Hand geschriebenen zusätzlichen
   Konstruktoren - Lombok generiert in der Regel korrekt dazu, sollte aber beim ersten Build
   geprüft werden.
2. **Gradle-Plugin-Versionen:** Die in `build.gradle.kts` eingetragenen Versionsnummern
   (Spring Boot 3.3.4, `io.freefair.sass-java` 8.10, ArchUnit 1.3.0, Testcontainers 1.20.1,
   HtmlUnit 4.4.0) wurden nach bestem Wissen zum Zeitpunkt der Erstellung gewählt, konnten aber
   NICHT gegen das tatsächlich zum Build-Zeitpunkt aktuelle Maven-Central-Repository geprüft
   werden - ggf. existieren inzwischen neuere Patch-/Minor-Versionen.
3. **H2-PostgreSQL-Kompatibilitätsmodus:** Die Flyway-Migrationen (insbesondere die Nutzung der
   Funktion `INITCAP()` in `V2__seed_navigation_and_tags.sql`) wurden NICHT gegen eine echte
   H2-Instanz getestet - falls `INITCAP` dort nicht unterstützt wird, muss diese eine Zeile
   angepasst werden (z.B. durch eine Java-seitige Berechnung des Platzhaltertitels statt per SQL).
4. **Thymeleaf-SpringEL-Projektionsausdrücke** (`table.columns().![key()]` in
   `content-page.html`) - diese Syntax ist nach Spezifikation korrekt, wurde aber nicht gegen eine
   echte Thymeleaf-Engine ausgeführt.

## Empfehlung

**Vor jeder Weiterentwicklung:** Dieses Projekt auf einem Rechner mit normalem Internetzugriff
(oder in Claude Code, das echten Netzwerkzugriff hat) auschecken und
`gradle wrapper --gradle-version 8.10 && ./gradlew build` ausführen. Die dabei auftretenden
(voraussichtlich wenigen, lokal begrenzten) Fehler lassen sich erfahrungsgemäß schnell beheben -
die Architektur und Struktur des Projekts sind davon nicht betroffen.
