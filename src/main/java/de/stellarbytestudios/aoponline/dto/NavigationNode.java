package de.stellarbytestudios.aoponline.dto;

import java.util.List;

/**
 * Unveränderliches DTO für einen Knoten der linken Navigationsleiste.
 *
 * <p><b>Warum ein eigenes DTO und nicht direkt {@code Chapter} ans Template reichen?</b>
 * (1) Thymeleaf würde sonst außerhalb der Transaktion auf lazy-geladene Collections
 *     ({@code Chapter.children}) zugreifen -> LazyInitializationException-Risiko.
 * (2) Der sichtbare Baum unterscheidet sich je nach Ansichtsmodus (Player/DM) vom
 *     tatsächlich gespeicherten Baum (DM_ONLY-Teilbäume werden herausgefiltert) -
 *     NavigationService baut daher IMMER einen frischen, bereits gefilterten
 *     NavigationNode-Baum auf, anstatt Sichtbarkeitsprüfungen ins Template zu verlagern.
 * (3) ArchitectureTest erzwingt, dass das "web"-Paket (Controller + Templates) keine
 *     "domain"-Entitäten direkt rendert, sondern ausschließlich DTOs aus "dto" verwendet.
 */
public record NavigationNode(
        String title,
        String slugPath,
        String iconRef,
        boolean dmOnly,
        boolean currentPage,
        List<NavigationNode> children
) {
}
