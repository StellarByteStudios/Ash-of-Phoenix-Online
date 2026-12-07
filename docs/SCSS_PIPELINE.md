# Die SCSS-Pipeline: Wie aus `.scss` echtes `.css` wird

## Was ist SCSS und warum nicht einfach CSS schreiben?

SCSS ("Sassy CSS") ist eine Erweiterung von CSS um Features, die reines CSS traditionell nicht
(oder erst seit Kurzem, uneinheitlich) unterstützt:

- **Variablen** (`$color-text: #202122;`) - genau das, was die Aufgabenstellung fordert
  ("für alle Farben die verwendet werden Konstanten verwenden, die am Anfang definiert werden").
- **Verschachtelung** (`.aop-nav { &__item { ... } }` statt ausgeschriebener Selektoren).
- **Partials/Imports** (`@import "variables";`) - Aufteilung in mehrere Dateien, siehe unten.
- **Mixins/Funktionen** (hier aktuell nicht verwendet, aber jederzeit ergänzbar).

Ein Browser versteht **kein SCSS** - er versteht nur CSS. SCSS muss daher vor der Auslieferung an
den Browser in reines CSS **übersetzt** (= "kompiliert"/"präprozessiert") werden.

## Der Übersetzungsvorgang im Detail

1. Ein **SCSS-Compiler** (in diesem Projekt: [Dart Sass](https://sass-lang.com/dart-sass/), die
   offizielle, aktiv weiterentwickelte Referenzimplementierung) liest die Einstiegsdatei
   `src/main/resources/static/scss/main.scss`.
2. Jede `@import "xyz";`-Zeile wird durch den Inhalt der Datei `_xyz.scss` ersetzt (der führende
   Unterstrich kennzeichnet eine Datei, die NUR als Baustein für andere Dateien gedacht ist und
   NIEMALS für sich allein zu echtem CSS kompiliert werden soll - Sass ignoriert solche
   "Partial"-Dateien beim direkten Kompilieren).
3. Alle `$variablen` werden durch ihren tatsächlichen Wert ersetzt
   (`color: $color-text;` → `color: #202122;`).
4. Verschachtelte Selektoren werden "flachgeklopft"
   (`.aop-nav { &__item { color: red; } }` → `.aop-nav__item { color: red; }`).
5. Das Ergebnis ist eine einzige, gültige `.css`-Datei - genau das, was ein Browser lesen kann.

## Wo das in diesem Projekt passiert

Dieses Projekt löst Schritt 1-5 NICHT händisch (z.B. über ein separates `npm run build`), sondern
bindet den Schritt direkt in den Gradle-Build ein (siehe `build.gradle.kts`):

```kotlin
plugins {
    id("io.freefair.sass-base") version "8.10"
    id("io.freefair.sass-java") version "8.10"
}
// ...
tasks.named("processResources") {
    dependsOn("compileSass")
}
```

Das Plugin `io.freefair.sass-java` bringt einen eigenen Dart-Sass-Compiler mit (keine
Node.js-Installation auf dem Raspberry Pi nötig!) und registriert automatisch einen Gradle-Task
`compileSass`, der:
- alle `.scss`-Dateien unterhalb von `src/main/resources/static/scss` einliest,
- daraus `.css`-Dateien unterhalb von `build/resources/main/static/css` erzeugt,
- sodass am Ende `main.scss` zu `static/css/main.css` wird - genau die Datei, die
  `layout/base.html` über `th:href="@{/css/main.css}"` einbindet.

Durch `tasks.named("processResources") { dependsOn("compileSass") }` läuft dieser Schritt
**automatisch bei JEDEM** `./gradlew build`/`bootRun` - es ist kein manueller Zusatzschritt nötig.

## `@import` statt des moderneren `@use`/`@forward`

Die Sass-Entwickler empfehlen inzwischen `@use`/`@forward` anstelle von `@import` (u.a. wegen
sauberer Namensräume). Dieses Projekt verwendet bewusst weiterhin `@import`, weil:
- `@use` erfordert ein Namensraum-Präfix für JEDE Variable (`vars.$color-text` statt
  `$color-text`), was den Code für die Zielgruppe dieses Projekts (ein Hobby-Projekt, gepflegt von
  einer Person ohne tiefe Sass-Erfahrung) unnötig verkompliziert.
- `@import` ist zum Zeitpunkt dieser Dokumentation **deprecated, aber nicht entfernt** - es
  funktioniert weiterhin fehlerfrei, erzeugt lediglich eine Compiler-Warnung. Eine Umstellung auf
  `@use`/`@forward` ist jederzeit nachträglich möglich (reine Syntaxänderung, kein Umbau der
  Ordnerstruktur nötig) und ist als eigener Punkt im Entwicklungsplan vermerkt.

## Eigene Farben/Schriftarten ändern

Da **ausschließlich** `_variables.scss` echte Farbwerte/Schriftnamen enthalten darf (alle anderen
Dateien verwenden nur `$variablen-namen`), genügt es, GENAU DIESE EINE DATEI zu bearbeiten, um das
Erscheinungsbild der GESAMTEN Seite zu ändern - siehe die Kommentare direkt in
`src/main/resources/static/scss/_variables.scss`.
