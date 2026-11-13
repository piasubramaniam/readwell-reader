package com.readwell;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Tests for {@link BookLoader} (KAN-16, KAN-23, KAN-25). */
class BookLoaderTest {

    @TempDir
    Path tempDir;

    private final BookLoader loader = new BookLoader();

    private Path write(String name, byte[] content) throws IOException {
        return Files.write(tempDir.resolve(name), content);
    }

    private Path write(String name, String content) throws IOException {
        return write(name, content.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void loadsUtf8TextIncludingSpecialCharacters() throws Exception {
        Path file = write("beowulf.txt", "Æschere and Hrothgar’s hall — “Hwæt!”");
        assertEquals("Æschere and Hrothgar’s hall — “Hwæt!”", loader.load(file));
    }

    @Test
    void acceptsUpperCaseExtension() throws Exception {
        assertEquals("Text", loader.load(write("BOOK.TXT", "Text")));
    }

    @Test
    void removesByteOrderMark() throws Exception {
        assertEquals("Text", loader.load(write("bom.txt", "﻿Text")));
    }

    @Test
    void missingFileGivesClearError() {
        BookLoadException e = assertThrows(BookLoadException.class,
                () -> loader.load(tempDir.resolve("missing.txt")));
        assertTrue(e.getMessage().startsWith("File not found"), e.getMessage());
    }

    @Test
    void folderGivesClearError() {
        BookLoadException e = assertThrows(BookLoadException.class, () -> loader.load(tempDir));
        assertTrue(e.getMessage().contains("folder"), e.getMessage());
    }

    @Test
    void unsupportedFileTypeGivesClearError() throws Exception {
        Path pdf = write("book.pdf", "%PDF-1.4");
        BookLoadException e = assertThrows(BookLoadException.class, () -> loader.load(pdf));
        assertTrue(e.getMessage().startsWith("Unsupported file type"), e.getMessage());
    }

    @Test
    void invalidUtf8GivesClearError() throws Exception {
        // 0xC3 0x28 is not a valid UTF-8 sequence.
        Path bad = write("latin1.txt", new byte[] {'A', (byte) 0xC3, 0x28, 'B'});
        BookLoadException e = assertThrows(BookLoadException.class, () -> loader.load(bad));
        assertTrue(e.getMessage().contains("not valid UTF-8"), e.getMessage());
    }

    @Test
    void emptyFileGivesClearError() throws Exception {
        Path empty = write("empty.txt", "");
        Path blank = write("blank.txt", "  \n\n\t ");
        assertTrue(assertThrows(BookLoadException.class, () -> loader.load(empty)).getMessage().contains("empty"));
        assertTrue(assertThrows(BookLoadException.class, () -> loader.load(blank)).getMessage().contains("empty"));
    }

    @Test
    void missingPathGivesClearError() {
        BookLoadException e = assertThrows(BookLoadException.class, () -> loader.load(null));
        assertEquals("No file path was given.", e.getMessage());
    }
}
