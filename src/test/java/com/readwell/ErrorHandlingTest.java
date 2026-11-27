package com.readwell;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Error handling validation (KAN-27): the unhappy paths across loading,
 * parsing, searching and the menu, plus a check that no source text is lost.
 */
class ErrorHandlingTest {

    @TempDir
    Path tempDir;

    private final BookLoader loader = new BookLoader();
    private final GutenbergParser parser = new GutenbergParser();

    /** Runs the menu with the given input lines and returns everything it printed. */
    private static String runMenu(String... inputLines) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        new ReadWellApp(new BufferedReader(new StringReader(String.join("\n", inputLines))), out).run();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private static void assertContains(String text, String expected) {
        assertTrue(text.contains(expected), "Expected to find \"" + expected + "\" in:\n" + text);
    }

    // ---- Invalid or missing files ----

    @Test
    void missingFileIsReportedNotThrown() {
        String output = runMenu("1", tempDir.resolve("nope.txt").toString(), "0");
        assertContains(output, "Could not load the book: File not found");
        assertContains(output, ReadWellApp.MSG_GOODBYE);
    }

    @Test
    void folderInsteadOfFileIsRejected() {
        BookLoadException e = assertThrows(BookLoadException.class, () -> loader.load(tempDir));
        assertContains(e.getMessage(), "folder");
    }

    // ---- Unsupported formats ----

    @Test
    void unsupportedFormatsAreRejected() throws Exception {
        for (String name : List.of("book.pdf", "book.epub", "book.docx", "book.html", "book")) {
            Path file = Files.writeString(tempDir.resolve(name), "some content");
            BookLoadException e = assertThrows(BookLoadException.class, () -> loader.load(file), name);
            assertContains(e.getMessage(), "Unsupported file type");
        }
    }

    @Test
    void nonUtf8TextIsRejectedWithAHint() throws Exception {
        // "Hwæt" in ISO-8859-1: the "æ" byte (0xE6) is not valid UTF-8 on its own.
        Path latin1 = Files.write(tempDir.resolve("latin1.txt"), "Hwæt!".getBytes(StandardCharsets.ISO_8859_1));
        String output = runMenu("1", latin1.toString(), "0");
        assertContains(output, "not valid UTF-8");
        assertContains(output, "Save it as UTF-8");
    }

    // ---- Empty input ----

    @Test
    void emptyAndBlankFilesAreRejected() throws Exception {
        for (String content : List.of("", " ", "\n\n\n", "\t \r\n ")) {
            Path file = Files.writeString(tempDir.resolve("empty.txt"), content);
            BookLoadException e = assertThrows(BookLoadException.class, () -> loader.load(file));
            assertContains(e.getMessage(), "empty");
        }
    }

    @Test
    void emptyMenuInputIsHandled() {
        String output = runMenu("", "   ", "0");
        assertContains(output, "Invalid choice \"\"");
    }

    @Test
    void emptyPathIsHandled() {
        assertContains(runMenu("1", "", "0"), ReadWellApp.MSG_EMPTY_PATH);
        assertContains(runMenu("1", "\"\"", "0"), ReadWellApp.MSG_EMPTY_PATH);
    }

    @Test
    void emptyOrPunctuationOnlySearchIsHandled() throws Exception {
        Path book = Files.writeString(tempDir.resolve("beowulf.txt"), SampleTexts.BEOWULF_SAMPLE);
        String output = runMenu("1", book.toString(), "2", "", "2", "   ", "2", "...", "0");
        int count = output.split(java.util.regex.Pattern.quote(ReadWellApp.MSG_EMPTY_QUERY), -1).length - 1;
        assertEquals(3, count, output);
    }

    @Test
    void inputEndingMidwayDoesNotCrash() {
        // The user chooses "Load" and the input ends before a path is typed.
        assertContains(runMenu("1"), ReadWellApp.MSG_GOODBYE);
        assertContains(runMenu("2"), ReadWellApp.MSG_GOODBYE);
    }

    // ---- Unsuccessful searches ----

    @Test
    void unsuccessfulSearchesGiveEmptyResultsAndAMessage() throws Exception {
        SearchEngine engine = new SearchEngine(parser.parse(SampleTexts.BEOWULF_SAMPLE));
        assertTrue(engine.search("dragon").isEmpty());
        assertTrue(engine.search("Grendel dragon").isEmpty());
        assertTrue(engine.search("hall Grendel").isEmpty());

        Path book = Files.writeString(tempDir.resolve("beowulf.txt"), SampleTexts.BEOWULF_SAMPLE);
        assertContains(runMenu("1", book.toString(), "2", "dragon", "0"), "No results found for \"dragon\"");
    }

    @Test
    void wordsOnlyInTheLicenceTextAreNotFound() {
        SearchEngine engine = new SearchEngine(parser.parse(SampleTexts.BEOWULF_SAMPLE));
        assertTrue(engine.search("licence").isEmpty());
    }

    // ---- Unusual Gutenberg files ----

    @Test
    void fileWithOnlyGutenbergBoilerplateLoadsAsEmptyBook() {
        Book book = parser.parse("Title: Nothing\n\n*** START OF THE PROJECT GUTENBERG EBOOK X ***\n\n"
                + "*** END OF THE PROJECT GUTENBERG EBOOK X ***\nLicence.");
        assertEquals(0, book.getSections().size());
        assertTrue(new SearchEngine(book).search("licence").isEmpty());
    }

    @Test
    void missingEndMarkerKeepsTextToTheEnd() {
        Book book = parser.parse("*** START OF THE PROJECT GUTENBERG EBOOK X ***\n\nI.\n\nLast line of the book.");
        assertEquals("Last line of the book.", book.getSection(1).getParagraph(1).getText());
    }

    // ---- No source text is lost ----

    @Test
    void noTextIsLostFromTheSample() {
        assertEveryLineIsKept(SampleTexts.BEOWULF_SAMPLE);
    }

    @Test
    void noTextIsLostFromMessyInput() {
        String messy = String.join("\r\n",
                "Title: Messy",
                "*** START OF THE PROJECT GUTENBERG EBOOK MESSY ***",
                "Front matter with   irregular   spacing.\t",
                "\t",
                "  IV.  ",
                " \t ",
                "Hwæt! Þæt wæs gōd cyning.",
                "  Indented line kept as it is.",
                "",
                "",
                "",
                "CHAPTER 2. The Return",
                "Not a heading because it shares its block.",
                "*** END OF THE PROJECT GUTENBERG EBOOK MESSY ***",
                "Licence.");
        assertEveryLineIsKept(messy);
    }

    /**
     * Checks that every non-blank line between the Gutenberg markers ends up in
     * the book, as a section title or inside a paragraph, in the original order.
     */
    private void assertEveryLineIsKept(String raw) {
        List<String> expected = new ArrayList<>();
        boolean inBody = !raw.contains("*** START OF");
        for (String line : raw.replace("\r\n", "\n").split("\n", -1)) {
            if (line.contains("*** START OF")) {
                inBody = true;
            } else if (line.contains("*** END OF")) {
                break;
            } else if (inBody && !line.isBlank()) {
                expected.add(line.strip());
            }
        }

        List<String> actual = new ArrayList<>();
        for (Section section : parser.parse(raw).getSections()) {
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
}
