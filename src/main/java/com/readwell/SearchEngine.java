package com.readwell;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Finds the paragraphs that contain a word or phrase (KAN-20, KAN-22).
 *
 * <p>Search runs in two steps:
 * <ol>
 *   <li><b>Candidates:</b> use the {@link SearchIndex} to find the paragraphs that
 *       contain <em>every</em> word of the query. This is fast and rules out
 *       most of the book.</li>
 *   <li><b>Phrase check:</b> for a query of more than one word, keep only the
 *       candidates where the words appear next to each other, in order.</li>
 * </ol>
 * The query and the text both go through {@link SearchIndex#normalise(String)},
 * so case, punctuation and line breaks inside a paragraph don't matter.
 * A phrase that runs across two paragraphs is not found.
 */
public class SearchEngine {

    private final Book book;
    private final SearchIndex index;

    /**
     * Creates a search engine using a parsed book and its existing index.
     *
     * @param book  the parsed book
     * @param index the index built for that book
     * @throws NullPointerException if the book or index is null
     */
    public SearchEngine(Book book, SearchIndex index) {
        this.book = Objects.requireNonNull(book, "book");
        this.index = Objects.requireNonNull(index, "index");
    }

    /**
     * Creates an engine and builds its index.
     *
     * @param book the parsed book
     */
    public SearchEngine(Book book) {
        this(book, new SearchIndex(book));
    }

    /**
     * Searches for a word or phrase.
     *
     * @param query the word or phrase the user typed
     * @return the matching passages in reading order (empty if nothing matches)
     * @throws IllegalArgumentException if the query is empty or has no letters or digits
     */
    public List<SearchResult> search(String query) {
        List<String> words = SearchIndex.normalise(query);
        if (words.isEmpty()) {
            throw new IllegalArgumentException("Please enter a word or phrase to search for.");
        }

        // Step 1: paragraphs that contain every word of the query.
        List<Location> candidates = findCandidates(words);

        // Step 2: for phrases, keep only paragraphs where the words appear together, in order.
        List<SearchResult> results = new ArrayList<>();
        for (Location location : candidates) {
            Paragraph paragraph = book.getParagraph(location);
            if (words.size() == 1 || containsPhrase(paragraph.getText(), words)) {
                String sectionTitle = book.getSection(location.sectionId()).getTitle();
                results.add(new SearchResult(location, sectionTitle, paragraph.getText()));
            }
        }
        return results;
    }

    /** Intersects the index entries of all words, keeping reading order. */
    private List<Location> findCandidates(List<String> words) {
        List<List<Location>> lists = new ArrayList<>();
        for (String word : new HashSet<>(words)) {
            List<Location> locations = index.lookup(word);
            if (locations.isEmpty()) {
                return List.of(); // one word is missing from the book, so nothing can match
            }
            lists.add(locations);
        }
        // Start from the shortest list: it limits the candidates the most.
        lists.sort((a, b) -> Integer.compare(a.size(), b.size()));
        List<Location> candidates = new ArrayList<>(lists.get(0));
        for (int i = 1; i < lists.size(); i++) {
            Set<Location> other = new HashSet<>(lists.get(i));
            candidates.removeIf(location -> !other.contains(location));
        }
        return candidates;
    }

    /** True if the normalised words appear next to each other, in order, in the text. */
    private static boolean containsPhrase(String text, List<String> phrase) {
        return Collections.indexOfSubList(SearchIndex.normalise(text), phrase) >= 0;
    }
}
