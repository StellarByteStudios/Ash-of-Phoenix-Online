/**
 * richtext-editor-init.js
 * ------------------------------------------------------------------------------------------
 * Ersetzt das einfache <textarea id="bodyHtml"> im Editor-Formular durch den CKEditor 5
 * (klassischer Build), SOFERN er auf der Seite verfügbar ist.
 *
 * Erwartete Einbindung (siehe docs/ARCHITECTURE.md, Abschnitt "CKEditor-Integration"):
 *   <script src="/js/vendor/ckeditor5/ckeditor.js"></script>
 * VOR diesem Skript, mit einem selbst gebauten CKEditor-5-Paket, das zusätzlich das
 * Mathe-/LaTeX-Plugin ("@ckeditor/ckeditor5-math") enthält, damit Editoren Formeln direkt im
 * Rich-Text-Editor einfügen können (werden dann beim Anzeigen durch render-math.js/KaTeX
 * dargestellt). Der Build-Schritt dafür ist in der Dokumentation beschrieben und bewusst NICHT
 * Teil dieses Repositories (eigener, separat zu pflegender Node/Webpack-Build).
 *
 * Ohne vorhandenen CKEditor bleibt das normale <textarea> nutzbar (progressive enhancement).
 * ------------------------------------------------------------------------------------------
 */
(function () {
    "use strict";
    document.addEventListener("DOMContentLoaded", () => {
        const textarea = document.getElementById("bodyHtml");
        if (!textarea || typeof ClassicEditor === "undefined") {
            return;
        }
        ClassicEditor.create(textarea, {
            // Toolbar bewusst schlank gehalten - passend zum "schlicht, wenig aufregend"
            // gewünschten Wikipedia-artigen Design (siehe Aufgabenstellung, Abschnitt "Optik").
            toolbar: ["heading", "|", "bold", "italic", "link", "bulletedList", "numberedList",
                      "|", "insertTable", "blockQuote", "math", "|", "undo", "redo"]
        }).catch(error => console.error("CKEditor konnte nicht initialisiert werden:", error));
    });
})();
