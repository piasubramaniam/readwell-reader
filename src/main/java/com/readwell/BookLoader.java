package com.readwell;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Reads a UTF-8 plain-text file into a String (KAN-16).
 *
 * <p>Any problem is reported as a {@link BookLoadException} with a message the
 * user can act on, instead of crashing the program (KAN-23).
 */
public class BookLoader {

    private static final char BYTE_ORDER_MARK = '﻿';
    /**
     * Creates a book loader for reading UTF-8 plain-text files.
     */
    public BookLoader() {
    }

    /**
     * Loads the text of a UTF-8 .txt file.
     *
     * @param path the file to read
     * @return the full text of the file
     * @throws BookLoadException if the file is missing, a folder, unreadable,
     *                           not a .txt file, empty or not valid UTF-8
     */
    public String load(Path path) throws BookLoadException {
        if (path == null || path.toString().isBlank()) {
            throw new BookLoadException("No file path was given.");
        }
        if (!Files.exists(path)) {
            throw new BookLoadException("File not found: " + path);
        }
        if (Files.isDirectory(path)) {
            throw new BookLoadException("This is a folder, not a file: " + path);
        }
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        if (!name.endsWith(".txt")) {
            throw new BookLoadException(
                    "Unsupported file type: " + path.getFileName()
                    + ". Only plain-text (.txt) files in UTF-8 are supported.");
        }
        if (!Files.isReadable(path)) {
            throw new BookLoadException("The file cannot be read (check its permissions): " + path);
        }

        String text;
        try {
            // Files.readString uses a strict decoder: invalid UTF-8 throws instead of being replaced.
            text = Files.readString(path, StandardCharsets.UTF_8);
        } catch (MalformedInputException e) {
            throw new BookLoadException(
                    "The file is not valid UTF-8 text: " + path.getFileName()
                    + ". Save it as UTF-8 and try again.", e);
        } catch (AccessDeniedException e) {
            throw new BookLoadException("The file cannot be read (check its permissions): " + path, e);
        } catch (IOException e) {
            throw new BookLoadException("The file could not be read: " + path + " (" + e.getMessage() + ")", e);
        }

        if (!text.isEmpty() && text.charAt(0) == BYTE_ORDER_MARK) {
            text = text.substring(1);
        }
        if (text.isBlank()) {
            throw new BookLoadException("The file is empty: " + path.getFileName());
        }
        return text;
    }
}
