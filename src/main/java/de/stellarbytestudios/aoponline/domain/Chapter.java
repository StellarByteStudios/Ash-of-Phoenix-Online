package de.stellarbytestudios.aoponline.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Ein Kapitel bzw. eine Unterseite im Regelwerk (z.B. "Klassen", darunter "Krieger", darunter
 * "Kämpfer"). Chapter bildet NUR die Baumstruktur und Metadaten ab - der eigentliche Text liegt
 * (sprachabhängig und versioniert) in {@link PageContent}.
 *
 * <p><b>Design-Entscheidung:</b> Struktur (Chapter) und Inhalt (PageContent) sind bewusst getrennt.
 * Das erlaubt es, denselben Baum in mehreren Sprachen zu befüllen (siehe docs/ARCHITECTURE.md,
 * Abschnitt "Mehrsprachigkeit"), ohne die Navigationsstruktur zu duplizieren. Fehlt eine Übersetzung,
 * kann sauber auf die deutsche Standardsprache zurückgefallen werden.</p>
 *
 * <p>Die Baumstruktur wird über einen Self-Join (parent/children) abgebildet - das entspricht exakt
 * der in der Aufgabenstellung geforderten Navigation "Kapitel -> Unterkapitel -> Unterseite je Klasse
 * /Rasse/Kreatur".</p>
 */
@Entity
@Table(name = "chapter", indexes = {
        @Index(name = "idx_chapter_slug_path", columnList = "slug_path", unique = true)
})
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA benötigt einen No-Args-Konstruktor
public class Chapter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Kurzer, URL-tauglicher Bezeichner NUR dieses Knotens (z.B. "krieger").
     * Wird beim Speichern aus dem Titel generiert, kann aber manuell überschrieben werden,
     * damit bestehende Links nicht brechen, wenn ein Titel später umbenannt wird.
     */
    @Column(name = "slug", nullable = false, length = 120)
    private String slug;

    /**
     * Vollständiger Pfad vom Wurzelknoten aus, z.B. "klassen/krieger/kaempfer".
     * Wird serverseitig beim Speichern aus slug + parent.slugPath neu berechnet und dient als
     * eindeutiger, schneller Lookup-Schlüssel für eingehende URLs (/wiki/{slugPath}).
     */
    @Column(name = "slug_path", nullable = false, length = 600, unique = true)
    private String slugPath;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Chapter parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    private List<Chapter> children = new ArrayList<>();

    /** Reihenfolge innerhalb der Geschwisterknoten (steuert die Anzeige in der Navigationsleiste). */
    @Column(name = "order_index", nullable = false)
    private int orderIndex;

    /**
     * Sichtbarkeit dieses Kapitels. Ein DM_ONLY-Kapitel wird für Kinder NICHT automatisch vererbt -
     * das übernimmt {@code NavigationService}, der beim Aufbau des sichtbaren Baums ganze
     * Teilbäume ausblendet, sobald der Wurzelknoten DM_ONLY ist (siehe NavigationServiceTest).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", nullable = false, length = 20)
    private Visibility visibility = Visibility.PLAYER;

    /**
     * Optionales "Icon-Tag", das in der Navigation neben dem Kapitelnamen angezeigt wird
     * (z.B. ein Schwert-Icon für Waffen-Kapitel). Verweist auf {@link Tag#getKey()}.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nav_icon_tag_id")
    private Tag navigationIcon;

    /**
     * Reine Struktur-/Gruppierungsknoten (z.B. "Gegenstände" als Oberkapitel ohne eigenen Fließtext)
     * bekommen keine eigene PageContent-Zeile zum Anzeigen, sondern leiten automatisch zur ersten
     * sichtbaren Unterseite weiter bzw. zeigen nur ein Inhaltsverzeichnis.
     */
    @Column(name = "structural_only", nullable = false)
    private boolean structuralOnly = false;

    public Chapter(String slug, Chapter parent, int orderIndex) {
        this.slug = slug;
        this.parent = parent;
        this.orderIndex = orderIndex;
    }

    /** Berechnet den vollständigen Pfad neu - wird von ChapterService vor jedem Speichern aufgerufen. */
    public void recalculateSlugPath() {
        this.slugPath = (parent == null || parent.getSlugPath() == null)
                ? slug
                : parent.getSlugPath() + "/" + slug;
    }
}
