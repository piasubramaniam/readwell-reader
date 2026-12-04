package com.readwell;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A section of a book, such as a chapter or a numbered part of a poem.
 * Section 0 is the introduction: all text before the first heading (KAN-17).
 */
public final class Section {

    private final int id;
    private final String title;
    private final List<Paragraph> paragraphs = new ArrayList<>();

    /**
     * Creates an empty section.
     *
     * @param id    the section ID (0 = introduction)
     * @param title the heading as it appears in the text, e.g. {@code "I."}
     */
    public Section(int id, String title) {
        if (id < 0) {
            throw new IllegalArgumentException("Section id must be 0 or more, was " + id);
        }
        this.id = id;
        this.title = Objects.requireNonNull(title, "title");
    }

    /**
     * Adds a paragraph to the end of this section and gives it the next
     * paragraph ID.
     *
     * @param text the paragraph text
     * @return the new paragraph
     */
    public Paragraph addParagraph(String text) {
        Paragraph paragraph = new Paragraph(new Location(id, paragraphs.size() + 1), text);
        paragraphs.add(paragraph);
        return paragraph;
    }

    /**
     * Returns the unique identifier of this section.
     *
     * @return the section ID (0 = introduction)
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the heading of this section.
     *
     * @return the section heading
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns the paragraphs belonging to this section.
     *
     * @return the paragraphs in order (read-only)
     */
    public List<Paragraph> getParagraphs() {
        return Collections.unmodifiableList(paragraphs);
    }

    /**
     * Returns a paragraph by its ID.
     *
     * @param paragraphId the paragraph ID (1-based)
     * @return the paragraph
     * @throws IndexOutOfBoundsException if there is no paragraph with that ID
     */
    public Paragraph getParagraph(int paragraphId) {
        return paragraphs.get(paragraphId - 1);
    }

    @Override
    public String toString() {
        return "Section " + id + " (" + title + "), " + paragraphs.size() + " paragraphs";
    }
}
