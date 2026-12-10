
# ReadWell Reader — Version 1.0

ReadWell Reader is a command-line Java application developed for the ReadWell Learning DO4SPM Software Project Management group project. It enables readers and educators to load, navigate and search plain-text books.

The application was developed using *Beowulf* from Project Gutenberg but supports other UTF-8 plain-text books without requiring changes to the source code.

## Features

- Load UTF-8 plain-text (.txt) books.
- Automatically organise text into sections and paragraphs.
- Remove Project Gutenberg licence headers and footers from the parsed content.
- Retain introductory material and original paragraph text.
- Perform case-insensitive word and phrase searches.
- Display matching passages with section and paragraph identifiers.
- List all sections in reading order.
- Display word frequency statistics with optional exclusion of common words.
- Navigate directly to a section by number or name.
- Provide clear feedback for invalid inputs, unsuccessful searches and file-loading errors.

## Requirements

### Running the executable

- Java 17 or newer.
- A UTF-8 plain-text (.txt) book.
- No IDE or Maven installation is required.

### Building and developing the application

- Java Development Kit (JDK) 17 or newer.
- Apache Maven 3.8 or newer.
- An optional Java IDE, such as Eclipse or IntelliJ IDEA.

The application is compiled targeting Java 17.

## Running the application

Open a terminal or command prompt in the directory containing the executable JAR.

Run:

```bash
java -jar readwell-reader-1.0.jar
```

Alternatively, load a book directly when starting the application:

```bash
java -jar readwell-reader-1.0.jar beowulf.txt
```

A copy of *Beowulf* is supplied with the release and is also available within the source project at:

`src/test/resources/beowulf.txt`

The original text is available from Project Gutenberg:

https://www.gutenberg.org/ebooks/16328

## Using the application

The main menu provides the following options:

```
=== ReadWell Reader ===
1. Load a book
2. Search
3. List sections
4. Word frequency statistics
5. Go to section
0. Exit
Choose an option:
```

### 1. Load a book

Enter the path to a UTF-8 .txt file when prompted.

The application displays the book title and the number of sections and paragraphs successfully loaded.

### 2. Search

Enter a word or phrase, for example:

```
grendel
```

Or:

```
grendel the murderer
```

Searches are case-insensitive. For example, `grendel`, `Grendel` and `GRENDEL` produce the same results.

Phrase searches require consecutive words in the correct order within the same paragraph.

Each matching passage is displayed with its section and paragraph identifier. If no matches are found, the application displays an appropriate message and returns to the menu.

### 3. List sections

Displays all detected sections in reading order, including their identifiers, titles and paragraph counts.

### 4. Word frequency statistics

Enter a positive whole number representing the number of words to display.

When asked whether to ignore common words, enter:

- `y` to exclude common words.
- `n` to include common words.

The application displays the most frequently occurring words and their occurrence counts.

### 5. Go to section

Enter a section number or name to display its contents.

For example, when reading Beowulf:

- `12`
- `XII`
- `chapter 12`

If the section cannot be found, the application provides feedback and suggests using option 3 to view the available sections.

### 0. Exit

Closes the application.

## Building from source

Clone the repository:

```bash
git clone https://github.com/piasubramaniam/readwell-reader.git
cd readwell-reader
```

Build the application and run the automated tests:

```bash
mvn clean package
```

The executable JAR is generated at:

`target/readwell-reader-1.0.jar`

Run the generated executable from the project directory:

```bash
java -jar target/readwell-reader-1.0.jar src/test/resources/beowulf.txt
```

### Development using Eclipse

1. Select File > Import > Maven > Existing Maven Projects.
2. Select the cloned project directory and finish importing.
3. Allow Maven to download the required dependencies.
4. Run `ReadWellApp.java` as a Java Application.

If dependency errors occur, right-click the project and select Maven > Update Project.

### Development using IntelliJ IDEA

1. Open the cloned project directory.
2. Import the project using its `pom.xml` Maven configuration.
3. Allow Maven to download the required dependencies.
4. Run the main method in `ReadWellApp.java`.

## Automated testing

The project uses JUnit 5 for automated unit, integration, acceptance and error-handling tests.

Run the complete test suite:

```bash
mvn clean test
```

The release candidate regression test on 9 December 2026 produced the following results:

| Metric | Result |
|---|---:|
| Tests executed | 109 |
| Tests passed | 109 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |

### Test coverage

| Test class | Responsibility | Tests |
|---|---|---:|
| BeowulfAcceptanceTest | Acceptance testing using the real Beowulf text | 12 |
| BookLoaderTest | File loading, encoding and loading errors | 9 |
| BookTest | Section lookup and navigation | 8 |
| ErrorHandlingTest | Error handling and edge cases | 15 |
| GutenbergParserTest | Text parsing, section detection and preservation | 16 |
| ReadWellAppTest | Command-line interaction and feedback | 15 |
| SearchEngineTest | Word and phrase searching | 15 |
| SearchIndexTest | Indexing and text normalisation | 13 |
| WordFrequencyTest | Word frequency calculations and filtering | 6 |
| **Total** | | **109** |

All automated tests are located within:

`src/test/java/com/readwell/`

Test resources, including the Beowulf text, are located within:

`src/test/resources/`

Automated tests are also executed through GitHub Actions as part of the project's continuous integration workflow, configured in `.github/workflows/ci.yml`.

## JavaDoc documentation

Generate the HTML API documentation using:

```bash
mvn javadoc:javadoc
```

The generated documentation describes the application's classes, methods, parameters, return values and relevant exceptions.

Pre-generated HTML JavaDoc is included in the submission package. Open `javadoc/index.html` in a web browser to view it.

## Project structure

```
readwell-reader/
├── src/
│   ├── main/java/com/readwell/
│   └── test/
│       ├── java/com/readwell/
│       └── resources/
├── pom.xml
└── README.md
```

### Application classes

All application classes are located within `src/main/java/com/readwell/`.

| Class | Responsibility |
|---|---|
| ReadWellApp | Application entry point and command-line interface |
| BookLoader | Loads and validates UTF-8 text files |
| BookLoadException | Represents file-loading errors |
| GutenbergParser | Detects sections and paragraphs |
| Book | Stores sections and supports section lookup |
| Section | Represents a section of a book |
| Paragraph | Represents an individual paragraph |
| Location | Identifies a section and paragraph |
| SearchIndex | Maps normalised words to their locations |
| SearchEngine | Performs word and phrase searches |
| SearchResult | Represents a matching passage and its location |
| WordFrequency | Calculates word frequency statistics |

## Section detection

Sections are detected dynamically using recognised heading patterns.

A section starts at a standalone line, separated by blank lines, that matches a recognised heading format.

Examples include:

- Roman numerals, such as `IV.`
- Numeric headings, such as `12`
- Chapter headings, such as `CHAPTER 3`
- Book headings, such as `BOOK II`
- `PRELUDE`, `PROLOGUE` and `EPILOGUE`

Text preceding the first recognised heading is retained as an Introduction section.

Books with unconventional heading formats may require custom parser patterns.

Developers can supply custom heading patterns using `new GutenbergParser(patterns)`.

## Known limitations

- Phrase searches do not match phrases spanning multiple paragraphs. This reflects the paragraph-based search index and result structure.
- Only UTF-8 plain-text files are supported. PDF and EPUB formats are not supported.
- Automatic section detection depends on recognised heading patterns and may not identify every unconventional heading.
- The application uses a command-line interface rather than a graphical user interface.

## Team development workflow

The project was developed collaboratively using an Agile approach supported by Scrum and selected Extreme Programming practices.

- Jira was used to manage requirements, sprint tasks and progress.
- GitHub was used for version control and collaborative development.
- Feature branches were associated with Jira work items, for example `feature/KAN-17-parser`.
- Pull requests require at least one approval and passing automated tests before merging.
- Changes must not be pushed directly to the main branch.
- GitHub Actions provided automated regression testing.
- JUnit and JavaDoc supported software quality and maintainability.

## Repository

https://github.com/piasubramaniam/readwell-reader

## Text attribution

*Beowulf*, translated by J. Lesslie Hall, is supplied by Project Gutenberg (eBook #16328).

https://www.gutenberg.org/ebooks/16328

The original Project Gutenberg text and its accompanying licence information are retained in the supplied source text file.

## Project information

**ReadWell Learning — ReadWell Reader**

DO4SPM Software Project Management

MSc Computer Science

Aston University

December 2026
