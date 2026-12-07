package de.stellarbytestudios.aoponline.domain;

/**
 * Steuert, für welche "Ansicht" ein {@link Chapter} sichtbar ist.
 *
 * <p>Hintergrund (siehe docs/ARCHITECTURE.md, Abschnitt "DM/Player-View"):
 * Anstelle eines vollwertigen Benutzerkontos pro Spieler haben wir uns für einen einfachen,
 * sitzungsbasierten "Ansichtsmodus" entschieden. Jeder Besucher startet im Modus {@link #PLAYER}.
 * Über eine (gemeinsam genutzte) Kennung kann in den Modus {@link #DM} gewechselt werden.
 * Editoren (eingeloggt über Spring Security) sehen immer beide Ansichten.</p>
 */
public enum Visibility {

    /** Für Spieler sichtbar (Standard für die meisten Regel-Seiten). */
    PLAYER,

    /** Nur für den Spielleiter gedacht, z.B. Monsterwerte, geheime Lore-Hintergründe, NPC-Notizen. */
    DM_ONLY
}
