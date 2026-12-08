package de.stellarbytestudios.aoponline.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Eine strukturierte Tabelle (z.B. "Liste aller Waffen"), die zusätzlich zum freien Fließtext
 * einem Kapitel zugeordnet werden kann.
 *
 * <p><b>Design-Entscheidung (siehe docs/ARCHITECTURE.md, Abschnitt "Tabellenfilter"):</b>
 * Statt für jede Tabellenart (Waffen, Tränke, Zauber, ...) ein eigenes starres Datenbankschema
 * zu entwerfen, speichern wir Spalten UND Zeilen als JSON:
 * <ul>
 *   <li>{@code columnsJson}: geordnete Liste von Spaltendefinitionen
 *       ({@code [{"key":"typ","label":"Typ","filterable":true,"sortable":true}, ...]})</li>
 *   <li>{@code rowsJson}: Liste von Objekten, deren Schlüssel den Spalten-Keys entsprechen</li>
 * </ul>
 * Das gibt Editoren die Flexibilität, pro Regelwerk-Kapitel unterschiedliche Tabellenformen
 * zu pflegen (die Dokumentenanalyse hat z.B. für Waffen 8 Spalten, für Tränke 5 Spalten,
 * für Zauber 5 Spalten ergeben - siehe docs/CONTENT_MIGRATION.md), ohne dass pro Tabellentyp
 * eine eigene Java-Klasse + Migration nötig wird. Die Filter-/Sortierlogik auf der Webseite
 * (static/js/table-filter.js) ist dadurch generisch für JEDE Tabelle einsetzbar.</p>
 *
 * <p>Die Validierung der JSON-Struktur erfolgt serverseitig in {@code DataTableService},
 * BEVOR gespeichert wird (fail fast statt kaputter Tabellen zur Laufzeit).</p>
 */
@Entity
@Table(name = "data_table")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DataTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chapter_id", nullable = false)
    private Chapter chapter;

    /** Anzeigename der Tabelle oberhalb der Tabelle, z.B. "Nahkampfwaffen". */
    @Column(name = "caption", length = 200)
    private String caption;

    /** Reihenfolge, falls ein Kapitel mehrere Tabellen enthält (z.B. "Schwerter", "Äxte", ...). */
    @Column(name = "order_index", nullable = false)
    private int orderIndex;

    @Column(name = "columns_json", nullable = false, columnDefinition = "TEXT")
    private String columnsJson;

    @Column(name = "rows_json", nullable = false, columnDefinition = "TEXT")
    private String rowsJson;

    public DataTable(Chapter chapter, String caption, int orderIndex, String columnsJson, String rowsJson) {
        this.chapter = chapter;
        this.caption = caption;
        this.orderIndex = orderIndex;
        this.columnsJson = columnsJson;
        this.rowsJson = rowsJson;
    }
}
