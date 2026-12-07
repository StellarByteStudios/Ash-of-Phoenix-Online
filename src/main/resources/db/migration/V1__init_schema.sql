-- ================================================================================================
-- AoP-Online – initiales Datenbankschema
-- Siehe docs/ARCHITECTURE.md, Abschnitt "Datenmodell" für die fachliche Begründung.
-- Hinweis: ddl-auto=validate in application.yml bedeutet, dass Hibernate NIE eigenständig das
-- Schema verändert - jede Änderung läuft ausschließlich über eine neue, nummerierte Flyway-Datei.
-- ================================================================================================

CREATE TABLE tag (
    id          BIGSERIAL PRIMARY KEY,
    tag_key     VARCHAR(60)  NOT NULL UNIQUE,
    label_de    VARCHAR(120) NOT NULL,
    label_en    VARCHAR(120),
    icon_ref    VARCHAR(120) NOT NULL,
    target_chapter_id BIGINT -- Fremdschlüssel wird unten (nach Anlage von "chapter") ergänzt
);

CREATE TABLE chapter (
    id              BIGSERIAL PRIMARY KEY,
    slug            VARCHAR(120) NOT NULL,
    slug_path       VARCHAR(600) NOT NULL UNIQUE,
    parent_id       BIGINT REFERENCES chapter(id) ON DELETE CASCADE,
    order_index     INTEGER NOT NULL DEFAULT 0,
    visibility      VARCHAR(20) NOT NULL DEFAULT 'PLAYER',
    nav_icon_tag_id BIGINT REFERENCES tag(id),
    structural_only BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE INDEX idx_chapter_parent ON chapter(parent_id);

ALTER TABLE tag
    ADD CONSTRAINT fk_tag_target_chapter FOREIGN KEY (target_chapter_id) REFERENCES chapter(id);

CREATE TABLE page_content (
    id          BIGSERIAL PRIMARY KEY,
    chapter_id  BIGINT NOT NULL REFERENCES chapter(id) ON DELETE CASCADE,
    locale      VARCHAR(10) NOT NULL,
    title       VARCHAR(300) NOT NULL,
    body_html   TEXT NOT NULL,
    summary     VARCHAR(500),
    updated_at  TIMESTAMP NOT NULL,
    updated_by  VARCHAR(100),
    CONSTRAINT uq_page_content_chapter_locale UNIQUE (chapter_id, locale)
);

CREATE TABLE page_version (
    id              BIGSERIAL PRIMARY KEY,
    chapter_id      BIGINT NOT NULL REFERENCES chapter(id) ON DELETE CASCADE,
    locale          VARCHAR(10) NOT NULL,
    title           VARCHAR(300) NOT NULL,
    body_html       TEXT NOT NULL,
    edited_by       VARCHAR(100) NOT NULL,
    change_comment  VARCHAR(300),
    created_at      TIMESTAMP NOT NULL
);
CREATE INDEX idx_page_version_lookup ON page_version(chapter_id, locale, created_at);

CREATE TABLE data_table (
    id            BIGSERIAL PRIMARY KEY,
    chapter_id    BIGINT NOT NULL REFERENCES chapter(id) ON DELETE CASCADE,
    caption       VARCHAR(200),
    order_index   INTEGER NOT NULL DEFAULT 0,
    columns_json  TEXT NOT NULL,
    rows_json     TEXT NOT NULL
);

CREATE TABLE editor_account (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(80) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20) NOT NULL DEFAULT 'EDITOR',
    enabled       BOOLEAN NOT NULL DEFAULT TRUE
);
