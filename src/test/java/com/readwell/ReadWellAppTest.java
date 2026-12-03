package com.readwell;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests for the menu and its user-facing messages in {@link ReadWellApp} (KAN-23, KAN-24, KAN-25). */
class ReadWellAppTest {

    @TempDir
    Path tempDir;

    /** Runs the menu with the given input lines and returns everything it printed. */
    private static String run(String... inputLines) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        BufferedReader in = new BufferedReader(new StringReader(String.join("\n", inputLines)));
        new ReadWellApp(in, out).run();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private Path sampleBook() throws Exception {
        return Files.writeString(tempDir.resolve("beowulf.txt"), SampleTexts.BEOWULF_SAMPLE);
    }

    @Test
    void invalidMenuChoiceShowsMessage() {
        String output = run("9", "abc", "0");
        assertTrue(output.contains("Invalid choice \"9\""), output);
        assertTrue(output.contains("Invalid choice \"abc\""), output);
        assertTrue(output.contains(ReadWellApp.MSG_GOODBYE), output);
    }

    @Test
    void searchingBeforeLoadingShowsMessage() {
        String output = run("2", "3", "0");
        assertTrue(output.contains(ReadWellApp.MSG_NO_BOOK), output);
        assertFalse(output.contains("Word or phrase:"), output);
    }

    @Test
    void missingFileShowsLoadError() {
        String output = run("1", tempDir.resolve("missing.txt").toString(), "0");
        assertTrue(output.contains("Could not load the book: File not found"), output);
    }

    @Test
    void emptyPathShowsMessage() {
        String output = run("1", "   ", "0");
        assertTrue(output.contains(ReadWellApp.MSG_EMPTY_PATH), output);
    }

    @Test
    void loadingShowsSummary() throws Exception {
        String output = run("1", sampleBook().toString(), "0");
        assertTrue(output.contains("Loaded \"Beowulf\": 4 sections, 6 paragraphs."), output);
    }

    @Test
    void pathInQuotesIsAccepted() throws Exception {
        String output = run("1", "\"" + sampleBook() + "\"", "0");
        assertTrue(output.contains("Loaded \"Beowulf\""), output);
    }

    @Test
    void emptySearchShowsMessage() throws Exception {
        String output = run("1", sampleBook().toString(), "2", "   ", "2", "?!", "0");
        assertTrue(output.contains(ReadWellApp.MSG_EMPTY_QUERY), output);
    }

    @Test
    void searchWithoutResultsShowsMessage() throws Exception {
        String output = run("1", sampleBook().toString(), "2", "dragon", "0");
        assertTrue(output.contains("No results found for \"dragon\""), output);
    }

    @Test
    void searchShowsPassagesWithLocation() throws Exception {
        String output = run("1", sampleBook().toString(), "2", "GRENDEL", "0");
        assertTrue(output.contains("1 result(s) for \"GRENDEL\":"), output);
        assertTrue(output.contains("[Section 2 (II.), Paragraph 1]"), output);
        assertTrue(output.contains("Then Grendel came from the moor,"), output);
    }

    @Test
    void listSectionsShowsEverySection() throws Exception {
        String output = run("1", sampleBook().toString(), "3", "0");
        assertTrue(output.contains("0. Introduction (2 paragraphs)"), output);
        assertTrue(output.contains("3. III. (1 paragraphs)"), output);
    }

    @Test
    void endOfInputExitsWithoutCrashing() {
        String output = run("9");
        assertTrue(output.contains(ReadWellApp.MSG_GOODBYE), output);
    }

    @Test
    void failedLoadKeepsPreviousBook() throws Exception {
        BufferedReader in = new BufferedReader(new StringReader(""));
        ReadWellApp app = new ReadWellApp(in, new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
        assertTrue(app.loadBook(sampleBook().toString()));
        assertFalse(app.loadBook(tempDir.resolve("missing.txt").toString()));
        assertNotNull(app.getBook());
    }


    /**
     * Verifies that unsupported files produce a clear error
     * and return the user to the menu (KAN-16, KAN-23).
     */
    @Test
    void unsupportedFileDisplaysClearErrorAndReturnsToMenu() throws Exception {
        Path unsupportedFile = Files.writeString(
                tempDir.resolve("book.pdf"), "%PDF-1.4");

        String output = run("1", unsupportedFile.toString(), "0");

        assertTrue(output.contains(
                "Could not load the book: Unsupported file type"), output);
        assertTrue(output.lastIndexOf("Choose an option: ")
                > output.indexOf("Unsupported file type"), output);
        assertTrue(output.contains("Goodbye!"), output);
    }

    /**
     * Simulates an unreadable file to verify that the CLI
     * handles loading failures without crashing (KAN-16, KAN-23).
     */
    @Test
    void unreadableFileDisplaysClearErrorAndReturnsToMenu() {
        BookLoader unreadableLoader = new BookLoader() {
            @Override
            public String load(Path path) throws BookLoadException {
                throw new BookLoadException(
                        "The file cannot be read (check its permissions): " + path);
            }
        };

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(
                bytes, true, StandardCharsets.UTF_8);

        BufferedReader in = new BufferedReader(
                new StringReader("1\nunreadable.txt\n0"));

        new ReadWellApp(in, out, unreadableLoader,
                new GutenbergParser()).run();

        String output = bytes.toString(StandardCharsets.UTF_8);

        assertTrue(output.contains(
                "Could not load the book: The file cannot be read"), output);
        assertTrue(output.lastIndexOf("Choose an option: ")
                > output.indexOf("The file cannot be read"), output);
        assertTrue(output.contains("Goodbye!"), output);
    }

    /**
     * Verifies that the CLI displays its core menu options
     * and input prompt correctly (KAN-24).
     */
    @Test
    void menuDisplaysAllOptionsAndPrompt() {
        String output = run("0");

        assertTrue(output.contains("=== ReadWell Reader ==="), output);
        assertTrue(output.contains("1. Load a book"), output);
        assertTrue(output.contains("2. Search"), output);
        assertTrue(output.contains("3. List sections"), output);
        assertTrue(output.contains("0. Exit"), output);
        assertTrue(output.contains("Choose an option: "), output);
        assertTrue(output.contains("Goodbye!"), output);
    }

}
