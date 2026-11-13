package com.readwell;

/**
 * Where a paragraph sits in a {@link Book}: its section ID and its paragraph ID
 * within that section. Both are 1-based, except that section 0 is the
 * introduction (any text before the first section heading).
 *
 * <p>Used by {@link SearchIndex} to record where each word appears and by
 * {@link SearchResult} to show where a match was found (KAN-19, KAN-21).
 *
 * @param sectionId   the section number (0 = introduction)
 * @param paragraphId the paragraph number within the section, starting at 1
 */
public record Location(int sectionId, int paragraphId) {

    /**
     * Creates a location and checks that both IDs are valid.
     *
     * @throws IllegalArgumentException if sectionId is negative or paragraphId is below 1
     */
    public Location {
        if (sectionId < 0) {
            throw new IllegalArgumentException("sectionId must be 0 or more, was " + sectionId);
        }
        if (paragraphId < 1) {
            throw new IllegalArgumentException("paragraphId must be 1 or more, was " + paragraphId);
        }
    }

    /**
     * Returns a short label for display, e.g. {@code "Section 3, Paragraph 2"}.
     *
     * @return the label
     */
    public String label() {
        return "Section " + sectionId + ", Paragraph " + paragraphId;
    }

    @Override
    public String toString() {
        return label();
    }
}
