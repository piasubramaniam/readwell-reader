package com.readwell;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Calculates the most frequent words in a book (KAN-39).
 * Common words can optionally be excluded from the results.
 */
public class WordFrequency {

	private static final Set<String> COMMON_WORDS = Set.of(
	        "the", "and", "of", "to", "a", "in", "is",
	        "it", "that", "for", "on", "with", "as",
	        "was", "at", "by", "an", "be", "are", "or",
	        "he", "his", "him", "she", "her", "they",
	        "them", "their", "we", "our", "you", "your",
	        "i", "me", "my", "then", "from", "had",
	        "has", "have", "not", "but", "were", "this"
	);

	private static final Pattern WORD_PATTERN =
	        Pattern.compile("\\p{L}+(?:['’]\\p{L}+)*");

    /**
     * Creates a word frequency analyser for calculating
     * word occurrences in supplied text.
     */
    public WordFrequency() {
    }

    /**
     * Returns the most frequent words in the supplied text.
     * Words are counted without regard to case and sorted
     * by descending frequency, with ties ordered alphabetically.
     *
     * @param paragraphs the paragraphs to analyse
     * @param limit maximum number of results
     * @param ignoreCommon whether to exclude common words
     * @return words and their counts in frequency order
     * @throws IllegalArgumentException if the limit is less than one
     */
    public List<Map.Entry<String, Integer>> topWords(
            List<String> paragraphs, int limit,
            boolean ignoreCommon) {

        if (limit <= 0) {
            throw new IllegalArgumentException(
                    "Number of words must be greater than zero.");
        }

        Map<String, Integer> counts = new HashMap<>();

        for (String paragraph : paragraphs) {
            Matcher matcher = WORD_PATTERN.matcher(
                    paragraph.toLowerCase(Locale.ROOT));

            while (matcher.find()) {
                String word = matcher.group();

                if (ignoreCommon && COMMON_WORDS.contains(word)) {
                    continue;
                }

                counts.merge(word, 1, Integer::sum);
            }
        }

        return counts.entrySet().stream()
                .sorted((a, b) -> {
                    int comparison = Integer.compare(
                            b.getValue(), a.getValue());

                    return comparison != 0
                            ? comparison
                            : a.getKey().compareTo(b.getKey());
                })
                .limit(limit)
                .toList();
    }
}
