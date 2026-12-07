package de.stellarbytestudios.aoponline.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Kompiliert vom Editor eingegebenen LaTeX-Quellcode (für Charakterbögen, siehe Aufgabenstellung
 * "Editierung Charakterbögen") zu einem fertigen, herunterladbaren PDF.
 *
 * <p><b>Design-Entscheidung (siehe docs/ARCHITECTURE.md, Abschnitt "LaTeX-Rendering"):</b>
 * Es wird BEWUSST kein reines Java-LaTeX-Rendering (z.B. per eingebetteter Bibliothek) verwendet,
 * da der Funktionsumfang solcher Bibliotheken für komplexe, frei formatierte Charakterbögen
 * (Tabellen, Kopf-/Fußzeilen, eigene Befehle) i.d.R. nicht ausreicht. Stattdessen wird eine
 * ECHTE, im Docker-Image installierte LaTeX-Distribution (siehe Dockerfile: {@code texlive-latex-base},
 * {@code texlive-lang-german}, {@code texlive-latex-extra}) per {@link ProcessBuilder} aufgerufen -
 * genau so, wie man es auch lokal von der Kommandozeile täte ({@code pdflatex dokument.tex}).</p>
 *
 * <p><b>Sicherheitsmaßnahmen gegen bösartigen LaTeX-Code</b> (ein Editor-Konto könnte kompromittiert
 * sein oder sich vertippen):</p>
 * <ul>
 *   <li>{@code -no-shell-escape}: verhindert, dass LaTeX-Code beliebige Shell-Befehle ausführt
 *       (das berüchtigte {@code \write18})</li>
 *   <li>{@code -interaction=nonstopmode}: verhindert, dass ein hängender pdflatex-Prozess auf
 *       eine interaktive Eingabe wartet (Denial-of-Service-Schutz)</li>
 *   <li>Kompilierung in einem frischen, temporären Arbeitsverzeichnis pro Anfrage, das nach
 *       Abschluss wieder gelöscht wird - kein Zugriff auf andere Dateien des Servers</li>
 *   <li>Timeout (siehe {@code compileTimeout}), damit ein fehlerhaftes Dokument den Server
 *       nicht blockieren kann</li>
 * </ul>
 */
@Slf4j
@Service
public class LatexRenderingService {

    public record CompilationResult(boolean success, byte[] pdfBytes, String logOutput) {}

    @Value("${aop.latex.binary:pdflatex}")
    private String latexBinary;

    @Value("${aop.latex.timeout-seconds:20}")
    private int timeoutSeconds;

    public CompilationResult compile(String latexSource) {
        Path workDir = null;
        try {
            workDir = Files.createTempDirectory("aop-latex-" + UUID.randomUUID());
            Path texFile = workDir.resolve("charakterbogen.tex");
            Files.writeString(texFile, latexSource, StandardCharsets.UTF_8);

            // Zwei Durchläufe, falls das Dokument Inhaltsverzeichnis/Referenzen nutzt -
            // Standardvorgehen bei LaTeX-Kompilierung.
            ProcessBuilder builder = new ProcessBuilder(
                    latexBinary,
                    "-interaction=nonstopmode",
                    "-no-shell-escape",
                    "-halt-on-error",
                    texFile.getFileName().toString()
            );
            builder.directory(workDir.toFile());
            builder.redirectErrorStream(true);

            String combinedLog = runTwice(builder, workDir);

            Path pdfFile = workDir.resolve("charakterbogen.pdf");
            if (Files.exists(pdfFile)) {
                return new CompilationResult(true, Files.readAllBytes(pdfFile), combinedLog);
            }
            return new CompilationResult(false, null, combinedLog);

        } catch (IOException | InterruptedException e) {
            log.warn("LaTeX-Kompilierung fehlgeschlagen", e);
            return new CompilationResult(false, null, "Interner Fehler: " + e.getMessage());
        } finally {
            if (workDir != null) {
                deleteRecursively(workDir);
            }
        }
    }

    private String runTwice(ProcessBuilder builder, Path workDir) throws IOException, InterruptedException {
        StringBuilder log = new StringBuilder();
        for (int pass = 1; pass <= 2; pass++) {
            Process process = builder.start();
            boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new IOException("LaTeX-Kompilierung hat das Zeitlimit von "
                        + Duration.ofSeconds(timeoutSeconds) + " überschritten");
            }
            log.append("--- Durchlauf ").append(pass).append(" ---\n");
            log.append(new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8));
        }
        return log.toString();
    }

    private void deleteRecursively(Path path) {
        try (var stream = Files.walk(path)) {
            List<Path> toDelete = stream.sorted((a, b) -> b.compareTo(a)).toList();
            for (Path p : toDelete) {
                Files.deleteIfExists(p);
            }
        } catch (IOException e) {
            log.warn("Konnte temporäres LaTeX-Arbeitsverzeichnis nicht vollständig löschen: {}", path, e);
        }
    }
}
