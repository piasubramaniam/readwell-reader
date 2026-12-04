package com.readwell;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

/**
 * Acceptance tests against the real Beowulf text (KAN-26): Project Gutenberg
 * #16328, translated by J. Lesslie Hall, stored in {@code src/test/resources/beowulf.txt}.
 *
 * <p>The poem has 43 numbered parts (I. to XLIII.). Everything before part I
 * (title page, preface, glossary, contents) is the introduction.
 */
class BeowulfAcceptanceTest {

    private static final String[] ROMAN = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X",
        "XI", "XII", "XIII", "XIV", "XV", "XVI", "XVII", "XVIII", "XIX", "XX",
        "XXI", "XXII", "XXIII", "XXIV", "XXV", "XXVI", "XXVII", "XXVIII", "XXIX", "XXX",
        "XXXI", "XXXII", "XXXIII", "XXXIV", "XXXV", "XXXVI", "XXXVII", "XXXVIII", "XXXIX", "XL",
        "XLI", "XLII", "XLIII"};

    private final Path file = beowulfPath();
    private final String text = load(file);
    private final Book book = new GutenbergParser().parse(text);
    private final SearchEngine engine = new SearchEngine(book);

    private static Path beowulfPath() {
        URL url = BeowulfAcceptanceTest.class.getResource("/beowulf.txt");
        assertNotNull(url, "src/test/resources/beowulf.txt is missing");
        try {
            return Path.of(url.toURI());
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static String load(Path path) {
        try {
            return new BookLoader().load(path);
        } catch (BookLoadException e) {
            throw new AssertionError("The real Beowulf file must load: " + e.getMessage(), e);
        }
    }

    @Test
    void loadsTheRealFile() {
        assertTrue(text.length() > 250_000, "length " + text.length());
        assertEquals("Beowulf: An Anglo-Saxon Epic Poem", book.getTitle());
    }

    @Test
    void findsAllFortyThreePartsInOrder() {
        List<Section> sections = book.getSections();
        assertEquals(44, sections.size());
        assertEquals(GutenbergParser.INTRODUCTION_TITLE, sections.get(0).getTitle());
        for (int i = 1; i <= 43; i++) {
            assertEquals(i, sections.get(i).getId());
            assertEquals(ROMAN[i - 1] + ".", sections.get(i).getTitle());
            assertFalse(sections.get(i).getParagraphs().isEmpty(), "Part " + ROMAN[i - 1] + " has no text");
        }
    }

    @Test
    void partTitlesAreTheFirstParagraphOfEachPart() {
        assertEquals("THE LIFE AND DEATH OF SCYLD.", book.getSection(1).getParagraph(1).getText());
        assertEquals("GRENDEL THE MURDERER.", book.getSection(3).getParagraph(1).getText());
    }

    @Test
    void keepsIntroductoryMaterial() {
        boolean hasPreface = false;
        for (Paragraph paragraph : book.getSection(0).getParagraphs()) {
            hasPreface |= paragraph.getText().strip().equals("PREFACE.");
        }
        assertTrue(hasPreface, "The preface should be part of the introduction");
        assertFalse(engine.search("preface").isEmpty());
    }

    @Test
    void doesNotIncludeTheGutenbergLicence() {
        assertTrue(engine.search("Project Gutenberg Literary Archive Foundation").isEmpty());
    }

    @Test
    void noTextIsLost() {
        List<String> expected = new ArrayList<>();
        boolean inBody = false;
        for (String line : text.replace("\r\n", "\n").split("\n", -1)) {
            if (line.contains("*** START OF")) {
                inBody = true;
            } else if (line.contains("*** END OF")) {
                break;
            } else if (inBody && !line.isBlank()) {
                expected.add(line.strip());
            }
        }
        List<String> actual = new ArrayList<>();
        for (Section section : book.getSections()) {
            if (section.getId() != 0) {
                actual.add(section.getTitle());
            }
            for (Paragraph paragraph : section.getParagraphs()) {
                for (String line : paragraph.getText().split("\n", -1)) {
                    actual.add(line.strip());
                }
            }
        }
        assertEquals(expected, actual);
    }

    @Test
    void findsMainCharacters() {
        for (String name : List.of("Beowulf", "Grendel", "Hrothgar", "Scyld", "Unferth")) {
            List<SearchResult> results = engine.search(name);
            assertFalse(results.isEmpty(), name);
            for (SearchResult result : results) {
                assertTrue(result.passage().toLowerCase(Locale.ROOT).contains(name.toLowerCase(Locale.ROOT)),
                        name + " not in " + result.location());
            }
        }
    }

    @Test
    void searchIsCaseInsensitiveOnTheRealText() {
        List<SearchResult> lower = engine.search("grendel");
        assertEquals(lower, engine.search("Grendel"));
        assertEquals(lower, engine.search("GRENDEL"));
    }

    @Test
    void findsAPhrase() {
        List<Location> locations = new ArrayList<>();
        for (SearchResult result : engine.search("Grendel the murderer")) {
            locations.add(result.location());
        }
        assertTrue(locations.contains(new Location(3, 1)), locations.toString());
    }

    @Test
    void unknownWordGivesNoResults() {
        assertTrue(engine.search("smartphone").isEmpty());
    }

    @Test
    void fullFlowThroughTheMenu() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        String input = String.join("\n", "1", file.toString(), "2", "Grendel the murderer", "2", "smartphone", "0");
        new ReadWellApp(new BufferedReader(new StringReader(input)), out).run();
        String output = bytes.toString(StandardCharsets.UTF_8);

        assertTrue(output.contains("Loaded \"Beowulf: An Anglo-Saxon Epic Poem\": 44 sections"), output);
        assertTrue(output.contains("[Section 3 (III.), Paragraph 1]"), output);
        assertTrue(output.contains("No results found for \"smartphone\""), output);
    }

    /**
     * Verifies that every section and paragraph in Beowulf
     * can be retrieved by its location (KAN-19, KAN-62).
     */
    @Test
    void everyParagraphIsRetrievableByLocation() {
        int verifiedParagraphs = 0;

        for (Section section : book.getSections()) {
            assertEquals(section, book.getSection(section.getId()));

            for (int i = 0; i < section.getParagraphs().size(); i++) {
                Paragraph expected = section.getParagraphs().get(i);
                Location location = new Location(section.getId(), i + 1);

                Paragraph actual = book.getParagraph(location);

                assertEquals(expected.getText(), actual.getText(),
                        "Incorrect paragraph at " + location);

                verifiedParagraphs++;
            }
        }

        assertTrue(verifiedParagraphs > 0);
        assertEquals(book.paragraphCount(), verifiedParagraphs);
    }

}
