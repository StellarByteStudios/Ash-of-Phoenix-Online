// =================================================================================================
// Ash of Phoenix Online (AoP-Online) – Gradle Build-Skript
// -------------------------------------------------------------------------------------------------
// Design-Entscheidung (siehe docs/ARCHITECTURE.md Abschnitt 2 für die ausführliche Begründung):
//   - Spring Boot 3.3 / Java 21 (LTS) -> langfristig gewartete Basis, läuft performant auch auf
//     einem Raspberry Pi 4/5 (ARM64-JRE wird von Eclipse Temurin bereitgestellt).
//   - Gradle Kotlin-DSL statt Groovy: bessere IDE-Unterstützung (Typsicherheit, Autovervollständigung).
//   - SCSS-Kompilierung wird als eigener Gradle-Task in den Build-Lifecycle eingehängt, sodass
//     "./gradlew build" sowohl den Java-Code übersetzt als auch aus den SCSS-Quellen echtes CSS
//     erzeugt (siehe docs/SCSS_PIPELINE.md für die genaue Erklärung des Preprocessing-Vorgangs).
// =================================================================================================

plugins {
    java
    id("org.springframework.boot") version "3.3.4"
    id("io.spring.dependency-management") version "1.1.6"
    // SASS/SCSS-Compiler-Plugin: kompiliert *.scss zu *.css während der Gradle-Build-Phase.
    // (Benötigt Zugriff auf das Gradle Plugin Portal beim allerersten Auflösen der Plugin-Version.)
    id("io.freefair.sass-base") version "8.10"
    id("io.freefair.sass-java") version "8.10"
}

group = "de.stellarbytestudios"
version = "0.1.0-SNAPSHOT"
description = "Ash of Phoenix Online - Webbasierte Regelwerks-Plattform für das selbst entwickelte Pen & Paper System"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // ---------------------------------------------------------------------------------------
    // Web / Rendering
    // ---------------------------------------------------------------------------------------
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
    // Thymeleaf-Dialekt, der Spring-Security-Attribute (sec:authorize) in Templates erlaubt
    // -> wird genutzt, um den Stift ("Bearbeiten")-Button nur für eingeloggte Editoren zu zeigen.
    implementation("org.thymeleaf.extras:thymeleaf-extras-springsecurity6")

    // ---------------------------------------------------------------------------------------
    // Persistenz
    // ---------------------------------------------------------------------------------------
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.flywaydb:flyway-core")
    implementation("org.flywaydb:flyway-database-postgresql")
    runtimeOnly("org.postgresql:postgresql")

    // ---------------------------------------------------------------------------------------
    // Security (Editor-Login, Rollen, CSRF-Schutz für den Wiki-Editor)
    // ---------------------------------------------------------------------------------------
    implementation("org.springframework.boot:spring-boot-starter-security")

    // ---------------------------------------------------------------------------------------
    // Rich-Text / Sicherheit der vom CKEditor gelieferten Inhalte
    // ---------------------------------------------------------------------------------------
    // Jsoup: serverseitiges Whitelist-Sanitizing des HTML, das der CKEditor liefert.
    // Wichtig: Niemals rohes Client-HTML ungeprüft per th:utext ausgeben (XSS-Schutz!).
    implementation("org.jsoup:jsoup:1.18.1")
    // Jackson wird für die JSON-Serialisierung der strukturierten Tabellen (DataTable) genutzt
    // -> kommt bereits über spring-boot-starter-web, hier nur als Hinweis dokumentiert.

    // ---------------------------------------------------------------------------------------
    // Sonstiges
    // ---------------------------------------------------------------------------------------
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")

    // ---------------------------------------------------------------------------------------
    // Tests
    // ---------------------------------------------------------------------------------------
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.security:spring-security-test")
    testRuntimeOnly("com.h2database:h2") // In-Memory-DB ausschließlich für Tests
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // Architektur-Tests: prüfen, dass die Schichten (web -> service -> repository -> domain)
    // nicht "falsch herum" oder quer aufgerufen werden.
    testImplementation("com.tngtech.archunit:archunit-junit5:1.3.0")

    // Leichtgewichtige Ende-zu-Ende-Tests gegen den echten (gerenderten) HTML-Output,
    // ohne dass ein vollständiger Browser (Selenium) nötig ist – ideal für CI auf schwacher Hardware.
    testImplementation("org.htmlunit:htmlunit:4.4.0")

    // Realistische Integrationstests gegen eine echte PostgreSQL-Instanz statt H2,
    // um Unterschiede im SQL-Dialekt / Datentypen frühzeitig zu erkennen.
    testImplementation("org.testcontainers:junit-jupiter:1.20.1")
    testImplementation("org.testcontainers:postgresql:1.20.1")
}

tasks.withType<Test> {
    useJUnitPlatform()
    // Architektur- und Integrationstests sind tendenziell langsamer -> eigene Tags,
    // damit sie z.B. in einem schnellen "./gradlew test --tests *Unit*" ausgeschlossen werden können.
    systemProperty("junit.jupiter.execution.timeout.default", "2m")
}

// -----------------------------------------------------------------------------------------------
// SCSS-Build-Integration
// -----------------------------------------------------------------------------------------------
// Das sass-java-Plugin registriert automatisch einen Task "compileSass", der alle *.scss-Dateien
// unterhalb von src/main/resources/static/scss liest und das Ergebnis als *.css ausgibt.
// Wir hängen diesen Task vor "processResources" ein, damit die erzeugten CSS-Dateien Teil des
// finalen Boot-Jars werden (siehe docs/SCSS_PIPELINE.md für Details zum genauen Ablauf).
sass {
    // Keine Minifizierung in "dev", damit das generierte CSS im Browser gut lesbar/debugbar bleibt.
    // Für Produktions-Builds kann dies über ein Gradle-Profil umgeschaltet werden (siehe Doku).
}

tasks.named("processResources") {
    dependsOn("compileSass")
}
