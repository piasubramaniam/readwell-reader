package com.readwell;

import java.util.Objects;

/**
 * One search match: the passage plus where it is in the book, ready to be
 * shown to the user (KAN-21).
 *
 * @param location     the section and paragraph IDs
 * @param sectionTitle the heading of the section, e.g. {@code "IV."}
 * @param passage      the full paragraph text, exactly as in the source
 */
public record SearchResult(Location location, String sectionTitle, String passage) {

    /** Checks that no field is null. */
    public SearchResult {
        Objects.requireNonNull(location, "location");
        Objects.requireNonNull(sectionTitle, "sectionTitle");
        Objects.requireNonNull(passage, "passage");
    }

    /**
     * Formats the result for the console, e.g.
     * <pre>
     * [Section 4 (IV.), Paragraph 2]
     * ...passage text...
     * </pre>
     *
     * @return the formatted result
     */
    public String format() {
        return "[Section " + location.sectionId() + " (" + sectionTitle + "), Paragraph "
                + location.paragraphId() + "]" + System.lineSeparator() + passage;
    }

    @Override
    public String toString() {
        return format();
    }
}
