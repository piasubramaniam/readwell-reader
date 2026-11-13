package com.readwell;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns the raw text of a Project Gutenberg book into a {@link Book}
 * (KAN-17, KAN-18).
 *
 * <p>How it works:
 * <ol>
 *   <li>Line endings are unified, so Windows and Mac files parse the same way.</li>
 *   <li>The Gutenberg licence header and footer are removed: everything before the
 *       {@code *** START OF ...} line and from the {@code *** END OF ...} line on.
 *       If there are no markers, the whole text is kept.</li>
 *   <li>The remaining text is split into paragraphs at blank lines. Several blank
 *       lines, or lines holding only spaces, count as a single break.</li>
 *   <li>A paragraph that is a single line matching a heading pattern (such as
 *       {@code "IV."} or {@code "CHAPTER 3"}) starts a new section. Nothing is
 *       hard-coded for a particular book.</li>
 *   <li>Text before the first heading is kept as section 0, "Introduction",
 *       so introductory material stays readable and searchable.</li>
 * </ol>
 * Paragraph text is stored exactly as in the source, so no text is lost.
 */
public class GutenbergParser {

    /** Title used for section 0, which holds the text before the first heading. */
    public static final String INTRODUCTION_TITLE = "Introduction";

    /** Headings longer than this are treated as ordinary text. */
    private static final int MAX_HEADING_LENGTH = 80;

    /**
     * The heading patterns used by default. A heading must be a whole line on its
     * own (with blank lines around it) and match one of these.
     */
    public static final List<Pattern> DEFAULT_HEADING_PATTERNS = List.of(
            // Roman numerals: "I", "IV.", "XLIII." (upper case only)
            Pattern.compile("^(?=[MDCLXVI])M{0,3}(?:C[MD]|D?C{0,3})(?:X[CL]|L?X{0,3})(?:I[XV]|V?I{0,3})\\.?$"),
            // Plain numbers: "1", "12."
            Pattern.compile("^\\d{1,4}\\.?$"),
            // Keyword plus number: "CHAPTER 1", "Chapter IV. The Hall", "BOOK II", "Fitt 3"
            Pattern.compile("(?i)^(?:chapter|book|part|canto|fitt|section)\\s+(?:[ivxlcdm]+|\\d+)\\b.*$"),
            // Stand-alone parts: "PRELUDE", "Prologue", "EPILOGUE ..."
            Pattern.compile("(?i)^(?:prelude|prologue|epilogue)\\b.*$"));

    private static final Pattern START_MARKER =
            Pattern.compile("(?i)^\\s*\\*{3}\\s*START OF (?:THE|THIS) PROJECT GUTENBERG EBOOK.*$");
    private static final Pattern END_MARKER =
            Pattern.compile("(?i)^\\s*(?:\\*{3}\\s*END OF (?:THE|THIS) PROJECT GUTENBERG EBOOK"
                    + "|END OF (?:THE |THIS )?PROJECT GUTENBERG'?S? E-?BOOK).*$");
    private static final Pattern TITLE_LINE = Pattern.compile("(?i)^\\s*Title:\\s*(.+?)\\s*$");

    private final List<Pattern> headingPatterns;

    /** Creates a parser that uses {@link #DEFAULT_HEADING_PATTERNS}. */
    public GutenbergParser() {
        this(DEFAULT_HEADING_PATTERNS);
    }

    /**
     * Creates a parser with custom heading patterns, for books whose headings
     * look different.
     *
     * @param headingPatterns the patterns a heading line must match (at least one)
     */
    public GutenbergParser(List<Pattern> headingPatterns) {
        Objects.requireNonNull(headingPatterns, "headingPatterns");
        if (headingPatterns.isEmpty()) {
            throw new IllegalArgumentException("At least one heading pattern is needed");
        }
        this.headingPatterns = List.copyOf(headingPatterns);
    }

    /**
     * Parses raw book text into sections and paragraphs.
     *
     * @param rawText the full text of the file
     * @return the parsed book
     */
    public Book parse(String rawText) {
        Objects.requireNonNull(rawText, "rawText");
        String[] lines = rawText.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);

        int start = 0;
        int end = lines.length;
        for (int i = 0; i < lines.length; i++) {
            if (START_MARKER.matcher(lines[i]).matches()) {
                start = i + 1;
                break;
            }
        }
        for (int i = start; i < lines.length; i++) {
            if (END_MARKER.matcher(lines[i]).matches()) {
                end = i;
                break;
            }
        }

        String title = findTitle(lines, start);
        List<Section> sections = new ArrayList<>();
        Section current = new Section(0, INTRODUCTION_TITLE);
        int nextSectionId = 1;

        for (List<String> block : splitIntoBlocks(lines, start, end)) {
            if (block.size() == 1 && isHeading(block.get(0))) {
                addIfUseful(sections, current);
                current = new Section(nextSectionId++, block.get(0).strip());
            } else {
                current.addParagraph(String.join("\n", block));
            }
        }
        addIfUseful(sections, current);

        return new Book(title, sections);
    }

    /**
     * Checks whether a line is a section heading.
     *
     * @param line a line of text
     * @return true if the line matches one of the heading patterns
     */
    public boolean isHeading(String line) {
        String candidate = line.strip();
        if (candidate.isEmpty() || candidate.length() > MAX_HEADING_LENGTH) {
            return false;
        }
        for (Pattern pattern : headingPatterns) {
            if (pattern.matcher(candidate).matches()) {
                return true;
            }
        }
        return false;
    }

    /** Groups lines into blocks separated by one or more blank (or whitespace-only) lines. */
    private static List<List<String>> splitIntoBlocks(String[] lines, int start, int end) {
        List<List<String>> blocks = new ArrayList<>();
        List<String> block = new ArrayList<>();
        for (int i = start; i < end; i++) {
            if (lines[i].isBlank()) {
                if (!block.isEmpty()) {
                    blocks.add(block);
                    block = new ArrayList<>();
                }
            } else {
                block.add(lines[i]);
            }
        }
        if (!block.isEmpty()) {
            blocks.add(block);
        }
        return blocks;
    }

    /** Keeps every real section; the introduction is kept only if it has text. */
    private static void addIfUseful(List<Section> sections, Section section) {
        if (section.getId() != 0 || !section.getParagraphs().isEmpty()) {
            sections.add(section);
        }
    }

    /** Reads the "Title:" line from the Gutenberg header, if there is one. */
    private static String findTitle(String[] lines, int headerEnd) {
        int limit = headerEnd > 0 ? headerEnd : Math.min(lines.length, 40);
        for (int i = 0; i < limit; i++) {
            Matcher matcher = TITLE_LINE.matcher(lines[i]);
            if (matcher.matches()) {
                return matcher.group(1);
            }
        }
        return "Untitled";
    }
}
