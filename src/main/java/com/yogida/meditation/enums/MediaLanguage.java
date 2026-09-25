package com.yogida.meditation.enums;

/**
 * The language a media item is recorded in. Each row carries exactly one — a translation is a
 * separate row with its own audio.
 *
 * <p>The constants are lowercase on purpose, against the convention every other enum here
 * follows. They are ISO 639-1 codes, and lowercase lets the same spelling pass unconverted
 * through the {@code ?language=} query parameter (Spring binds with a case-sensitive
 * {@code valueOf}), the JSON body, the {@code media.language} column and the generated
 * TypeScript union. Upper-casing them would need a converter at each of those four edges.
 *
 * <p>Adding a language means extending {@code chk_media_language} in a new changeset.
 */
public enum MediaLanguage {
    ru,
    en;

    /** What a row gets when the writer does not say, and what the catalogue serves when the caller does not ask. */
    public static final MediaLanguage DEFAULT = ru;
}
