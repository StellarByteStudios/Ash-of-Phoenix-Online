/**
 * charsheet-editor.js
 * Ruft den Server-Endpunkt POST /editor/charakterbogen/render auf, der den eingegebenen
 * LaTeX-Quellcode zu PDF kompiliert (siehe LatexRenderingService), und zeigt das Ergebnis
 * direkt im eingebetteten <iframe> an.
 */
(function () {
    "use strict";
    document.addEventListener("DOMContentLoaded", () => {
        const button = document.getElementById("renderButton");
        const textarea = document.getElementById("latexSource");
        const preview = document.getElementById("pdfPreview");
        const errorLog = document.getElementById("latexErrorLog");
        if (!button || !textarea || !preview) return;

        // Siehe layout/base.html: Spring Security stellt das CSRF-Token für reine JS-Aufrufe
        // (im Unterschied zu normalen <form>-Submits) nur über diese Meta-Tags bereit.
        const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
        const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

        button.addEventListener("click", async () => {
            button.disabled = true;
            button.textContent = "Kompiliere …";
            errorLog.hidden = true;

            try {
                const headers = {"Content-Type": "application/x-www-form-urlencoded"};
                if (csrfToken && csrfHeader) {
                    headers[csrfHeader] = csrfToken;
                }
                const response = await fetch("/editor/charakterbogen/render", {
                    method: "POST",
                    headers: headers,
                    body: "latexSource=" + encodeURIComponent(textarea.value)
                });

                if (response.ok) {
                    const blob = await response.blob();
                    preview.src = URL.createObjectURL(blob);
                } else {
                    errorLog.textContent = await response.text();
                    errorLog.hidden = false;
                }
            } finally {
                button.disabled = false;
                button.textContent = "PDF erzeugen";
            }
        });
    });
})();
