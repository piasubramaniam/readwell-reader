package com.readwell;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * The command-line menu: load a book, search it, list its sections, show word
 * frequency statistics, go to a section, exit (KAN-24, KAN-39, KAN-51).
 *
 * <p>Every error ends in a clear message and returns to the menu instead of
 * crashing: invalid menu choices, searching before a book is loaded, empty
 * searches, searches with no results and files that fail to load (KAN-23).
 *
 * <p>Input and output are passed in, so the menu can be tested with fake input.
 */
public class ReadWellApp {

    static final String MENU = String.join(System.lineSeparator(),
            "",
            "=== ReadWell Reader ===",
            "1. Load a book",
            "2. Search",
            "3. List sections",
            "4. Word frequency statistics",
            "5. Go to section",
            "0. Exit",
            "Choose an option: ");

    static final String MSG_INVALID_CHOICE = "Invalid choice \"%s\". Please enter 1, 2, 3, 4, 5 or 0.";
    static final String MSG_NO_BOOK = "No book loaded yet. Choose 1 to load a book first.";
    static final String MSG_EMPTY_PATH = "Please enter the path to a .txt file.";
    static final String MSG_INVALID_PATH = "That is not a valid file path: %s";
    static final String MSG_LOAD_FAILED = "Could not load the book: %s";
    static final String MSG_LOADED = "Loaded \"%s\": %d sections, %d paragraphs.";
    static final String MSG_EMPTY_QUERY = "Please enter a word or phrase to search for.";
    static final String MSG_NO_RESULTS = "No results found for \"%s\". Check the spelling or try fewer words.";
    static final String MSG_RESULTS = "%d result(s) for \"%s\":";
    static final String MSG_GOODBYE = "Goodbye!";
    static final String MSG_SECTION_HINT = "Choose 3 to see all sections.";

    private final BufferedReader in;
    private final PrintStream out;
    private final BookLoader loader;
    private final GutenbergParser parser;

    private Book book;
    private SearchEngine engine;

    /**
     * Creates the app with the standard loader and parser.
     *
     * @param in  where user input comes from
     * @param out where messages are printed
     */
    public ReadWellApp(BufferedReader in, PrintStream out) {
        this(in, out, new BookLoader(), new GutenbergParser());
    }

    /**
     * Creates the app with a custom loader and parser.
     *
     * @param in     where user input comes from
     * @param out    where messages are printed
     * @param loader reads book files
     * @param parser parses book text
     */
    public ReadWellApp(BufferedReader in, PrintStream out, BookLoader loader, GutenbergParser parser) {
        this.in = Objects.requireNonNull(in, "in");
        this.out = Objects.requireNonNull(out, "out");
        this.loader = Objects.requireNonNull(loader, "loader");
        this.parser = Objects.requireNonNull(parser, "parser");
    }

    /**
     * Starts the program. An optional first argument is a file to load straight away.
     *
     * @param args optional path to a .txt file
     */
    public static void main(String[] args) {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        ReadWellApp app = new ReadWellApp(in, System.out);
        if (args.length > 0) {
            app.loadBook(args[0]);
        }
        app.run();
    }

    /** Shows the menu until the user chooses Exit or input ends. */
    public void run() {
        while (true) {
            out.print(MENU);
            String choice = readLine();
            if (choice == null) {
                out.println();
                out.println(MSG_GOODBYE);
                return;
            }
            switch (choice.strip()) {
                case "1" -> {
                    out.print("Path to a UTF-8 .txt file: ");
                    String path = readLine();
                    if (path != null) {
                        loadBook(path);
                    }
                }
                case "2" -> {
                    if (book == null) {
                        out.println(MSG_NO_BOOK);
                    } else {
                        out.print("Word or phrase: ");
                        String query = readLine();
                        if (query != null) {
                            search(query);
                        }
                    }
                }
                case "3" -> listSections();
                case "4" -> showWordFrequency();
                case "5" -> {
                    if (book == null) {
                        out.println(MSG_NO_BOOK);
                    } else {
                        out.print("Section number or name (e.g. 12 or XII): ");
                        String input = readLine();
                        if (input != null) {
                            goToSection(input);
                        }
                    }
                }
                case "0" -> {
                    out.println(MSG_GOODBYE);
                    return;
                }
                default -> out.println(String.format(MSG_INVALID_CHOICE, choice.strip()));
            }
        }
    }

    /**
     * Loads and parses a book, printing a summary or a clear error.
     *
     * @param pathText the path the user typed
     * @return true if the book was loaded
     */
    boolean loadBook(String pathText) {
        String cleaned = stripQuotes(pathText.strip());
        if (cleaned.isEmpty()) {
            out.println(MSG_EMPTY_PATH);
            return false;
        }
        Path path;
        try {
            path = Path.of(cleaned);
        } catch (InvalidPathException e) {
            out.println(String.format(MSG_INVALID_PATH, cleaned));
            return false;
        }
        try {
            Book loaded = parser.parse(loader.load(path));
            book = loaded;
            engine = new SearchEngine(loaded);
            out.println(String.format(MSG_LOADED, loaded.getTitle(),
                    loaded.getSections().size(), loaded.paragraphCount()));
            return true;
        } catch (BookLoadException e) {
            out.println(String.format(MSG_LOAD_FAILED, e.getMessage()));
            return false;
        }
    }

    /**
     * Runs a search and prints the results, or a message if there are none.
     *
     * @param query the word or phrase the user typed
     */
    void search(String query) {
        if (engine == null) {
            out.println(MSG_NO_BOOK);
            return;
        }
        String trimmed = query.strip();
        if (SearchIndex.normalise(trimmed).isEmpty()) {
            out.println(MSG_EMPTY_QUERY);
            return;
        }
        List<SearchResult> results = engine.search(trimmed);
        if (results.isEmpty()) {
            out.println(String.format(MSG_NO_RESULTS, trimmed));
            return;
        }
        out.println(String.format(MSG_RESULTS, results.size(), trimmed));
        for (SearchResult result : results) {
            out.println();
            out.println(result.format());
        }
    }

    /** Prints the section list of the loaded book. */
    void listSections() {
        if (book == null) {
            out.println(MSG_NO_BOOK);
            return;
        }
        out.println("Sections in \"" + book.getTitle() + "\":");
        for (Section section : book.getSections()) {
            out.println("  " + section.getId() + ". " + section.getTitle()
                    + " (" + section.getParagraphs().size() + " paragraphs)");
        }
    }
    /**
     * Displays the most frequent words in the loaded book.
     * Allows the user to choose a limit and exclude common words.
     */
    void showWordFrequency() {
        if (book == null) {
            out.println(MSG_NO_BOOK);
            return;
        }

        out.print("How many words would you like to see? ");
        String input = readLine();

        if (input == null) {
            return;
        }

        int limit;

        try {
            limit = Integer.parseInt(input.strip());

            if (limit <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            out.println("Please enter a positive whole number.");
            return;
        }

        out.print("Ignore common words? (y/n): ");
        String answer = readLine();

        if (answer == null) {
            return;
        }

        answer = answer.strip();

        if (!answer.equalsIgnoreCase("y")
                && !answer.equalsIgnoreCase("n")) {
            out.println("Please enter y or n.");
            return;
        }

        boolean ignoreCommon = answer.equalsIgnoreCase("y");

        List<String> paragraphs = book.getSections().stream()
                .flatMap(section -> section.getParagraphs().stream())
                .map(Paragraph::getText)
                .toList();

        var results = new WordFrequency()
                .topWords(paragraphs, limit, ignoreCommon);

        if (results.isEmpty()) {
            out.println("No matching words found.");
            return;
        }

        out.println("Word frequency statistics:");

        for (var entry : results) {
            out.println(entry.getKey() + ": " + entry.getValue());
        }
    }
    
    /**
     * Finds a section by number or name and prints its paragraphs (KAN-51).
     * Prints a clear message if no section matches.
     *
     * @param input the section number or name the user typed
     */
    void goToSection(String input) {
        if (book == null) {
            out.println(MSG_NO_BOOK);
            return;
        }
        try {
            Section section = book.findSection(input);
            out.println("Section " + section.getId() + ": " + section.getTitle());
            for (Paragraph paragraph : section.getParagraphs()) {
                out.println();
                out.println(paragraph.getText());
            }
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
            out.println(MSG_SECTION_HINT);
        }
    }
    
    /** @return the loaded book, or null if none is loaded */
    Book getBook() {
        return book;
    }

    private String readLine() {
        try {
            return in.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read input", e);
        }
    }

    /** Removes quotes around a path, as added by "Copy as path" on Windows. */
    private static String stripQuotes(String text) {
        if (text.length() >= 2 && text.startsWith("\"") && text.endsWith("\"")) {
            return text.substring(1, text.length() - 1).strip();
        }
        return text;
    }
}