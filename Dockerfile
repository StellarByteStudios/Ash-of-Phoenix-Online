# ===================================================================================================
# AoP-Online – Mehrstufiges Dockerfile
# ---------------------------------------------------------------------------------------------------
# Stufe 1 ("build"): übersetzt den Java-Code UND kompiliert SCSS zu CSS (siehe build.gradle.kts).
# Stufe 2 ("runtime"): schlankes JRE-Image + eine ECHTE LaTeX-Distribution (für den
#   Charakterbogen-PDF-Export, siehe LatexRenderingService) - NUR die für unsere Zwecke nötigen
#   TeXLive-Pakete, nicht die riesige "texlive-full"-Installation, um das Image klein zu halten.
#
# Multi-Arch-Hinweis: Sowohl das Gradle- als auch das Temurin-Basisimage werden offiziell für
# linux/arm64 bereitgestellt - das Image lässt sich daher unverändert auf einem Raspberry Pi
# 4/5 (64-Bit-OS) bauen und betreiben (siehe docs/DEPLOYMENT.md).
# ===================================================================================================

# ---------------------------------------------------------------------------------------------
# Stufe 1: Build
# ---------------------------------------------------------------------------------------------
FROM gradle:8.10-jdk21 AS build
WORKDIR /workspace

# Abhängigkeiten zuerst kopieren und auflösen -> Docker-Layer-Cache wird bei reinen
# Code-Änderungen (ohne Abhängigkeitsänderung) wiederverwendet, was Builds auf dem
# vergleichsweise langsamen Raspberry Pi spürbar beschleunigt.
COPY build.gradle.kts settings.gradle.kts gradle.properties ./
COPY gradle ./gradle
RUN gradle --no-daemon dependencies || true

COPY src ./src
RUN gradle --no-daemon clean bootJar

# ---------------------------------------------------------------------------------------------
# Stufe 2: Laufzeit
# ---------------------------------------------------------------------------------------------
FROM eclipse-temurin:21-jre-jammy AS runtime

# texlive-latex-base: Grundfunktionalität von pdflatex
# texlive-lang-german: deutsche Silbentrennung/Babel-Unterstützung (Charakterbögen sind deutsch)
# texlive-latex-extra: zusätzliche, in Charakterbögen häufig genutzte Pakete (z.B. komplexere
#   Tabellen-/Kopf-Fußzeilen-Pakete)
RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        texlive-latex-base \
        texlive-lang-german \
        texlive-latex-extra \
    && rm -rf /var/lib/apt/lists/*

RUN useradd --system --create-home --shell /usr/sbin/nologin aop-online
WORKDIR /app

COPY --from=build /workspace/build/libs/*.jar app.jar

# Upload-Verzeichnis wird über ein Docker-Volume von außen gemountet (siehe docker-compose.yml) -
# hier wird nur sichergestellt, dass der Anwendungs-Nutzer darauf schreiben darf.
RUN mkdir -p /data/aop-online/uploads && chown -R aop-online:aop-online /data/aop-online

USER aop-online
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
