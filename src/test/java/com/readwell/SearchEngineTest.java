package com.readwell;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Tests for {@link SearchEngine}: word and phrase search (KAN-20, KAN-21, KAN-22, KAN-25). */
class SearchEngineTest {

    private final SearchEngine engine = new SearchEngine(new GutenbergParser().parse(SampleTexts.BEOWULF_SAMPLE));

    private static List<Location> locations(List<SearchResult> results) {
        List<Location> locations = new ArrayList<>();
        for (SearchResult result : results) {
            locations.add(result.location());
        }
        return locations;
    }

    @Test
    void findsSingleWord() {
        assertEquals(List.of(new Location(3, 1)), locations(engine.search("mighty")));
    }

    @Test
    void searchIsCaseInsensitive() {
        List<Location> expected = List.of(new Location(2, 1));
        assertEquals(expected, locations(engine.search("grendel")));
        assertEquals(expected, locations(engine.search("Grendel")));
        assertEquals(expected, locations(engine.search("GRENDEL")));
    }

    @Test
    void resultsAreInReadingOrder() {
        assertEquals(List.of(new Location(2, 1), new Location(2, 2)), locations(engine.search("Hrothgar")));
    }

    @Test
    void findsPhrase() {
        assertEquals(List.of(new Location(2, 1)), locations(engine.search("the grim")));
    }

    @Test
    void phraseMatchIgnoresPunctuationAndLineBreaks() {
        // "from the moor,\nGRENDEL the grim" spans a comma and a line break.
        assertEquals(List.of(new Location(2, 1)), locations(engine.search("moor grendel")));
    }

    @Test
    void phraseNeedsWordsNextToEachOther() {
        // Both words are in the same paragraph, but not together.
        assertTrue(engine.search("grendel hall").isEmpty());
    }

    @Test
    void phraseNeedsWordsInOrder() {
        assertTrue(engine.search("grim the").isEmpty());
    }

    @Test
    void phraseAcrossTwoParagraphsIsNotFound() {
        // "...Hrothgar's hall." ends paragraph 1 and "Hrothgar's warriors" starts paragraph 2.
        assertTrue(engine.search("hall hrothgar").isEmpty());
    }

    @Test
    void unknownWordGivesNoResults() {
        assertTrue(engine.search("dragon").isEmpty());
        assertTrue(engine.search("grendel dragon").isEmpty());
    }

    @Test
    void introductionIsSearchable() {
        List<SearchResult> results = engine.search("translated");
        assertEquals(1, results.size());
        assertEquals(GutenbergParser.INTRODUCTION_TITLE, results.get(0).sectionTitle());
    }

    @Test
    void resultHasSectionTitleAndExactPassage() {
        SearchResult result = engine.search("warriors").get(0);
        assertEquals(new Location(2, 2), result.location());
        assertEquals("II.", result.sectionTitle());
        assertEquals("Hrothgar's warriors slept.", result.passage());
        assertTrue(result.format().startsWith("[Section 2 (II.), Paragraph 2]"));
    }

    @Test
    void emptyQueryIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> engine.search(""));
        assertThrows(IllegalArgumentException.class, () -> engine.search("   "));
        assertThrows(IllegalArgumentException.class, () -> engine.search("?!"));
        assertThrows(IllegalArgumentException.class, () -> engine.search(null));
    }

    @Test
    void worksOnAnyText() {
        SearchEngine other = new SearchEngine(new GutenbergParser().parse("Alpha beta.\n\nGamma ALPHA."));
        assertEquals(2, other.search("alpha").size());
    }
}
