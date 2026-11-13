package com.readwell;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/** Tests for {@link SearchIndex} and its shared normalise() method (KAN-19, KAN-22, KAN-25). */
class SearchIndexTest {

    private final SearchIndex index = new SearchIndex(new GutenbergParser().parse(SampleTexts.BEOWULF_SAMPLE));

    @Test
    void normaliseLowerCasesAndDropsPunctuation() {
        assertEquals(List.of("grendel", "the", "grim", "to", "hrothgar", "s", "hall"),
                SearchIndex.normalise("GRENDEL the grim, to Hrothgar's hall."));
    }

    @Test
    void normaliseTreatsLineBreaksAndSpacesAsSeparators() {
        assertEquals(List.of("from", "the", "moor", "grendel"),
                SearchIndex.normalise("from   the moor,\nGrendel"));
    }

    @Test
    void normaliseKeepsNonEnglishLetters() {
        assertEquals(List.of("æschere", "ðeow"), SearchIndex.normalise("Æschere ÐEOW"));
    }

    @Test
    void normaliseReturnsEmptyListWhenThereAreNoWords() {
        assertTrue(SearchIndex.normalise(null).isEmpty());
        assertTrue(SearchIndex.normalise("").isEmpty());
        assertTrue(SearchIndex.normalise("   ").isEmpty());
        assertTrue(SearchIndex.normalise("?! ...").isEmpty());
    }

    @Test
    void lookupIsCaseInsensitive() {
        List<Location> expected = List.of(new Location(2, 1));
        assertEquals(expected, index.lookup("grendel"));
        assertEquals(expected, index.lookup("Grendel"));
        assertEquals(expected, index.lookup("GRENDEL"));
    }

    @Test
    void paragraphIsListedOnceEvenIfWordAppearsTwice() {
        // "Grendel" appears twice in section 2, paragraph 1.
        assertEquals(1, index.lookup("grendel").size());
    }

    @Test
    void locationsAreInReadingOrder() {
        assertEquals(List.of(new Location(2, 1), new Location(2, 2)), index.lookup("hrothgar"));
    }

    @Test
    void introductionIsIndexed() {
        assertEquals(List.of(new Location(0, 2)), index.lookup("translated"));
    }

    @Test
    void gutenbergFooterIsNotIndexed() {
        assertFalse(index.contains("licence"));
    }

    @Test
    void unknownWordReturnsEmptyList() {
        assertTrue(index.lookup("dragon").isEmpty());
        assertFalse(index.contains("dragon"));
    }

    @Test
    void lookupRejectsMoreOrLessThanOneWord() {
        assertThrows(IllegalArgumentException.class, () -> index.lookup("grendel hall"));
        assertThrows(IllegalArgumentException.class, () -> index.lookup("  "));
    }

    @Test
    void lookupResultCannotBeChanged() {
        List<Location> locations = index.lookup("grendel");
        assertThrows(UnsupportedOperationException.class, () -> locations.add(new Location(1, 1)));
    }

    @Test
    void sizeCountsDistinctWords() {
        SearchIndex small = new SearchIndex(new GutenbergParser().parse("Alpha beta alpha.\n\nBETA gamma."));
        assertEquals(3, small.size());
    }
}
