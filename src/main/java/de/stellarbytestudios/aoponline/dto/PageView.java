package de.stellarbytestudios.aoponline.dto;

import java.util.List;

/**
 * Alles, was die Templates {@code pages/content-page.html} benötigen, um eine Kapitelseite
 * darzustellen - bereits sprachaufgelöst (inkl. Fallback auf Deutsch) und mit aufgelösten
 * Inline-Tags (siehe {@code InlineTagResolverService}).
 */
public record PageView(
        String title,
        String slugPath,
        String bodyHtml,
        boolean dmOnly,
        boolean usingFallbackLocale,
        List<DataTableView> tables,
        List<BreadcrumbItem> breadcrumbs
) {
    public record DataTableView(String caption, List<ColumnView> columns, List<java.util.Map<String, String>> rows) {}

    public record ColumnView(String key, String label, boolean filterable, boolean sortable) {}

    public record BreadcrumbItem(String title, String slugPath) {}
}
