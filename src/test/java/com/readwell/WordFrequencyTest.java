package com.readwell;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Automated tests for word frequency statistics (KAN-39).
 */
class WordFrequencyTest {

    private final WordFrequency frequency = new WordFrequency();

    @Test
    void countsWordsIgnoringCase() {
        var results = frequency.topWords(
                List.of("Apple apple BANANA", "Apple banana"),
                10, false);

        assertEquals(List.of(
                Map.entry("apple", 3),
                Map.entry("banana", 2)), results);
    }

    @Test
    void excludesCommonWords() {
        var results = frequency.topWords(
                List.of("The fox and the dog"),
                10, true);

        assertEquals(List.of(
                Map.entry("dog", 1),
                Map.entry("fox", 1)), results);
    }

    @Test
    void respectsResultLimit() {
        var results = frequency.topWords(
                List.of("apple apple banana orange"),
                1, false);

        assertEquals(List.of(
                Map.entry("apple", 2)), results);
    }

    @Test
    void preservesApostrophes() {
        var results = frequency.topWords(
                List.of("don't don't hero's"),
                10, false);

        assertEquals(List.of(
                Map.entry("don't", 2),
                Map.entry("hero's", 1)), results);
    }

    @Test
    void rejectsInvalidLimit() {
        assertThrows(IllegalArgumentException.class,
                () -> frequency.topWords(
                        List.of("apple"), 0, false));
    }

    @Test
    void handlesEmptyText() {
        assertTrue(frequency.topWords(
                List.of(""), 10, false).isEmpty());
    }
}