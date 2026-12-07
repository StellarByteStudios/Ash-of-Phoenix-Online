package de.stellarbytestudios.aoponline.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Ein wiederverwendbares "Icon-Tag" für Spieleffekte/Eigenschaften, z.B.:
 * <ul>
 *   <li>BURN - Flammen-Icon, verlinkt auf das Kapitel "Verbrennung"</li>
 *   <li>POISON - grüne Flasche, verlinkt auf "Gift"</li>
 *   <li>ARMOR - Kettenhemd-Icon, verlinkt auf "Rüstung"</li>
 *   <li>ONE_HAND / TWO_HAND - Hand-Icons für Waffentabellen</li>
 * </ul>
 *
 * <p><b>Warum eine eigene Tabelle statt hart codierter Icons im Template?</b>
 * So können Editoren im Fließtext einen stabilen Kurzcode schreiben
 * (z.B. {@code [[tag:BURN]]}), der beim Rendern automatisch durch Icon + Link auf das
 * jeweils aktuelle Zielkapitel ersetzt wird. Ändert sich später die URL des Zielkapitels
 * ("Verbrennung" wird z.B. umbenannt in "Brandschaden"), müssen nicht hunderte Textstellen
 * von Hand angepasst werden - nur der eine Tag-Datensatz.</p>
 */
@Entity
@Table(name = "tag")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Stabiler, in Texten referenzierter Schlüssel, z.B. "BURN". Groß geschrieben, keine Leerzeichen. */
    @Column(name = "tag_key", nullable = false, unique = true, length = 60)
    private String key;

    @Column(name = "label_de", nullable = false, length = 120)
    private String labelDe;

    @Column(name = "label_en", length = 120)
    private String labelEn;

    /**
     * CSS-Klasse bzw. Dateiname des Icons (SVG-Sprite unter /static/images/icons/).
     * Siehe docs/ARCHITECTURE.md Abschnitt "Icon-/Tag-System".
     */
    @Column(name = "icon_ref", nullable = false, length = 120)
    private String iconRef;

    /** Ziel-Kapitel, auf das beim Klick auf das Icon gesprungen wird (z.B. das Kapitel "Verbrennung"). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_chapter_id")
    private Chapter targetChapter;

    public Tag(String key, String labelDe, String iconRef) {
        this.key = key;
        this.labelDe = labelDe;
        this.iconRef = iconRef;
    }
}
