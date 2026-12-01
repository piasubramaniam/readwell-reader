package com.readwell;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/** Tests for finding sections by number or name in {@link Book} (KAN-51). */
class BookTest {

    private final Book book = new Book("Beowulf", List.of(
            new Section(0, "Introduction"),
            new Section(1, "I."),
            new Section(2, "II."),
            new Section(3, "III.")));

    @Test
    void findsSectionByNumber() {
        assertEquals("II.", book.findSection("2").getTitle());
    }

    @Test
    void findsSectionByNameInAnyFormat() {
        assertEquals(2, book.findSection("II").getId());
        assertEquals(2, book.findSection("ii").getId());
        assertEquals(2, book.findSection("II.").getId());
        assertEquals(2, book.findSection("  ii  ").getId());
    }

    @Test
    void acceptsChapterOrSectionInFront() {
        assertEquals(2, book.findSection("chapter 2").getId());
        assertEquals(2, book.findSection("Chapter II").getId());
        assertEquals(3, book.findSection("section III").getId());
    }

    @Test
    void findsIntroductionByName() {
        assertEquals(0, book.findSection("Introduction").getId());
    }

    @Test
    void unknownNameGivesClearError() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> book.findSection("dragon"));
        assertTrue(e.getMessage().contains("No section called"), e.getMessage());
    }

    @Test
    void unknownNumberGivesError() {
        assertThrows(IllegalArgumentException.class, () -> book.findSection("99"));
    }

    @Test
    void emptyInputGivesClearError() {
        assertThrows(IllegalArgumentException.class, () -> book.findSection(""));
        assertThrows(IllegalArgumentException.class, () -> book.findSection("   "));
        assertThrows(IllegalArgumentException.class, () -> book.findSection(null));
    }

    @Test
    void duplicateNamesFindFirstByNameButEachByNumber() {
        Book duplicates = new Book("Two parts", List.of(
                new Section(0, "I."),
                new Section(1, "I.")));
        assertEquals(0, duplicates.findSection("I").getId());
        assertEquals(1, duplicates.findSection("1").getId());
    }
}