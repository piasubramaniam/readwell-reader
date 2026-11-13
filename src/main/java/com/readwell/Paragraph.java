package com.readwell;

import java.util.Objects;

/**
 * One paragraph of a book: a block of text separated from the next by one or
 * more blank lines. The text is stored exactly as it appears in the source
 * file, so nothing is lost (KAN-17, KAN-19).
 */
public final class Paragraph {

    private final Location location;
    private final String text;

    /**
     * Creates a paragraph.
     *
     * @param location where the paragraph sits in the book
     * @param text     the paragraph text, exactly as in the source
     */
    public Paragraph(Location location, String text) {
        this.location = Objects.requireNonNull(location, "location");
        this.text = Objects.requireNonNull(text, "text");
    }

    /** @return where this paragraph sits in the book */
    public Location getLocation() {
        return location;
    }

    /** @return the paragraph ID within its section (1-based) */
    public int getId() {
        return location.paragraphId();
    }

    /** @return the paragraph text, exactly as in the source */
    public String getText() {
        return text;
    }

    @Override
    public String toString() {
        return location.label() + ": " + text;
    }
}
