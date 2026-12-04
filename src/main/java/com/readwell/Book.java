package com.readwell;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * A parsed book: an ordered list of sections, each holding paragraphs. Built by
 * {@link GutenbergParser} (KAN-19).
 */
public final class Book {

	private final String title;
	private final List<Section> sections;

	/**
	 * Sections by name, e.g. "introduction" or "xii", in reading order (KAN-51).
	 */
	private final Map<String, Section> sectionsByName = new LinkedHashMap<>();

	/**
	 * Creates a book.
	 *
	 * @param title    the book title, or a placeholder if it is unknown
	 * @param sections the sections in reading order
	 */
	public Book(String title, List<Section> sections) {
		this.title = Objects.requireNonNull(title, "title");
		this.sections = List.copyOf(sections);
		for (Section section : this.sections) {
			sectionsByName.putIfAbsent(sectionKey(section.getTitle()), section);
		}

	}

	/**
	 * Returns the title of the parsed book.
	 *
	 * @return the book title
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * Returns all sections of the book in reading order.
	 *
	 * @return the sections in reading order (read-only)
	 */
	public List<Section> getSections() {
		return Collections.unmodifiableList(sections);
	}

	/**
	 * Returns a section by its ID.
	 *
	 * @param sectionId the section ID
	 * @return the section
	 * @throws IllegalArgumentException if there is no section with that ID
	 */
	public Section getSection(int sectionId) {
		for (Section section : sections) {
			if (section.getId() == sectionId) {
				return section;
			}
		}
		throw new IllegalArgumentException("No section with id " + sectionId);
	}
	 /**
     * Finds a section from what the reader typed: a section number such as "12",
     * or a section name such as "XII", "xii.", "Introduction" or "chapter XII".
     *
     * @param input the section number or name typed by the reader
     * @return the matching section
     * @throws IllegalArgumentException if the input is empty or no section matches
     */
    public Section findSection(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Please enter a section number or name.");
        }
        String key = sectionKey(input);
        if (key.startsWith("chapter ")) {
            key = key.substring("chapter ".length()).strip();
        } else if (key.startsWith("section ")) {
            key = key.substring("section ".length()).strip();
        }
        if (key.matches("\\d{1,9}")) {
            return getSection(Integer.parseInt(key));
        }
        Section section = sectionsByName.get(key);
        if (section == null) {
            throw new IllegalArgumentException("No section called \"" + input.strip() + "\".");
        }
        return section;
    }

	/**
	 * Returns the paragraph at a location.
	 *
	 * @param location the location
	 * @return the paragraph
	 */
	public Paragraph getParagraph(Location location) {
		return getSection(location.sectionId()).getParagraph(location.paragraphId());
	}

	/**
	 * Counts the paragraphs across all sections of the book.
	 *
	 * @return the total number of paragraphs in all sections
	 */
	public int paragraphCount() {
		int count = 0;
		for (Section section : sections) {
			count += section.getParagraphs().size();
		}
		return count;
	}

	/**
	 * Turns a section name such as "XII." or "Introduction" into a lookup key such
	 * as "xii" or "introduction".
	 *
	 * @param name the section name or heading
	 * @return the normalised key
	 */
	private static String sectionKey(String name) {
		String key = name.strip().toLowerCase(Locale.ROOT);
		if (key.endsWith(".")) {
			key = key.substring(0, key.length() - 1);
		}
		return key;
	}
}
