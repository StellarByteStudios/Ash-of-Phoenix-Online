# Ash of Phoenix Online (AoP-Online)

Webbasierte Plattform für das selbst entwickelte Pen-&-Paper-Regelwerk "Ash of Phoenix" -
ein Wikipedia-artiges Online-Nachschlagewerk mit Spieler-/Spielleiter-Ansicht, Rich-Text-Editor,
filterbaren Tabellen und einem LaTeX-basierten Charakterbogen-Editor.

> **Projektstatus:** Architektur- und Code-Grundgerüst (siehe [docs/ENTWICKLUNGSPLAN.md](docs/ENTWICKLUNGSPLAN.md)
> für den vollständigen Meilensteinplan und den aktuellen Bearbeitungsstand). Dieses Grundgerüst
> wurde in einer Sandbox-Umgebung OHNE Zugriff auf Maven Central/Gradle-Verteilungsserver erstellt
> und daher noch nicht kompiliert/getestet - siehe [docs/BEKANNTE_EINSCHRAENKUNGEN.md](docs/BEKANNTE_EINSCHRAENKUNGEN.md).

## Schnellstart (lokal, mit Docker)

```bash
# 1. Repository-Abhängigkeiten der Umgebung bereitstellen (einmalig, lokal MIT Internetzugriff):
gradle wrapper --gradle-version 8.10   # erzeugt gradlew/gradlew.bat/gradle-wrapper.jar

# 2. Datenbank + Anwendung starten
cp .env.example .env    # und Werte anpassen!
docker compose -f docker-compose.example.yml up --build
```

Danach ist die Seite unter `http://localhost:8080` erreichbar (bzw. über den konfigurierten
nginx-Reverse-Proxy, siehe [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md)).

## Dokumentation

| Dokument | Inhalt |
|---|---|
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | Vollständige Architektur- und Design-Entscheidungsdokumentation |
| [docs/ENTWICKLUNGSPLAN.md](docs/ENTWICKLUNGSPLAN.md) | Meilensteine, Fortschritt, nächste Schritte |
| [docs/SCSS_PIPELINE.md](docs/SCSS_PIPELINE.md) | Wie aus SCSS echtes CSS wird (Preprocessing-Erklärung) |
| [docs/CONTENT_MIGRATION.md](docs/CONTENT_MIGRATION.md) | Analyse der vorhandenen Word/LibreOffice-Dokumente + Migrationsplan |
| [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md) | Betrieb auf dem Raspberry Pi, nginx/proxyweb-Integration |
| [docs/BEKANNTE_EINSCHRAENKUNGEN.md](docs/BEKANNTE_EINSCHRAENKUNGEN.md) | Was in dieser Umgebung NICHT geprüft werden konnte |

## Technologie-Stack (Kurzfassung - Begründung siehe ARCHITECTURE.md)

- **Sprache/Framework:** Java 21, Spring Boot 3.3 (Web MVC, Security, Data JPA, Validation)
- **Build:** Gradle (Kotlin DSL)
- **Datenbank:** PostgreSQL (Produktion), H2 (Tests), Flyway für Migrationen
- **Frontend:** Server-seitiges Rendering mit Thymeleaf, SCSS (Dart Sass über Gradle-Plugin),
  Vanilla-JavaScript (keine SPA-Frameworks)
- **Rich-Text:** CKEditor 5 (selbst gehostet) + serverseitiges Jsoup-Sanitizing
- **Formeln im Fließtext:** KaTeX (client-seitig)
- **Charakterbogen-Export:** echte LaTeX-Distribution (TeXLive) im Docker-Image, serverseitig
  über `ProcessBuilder` aufgerufen
- **Tests:** JUnit 5, Mockito, AssertJ, ArchUnit (Architektur), Testcontainers (Postgres-Integrationstests),
  HtmlUnit (Ende-zu-Ende)
- **Betrieb:** Docker (Multi-Stage-Build), eigenes `proxyweb`-Docker-Netzwerk zum bestehenden nginx
