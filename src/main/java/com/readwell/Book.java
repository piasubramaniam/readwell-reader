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

	/** @return the book title */
	public String getTitle() {
		return title;
	}

	/** @return the sections in reading order (read-only) */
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
	 * Returns the paragraph at a location.
	 *
	 * @param location the location
	 * @return the paragraph
	 */
	public Paragraph getParagraph(Location location) {
		return getSection(location.sectionId()).getParagraph(location.paragraphId());
	}

	/** @return the total number of paragraphs in all sections */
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
