/**
 * table-filter.js
 * ------------------------------------------------------------------------------------------
 * Macht jede Tabelle mit der Klasse ".data-table" sortier- und filterbar (siehe
 * docs/ARCHITECTURE.md, Abschnitt "Tabellenfilter").
 *
 * Funktionsweise (bewusst ohne Framework, reines Vanilla-JS):
 *  1. Für jede Spalte, deren <th> das Attribut data-filterable="true" trägt, wird aus den
 *     tatsächlich vorkommenden Zellwerten ein <select>-Dropdown mit allen eindeutigen Werten
 *     erzeugt (z.B. bei der Waffentabelle: "Typ" -> Schwert/Keule/Axt/Stangenwaffe).
 *  2. Klick auf eine <th> mit Klasse "is-sortable" sortiert die sichtbaren Zeilen auf-/absteigend.
 *  3. Filter werden rein client-seitig über CSS-Klassen (.is-hidden) angewendet - die komplette
 *     Tabelle steht bereits beim ersten Laden im HTML (progressive enhancement: ohne
 *     JavaScript bleibt die VOLLSTÄNDIGE, unsortierte Tabelle trotzdem vollständig lesbar).
 * ------------------------------------------------------------------------------------------
 */
(function () {
    "use strict";

    function initTable(table) {
        const headerCells = Array.from(table.querySelectorAll("thead th"));
        const bodyRows = Array.from(table.querySelectorAll("tbody tr"));
        const filterContainer = table.parentElement.querySelector(".aop-table-filters");

        // ---- 1. Filter-Dropdowns pro filterbarer Spalte erzeugen -----------------------------
        headerCells.forEach((th, columnIndex) => {
            if (th.dataset.filterable !== "true" || !filterContainer) {
                return;
            }
            const key = th.dataset.key;
            const uniqueValues = Array.from(new Set(
                bodyRows.map(row => row.children[columnIndex].textContent.trim())
            )).sort();

            const select = document.createElement("select");
            select.setAttribute("aria-label", "Filter: " + th.textContent.trim());
            select.innerHTML = '<option value="">' + th.textContent.trim() + " (alle)</option>"
                + uniqueValues.map(v => `<option value="${escapeHtml(v)}">${escapeHtml(v)}</option>`).join("");

            select.addEventListener("change", () => applyFilters(table));
            select.dataset.columnIndex = String(columnIndex);
            select.dataset.filterKey = key;
            filterContainer.appendChild(select);
        });

        // ---- 2. Sortierung per Klick auf Spaltenkopf -----------------------------------------
        headerCells.forEach((th, columnIndex) => {
            if (!th.classList.contains("is-sortable")) {
                return;
            }
            th.setAttribute("role", "button");
            th.setAttribute("tabindex", "0");
            th.addEventListener("click", () => sortByColumn(table, columnIndex, th));
        });
    }

    function applyFilters(table) {
        const filterContainer = table.parentElement.querySelector(".aop-table-filters");
        const selects = Array.from(filterContainer.querySelectorAll("select"));
        const rows = Array.from(table.querySelectorAll("tbody tr"));

        rows.forEach(row => {
            const matchesAll = selects.every(select => {
                if (!select.value) return true;
                const columnIndex = Number(select.dataset.columnIndex);
                return row.children[columnIndex].textContent.trim() === select.value;
            });
            row.classList.toggle("is-hidden", !matchesAll);
        });
    }

    function sortByColumn(table, columnIndex, th) {
        const tbody = table.querySelector("tbody");
        const rows = Array.from(tbody.querySelectorAll("tr"));
        const ascending = th.dataset.sortDirection !== "asc";

        rows.sort((a, b) => {
            const aText = a.children[columnIndex].textContent.trim();
            const bText = b.children[columnIndex].textContent.trim();
            const aNum = parseFloat(aText.replace(",", "."));
            const bNum = parseFloat(bText.replace(",", "."));
            const comparison = (!isNaN(aNum) && !isNaN(bNum))
                ? aNum - bNum
                : aText.localeCompare(bText, "de");
            return ascending ? comparison : -comparison;
        });

        table.querySelectorAll("thead th").forEach(h => delete h.dataset.sortDirection);
        th.dataset.sortDirection = ascending ? "asc" : "desc";

        rows.forEach(row => tbody.appendChild(row));
    }

    function escapeHtml(value) {
        const div = document.createElement("div");
        div.textContent = value;
        return div.innerHTML;
    }

    document.addEventListener("DOMContentLoaded", () => {
        document.querySelectorAll("table.data-table").forEach(initTable);
    });
})();
