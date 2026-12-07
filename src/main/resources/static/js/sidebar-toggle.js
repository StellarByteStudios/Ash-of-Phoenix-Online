/**
 * sidebar-toggle.js
 * Blendet auf schmalen Bildschirmen (Mobile-First-Layout, siehe _layout.scss) die
 * Navigationsleiste über den ☰-Knopf in der Kopfzeile ein/aus.
 */
(function () {
    "use strict";
    document.addEventListener("DOMContentLoaded", () => {
        const toggleButton = document.querySelector(".aop-sidebar-toggle");
        const sidebar = document.querySelector(".aop-sidebar");
        if (!toggleButton || !sidebar) return;

        toggleButton.addEventListener("click", () => {
            sidebar.classList.toggle("aop-sidebar--open");
        });
    });
})();
