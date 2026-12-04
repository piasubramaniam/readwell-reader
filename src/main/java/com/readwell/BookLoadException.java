package com.readwell;

/**
 * Thrown when a book file cannot be loaded: it is missing, unreadable, not a
 * .txt file, empty or not valid UTF-8. The message is written for the user,
 * so the menu can print it as it is (KAN-16, KAN-23).
 */
public class BookLoadException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates a book loading exception with a user-facing message.
     *
     * @param message a clear, user-facing explanation
     */
    public BookLoadException(String message) {
        super(message);
    }

    /**
     * Creates a book loading exception with a user-facing message
     * and its underlying cause.
     *
     * @param message a clear, user-facing explanation
     * @param cause   the underlying error
     */
    public BookLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}