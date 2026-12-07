/**
 * render-math.js
 * Durchsucht den Seiteninhalt nach LaTeX-Formelnotation ("\(...\)" für Inline-Formeln,
 * "\[...\]" bzw. "$$...$$" für abgesetzte Formeln) und lässt sie von KaTeX rendern
 * (KaTeX selbst wird in layout/base.html über ein CDN mit gepinnter Version eingebunden).
 * Siehe docs/ARCHITECTURE.md, Abschnitt "LaTeX in Fließtext vs. Charakterbogen-PDF".
 */
(function () {
    "use strict";
    document.addEventListener("DOMContentLoaded", () => {
        if (typeof renderMathInElement !== "function") {
            return; // KaTeX (noch) nicht geladen - Seite bleibt ohne Formel-Rendering nutzbar.
        }
        const body = document.querySelector(".aop-body");
        if (!body) return;

        renderMathInElement(body, {
            delimiters: [
                {left: "\\(", right: "\\)", display: false},
                {left: "\\[", right: "\\]", display: true},
                {left: "$$", right: "$$", display: true}
            ],
            throwOnError: false
        });
    });
})();
