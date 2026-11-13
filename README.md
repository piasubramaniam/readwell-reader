# ReadWell Reader

A command-line Java app for loading, reading and searching plain-text books, built for the DO4SPM group project. It was developed against *Beowulf* from Project Gutenberg, but works with any UTF-8 `.txt` file.

## Features

- Load a UTF-8 `.txt` file, with clear messages if the file is missing, not a `.txt` file, empty or not UTF-8
- Split the text into sections and paragraphs. The Project Gutenberg licence header and footer are removed, and any text before the first heading is kept as an "Introduction" section.
- Search for a word or a phrase, ignoring upper/lower case
- Each result shows the matching passage with its section and paragraph number
- List all sections of the loaded book

## Requirements

- Java 17 or newer (JDK)
- Maven 3.8+ (built into Eclipse; only needed separately for the command line)
- Eclipse IDE for Java Developers (any recent version)

## Setup in Eclipse

1. Clone the repository: `git clone https://github.com/piasubramaniam/readwell-reader.git`
2. In Eclipse: **File → Import → Maven → Existing Maven Projects**, choose the cloned folder, then **Finish**.
3. Eclipse downloads JUnit automatically. If the project shows errors, right-click it and choose **Maven → Update Project**.

## Running the app

**In Eclipse:** right-click `ReadWellApp.java` (in `src/main/java/com/readwell`) → **Run As → Java Application**.

**From the command line:**

```bash
mvn compile
java -cp target/classes com.readwell.ReadWellApp path/to/beowulf.txt
```

The file path is optional. Without it, choose option 1 in the menu and type the path.

A copy of *Beowulf* (Project Gutenberg #16328, translated by J. Lesslie Hall) is included at `src/test/resources/beowulf.txt`, so you can run `java -cp target/classes com.readwell.ReadWellApp src/test/resources/beowulf.txt`. The original is at <https://www.gutenberg.org/ebooks/16328> (**Plain Text UTF-8**).

## Using the menu

```
=== ReadWell Reader ===
1. Load a book
2. Search
3. List sections
0. Exit
Choose an option: 2
Word or phrase: grendel
```

Each result is printed as `[Section 2 (II.), Paragraph 1]` followed by the full paragraph.

- Search ignores case, so `grendel`, `Grendel` and `GRENDEL` give the same results.
- A phrase such as `mighty Beowulf` only matches if the words appear next to each other, in that order, in the same paragraph.
- If nothing matches, the app tells you and returns to the menu.

## Running the tests

**In Eclipse:** right-click the project → **Run As → JUnit Test**.

**From the command line:** `mvn test`

The tests also run automatically on GitHub Actions for every push and pull request (`.github/workflows/ci.yml`).

| Test class | Covers |
|---|---|
| `BookLoaderTest` | Loading files and loading errors (KAN-16) |
| `GutenbergParserTest` | Sections, paragraphs, header/footer, blank lines (KAN-17, KAN-18) |
| `SearchIndexTest` | The word index and `normalise()` (KAN-19, KAN-22) |
| `SearchEngineTest` | Word and phrase search (KAN-20 to KAN-22) |
| `ReadWellAppTest` | The menu and its messages (KAN-23, KAN-24) |
| `ErrorHandlingTest` | Unhappy paths and checking that no text is lost (KAN-27) |
| `BeowulfAcceptanceTest` | The whole flow on the real Beowulf text in `src/test/resources/beowulf.txt` (KAN-26) |

## Project structure

All classes are in `src/main/java/com/readwell`:

| Class | Responsibility |
|---|---|
| `ReadWellApp` | Entry point and command-line menu |
| `BookLoader`, `BookLoadException` | Read a UTF-8 file; report loading errors clearly |
| `GutenbergParser` | Split the text into sections and paragraphs |
| `Book`, `Section`, `Paragraph`, `Location` | Data model with section and paragraph IDs |
| `SearchIndex` | `HashMap<String, List<Location>>` from each word to where it appears |
| `SearchEngine` | Word and phrase search: index lookup, then an exact phrase check |
| `SearchResult` | A matching passage with its location, for display |

### How sections are detected

A section starts at a line on its own (with blank lines around it) that looks like a heading: a Roman numeral (`IV.`), a number (`12`), a keyword with a number (`CHAPTER 3`, `BOOK II`), or `PRELUDE` / `PROLOGUE` / `EPILOGUE`. For books with other headings, pass your own patterns to `new GutenbergParser(patterns)`.

## Known limitations

- A phrase that runs across two paragraphs is not found.
- Only plain-text UTF-8 files are supported (no PDF or EPUB).

## Team workflow

- Work on a branch named after its Jira item, e.g. `feature/KAN-17-parser`, so it shows up on the Jira board.
- Open a pull request into `main`. It needs one approval and passing tests before merging.
- Don't push to `main` directly.
