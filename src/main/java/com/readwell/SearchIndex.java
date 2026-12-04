package com.readwell;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Maps every word in a book to the paragraphs it appears in (KAN-19).
 *
 * <p>The index is a {@code HashMap<String, List<Location>>}: looking a word up
 * takes constant time, and each location points back to its section and
 * paragraph. Each list is in reading order and holds a paragraph only once,
 * even if the word appears there several times.
 *
 * <p>The index and {@link SearchEngine} both use {@link #normalise(String)},
 * so the text and the search query are always split and lower-cased the same
 * way. This is what makes search case-insensitive (KAN-22).
 */
public class SearchIndex {

    /** A word is a run of letters or digits, in any alphabet (e.g. "Hrothgar", "Æschere"). */
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]+");

    private final Map<String, List<Location>> index = new HashMap<>();

    /**
     * Builds the index for a book.
     *
     * @param book the parsed book
     */
    public SearchIndex(Book book) {
        Objects.requireNonNull(book, "book");
        for (Section section : book.getSections()) {
            for (Paragraph paragraph : section.getParagraphs()) {
                for (String word : normalise(paragraph.getText())) {
                    List<Location> locations = index.computeIfAbsent(word, w -> new ArrayList<>());
                    // Paragraphs are added in order, so a repeat can only be the last entry.
                    if (locations.isEmpty() || !locations.get(locations.size() - 1).equals(paragraph.getLocation())) {
                        locations.add(paragraph.getLocation());
                    }
                }
            }
        }
    }

    /**
     * Splits text into words and lower-cases them. Punctuation and line breaks
     * are dropped, so {@code "Grendel's"} becomes {@code ["grendel", "s"]} and
     * {@code "GRENDEL"} becomes {@code ["grendel"]}.
     *
     * <p>Used both when building the index and when searching, so the two always match.
     *
     * @param text any text, e.g. a paragraph or a search query
     * @return the normalised words in order (empty if there are none)
     */
    public static List<String> normalise(String text) {
        List<String> words = new ArrayList<>();
        if (text == null) {
            return words;
        }
        Matcher matcher = WORD.matcher(text);
        while (matcher.find()) {
            words.add(matcher.group().toLowerCase(Locale.ROOT));
        }
        return words;
    }

    /**
     * Returns the paragraphs that contain a word. The word is normalised
     * first, so case and surrounding punctuation don't matter.
     *
     * @param word a single word
     * @return the locations in reading order (read-only, empty if not found)
     * @throws IllegalArgumentException if {@code word} is not exactly one word
     */
    public List<Location> lookup(String word) {
        List<String> words = normalise(word);
        if (words.size() != 1) {
            throw new IllegalArgumentException("lookup expects exactly one word, got: \"" + word + "\"");
        }
        return Collections.unmodifiableList(index.getOrDefault(words.get(0), List.of()));
    }

    /**
     * Checks whether a word appears anywhere in the indexed book.
     *
     * @param word a single word
     * @return true if the word appears anywhere in the book
     * @throws IllegalArgumentException if the input does not
     *         normalise to exactly one word
     */
    public boolean contains(String word) {
        return !lookup(word).isEmpty();
    }

    /**
     * Returns the number of distinct words stored in the index.
     *
     * @return the number of different words in the index
     */
    public int size() {
        return index.size();
    }
}
