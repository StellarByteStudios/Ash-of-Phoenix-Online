package de.stellarbytestudios.aoponline.web;

import de.stellarbytestudios.aoponline.service.LatexRenderingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Editor für Charakterbögen (siehe Aufgabenstellung, Abschnitt "Editierung Charakterbögen"):
 * Der Editor gibt LaTeX-Quellcode ein, der Server kompiliert ihn zu einem PDF
 * (siehe {@link LatexRenderingService} für die technische Umsetzung inkl. Sicherheitsmaßnahmen).
 */
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('EDITOR', 'ADMIN')")
public class CharacterSheetController {

    private final LatexRenderingService latexRenderingService;

    @GetMapping("/editor/charakterbogen")
    public String showLatexEditor(Model model) {
        model.addAttribute("latexSource", DEFAULT_TEMPLATE);
        return "pages/editor-charsheet";
    }

    /**
     * Kompiliert den übergebenen LaTeX-Code und liefert das PDF direkt als Download zurück.
     * Schlägt die Kompilierung fehl, wird stattdessen das LaTeX-Log (zur Fehlersuche durch
     * den Editor) als Klartext zurückgegeben.
     */
    @PostMapping(value = "/editor/charakterbogen/render", produces = MediaType.APPLICATION_PDF_VALUE)
    @ResponseBody
    public ResponseEntity<byte[]> renderToPdf(@RequestParam String latexSource) {
        LatexRenderingService.CompilationResult result = latexRenderingService.compile(latexSource);

        if (!result.success()) {
            return ResponseEntity.badRequest()
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(("LaTeX-Kompilierung fehlgeschlagen:\n\n" + result.logOutput())
                            .getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=charakterbogen.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(result.pdfBytes());
    }

    private static final String DEFAULT_TEMPLATE = """
            \\documentclass[a4paper,11pt]{article}
            \\usepackage[ngerman]{babel}
            \\usepackage[utf8]{inputenc}
            \\usepackage{array}
            \\begin{document}
              \\section*{Charakterbogen}
              Name: \\underline{\\hspace{6cm}} \\\\
              Rasse / Klasse: \\underline{\\hspace{6cm}}
            \\end{document}
            """;
}
