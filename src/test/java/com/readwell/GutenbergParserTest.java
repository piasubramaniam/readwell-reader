package com.readwell;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/** Tests for {@link GutenbergParser} (KAN-17, KAN-18, KAN-25). */
class GutenbergParserTest {

    private final GutenbergParser parser = new GutenbergParser();
    private final Book book = parser.parse(SampleTexts.BEOWULF_SAMPLE);

    private static List<String> titles(Book book) {
        List<String> titles = new ArrayList<>();
        for (Section section : book.getSections()) {
            titles.add(section.getTitle());
        }
        return titles;
    }

    @Test
    void readsTitleFromGutenbergHeader() {
        assertEquals("Beowulf", book.getTitle());
    }

    @Test
    void detectsSectionsFromHeadings() {
        assertEquals(List.of("Introduction", "I.", "II.", "III."), titles(book));
        for (int i = 0; i < book.getSections().size(); i++) {
            assertEquals(i, book.getSections().get(i).getId());
        }
    }

    @Test
    void keepsIntroductoryMaterial() {
        Section intro = book.getSection(0);
        assertEquals(2, intro.getParagraphs().size());
        assertEquals("BEOWULF", intro.getParagraph(1).getText());
        assertEquals("Translated by A. Translator.", intro.getParagraph(2).getText());
    }

    @Test
    void removesGutenbergHeaderAndFooter() {
        for (Section section : book.getSections()) {
            for (Paragraph paragraph : section.getParagraphs()) {
                assertFalse(paragraph.getText().contains("Project Gutenberg"), paragraph.getText());
                assertFalse(paragraph.getText().contains("Licence"), paragraph.getText());
            }
        }
    }

    @Test
    void preservesParagraphTextExactly() {
        assertEquals("Lo, praise of the prowess of people-kings\n"
                + "of spear-armed Danes, in days long sped,\n"
                + "we have heard.", book.getSection(1).getParagraph(1).getText());
    }

    @Test
    void handlesSeveralBlankLinesAndWhitespaceOnlyLines() {
        // Section 1 is followed by three blank lines; section 2's paragraphs are split by a line of spaces.
        assertEquals(1, book.getSection(1).getParagraphs().size());
        Section second = book.getSection(2);
        assertEquals(2, second.getParagraphs().size());
        assertEquals("Hrothgar's warriors slept.", second.getParagraph(2).getText());
    }

    @Test
    void windowsLineEndingsGiveTheSameResult() {
        Book windows = parser.parse(SampleTexts.BEOWULF_SAMPLE.replace("\n", "\r\n"));
        assertEquals(titles(book), titles(windows));
        assertEquals(book.paragraphCount(), windows.paragraphCount());
        assertEquals(book.getSection(1).getParagraph(1).getText(), windows.getSection(1).getParagraph(1).getText());
    }

    @Test
    void textWithoutGutenbergMarkersIsKeptWhole() {
        Book plain = parser.parse("A first paragraph.\n\nCHAPTER 1\n\nThe story begins.");
        assertEquals(List.of("Introduction", "CHAPTER 1"), titles(plain));
        assertEquals("Untitled", plain.getTitle());
        assertEquals(2, plain.paragraphCount());
    }

    @Test
    void textWithoutHeadingsBecomesOneIntroductionSection() {
        Book plain = parser.parse("One.\n\nTwo.\n\nThree.");
        assertEquals(List.of("Introduction"), titles(plain));
        assertEquals(3, plain.paragraphCount());
    }

    @Test
    void noIntroductionSectionWhenTextStartsWithHeading() {
        Book plain = parser.parse("I.\n\nFirst part.\n\nII.\n\nSecond part.");
        assertEquals(List.of("I.", "II."), titles(plain));
        assertEquals(1, plain.getSections().get(0).getId());
    }

    @Test
    void recognisesCommonHeadings() {
        for (String heading : List.of("I", "IV.", "XLIII.", "12", "7.", "CHAPTER 3", "Chapter IV. The Hall",
                "BOOK II", "Fitt 3", "PRELUDE", "Prologue", "  II.  ")) {
            assertTrue(parser.isHeading(heading), heading);
        }
    }

    @Test
    void ordinaryLinesAreNotHeadings() {
        for (String line : List.of("", "   ", "BEOWULF", "I am here", "iv", "IIII", "Chapter",
                "In the chapter 3 we read", "Lo, praise of the prowess of people-kings")) {
            assertFalse(parser.isHeading(line), line);
        }
    }

    @Test
    void headingInsideALongerParagraphIsNotASection() {
        Book plain = parser.parse("Intro.\n\nIV.\nThis line belongs to the same block.");
        assertEquals(List.of("Introduction"), titles(plain));
    }

    @Test
    void customHeadingPatternsCanBeUsed() {
        GutenbergParser custom = new GutenbergParser(List.of(Pattern.compile("^== .+ ==$")));
        Book other = custom.parse("== Start ==\n\nText.\n\nIV.\n\nMore text.");
        assertEquals(List.of("== Start =="), titles(other));
        assertEquals(3, other.paragraphCount());
    }

    @Test
    void emptyPatternListIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new GutenbergParser(List.of()));
    }

    /**
     * Verifies that indentation, internal spacing, tabs and
     * trailing spaces are preserved within paragraphs
     * during parsing (KAN-17, KAN-18, KAN-62).
     */
    @Test
    void preservesIndentationAndWhitespaceExactly() {
        String expected = "    First line of verse.\n"
                + "\tSecond line of verse.\n"
                + "  Third  line of verse.  ";

        Book parsed = parser.parse("I.\n\n" + expected);

        assertEquals(1, parsed.paragraphCount());
        assertEquals(expected,
                parsed.getSection(1).getParagraph(1).getText());
    }

}
