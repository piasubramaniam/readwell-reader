package com.readwell;

/**
 * Small Project Gutenberg-style texts shared by the tests.
 *
 * <p>{@link #BEOWULF_SAMPLE} parses into:
 * <ul>
 *   <li>Section 0 "Introduction": P1 "BEOWULF", P2 "Translated by A. Translator."</li>
 *   <li>Section 1 "I.": P1 (three lines)</li>
 *   <li>Section 2 "II.": P1 "Then Grendel came ... hall.", P2 "Hrothgar's warriors slept."</li>
 *   <li>Section 3 "III.": P1 "The mighty Beowulf spoke."</li>
 * </ul>
 * The header and footer licence text must not end up in the book.
 */
final class SampleTexts {

    static final String BEOWULF_SAMPLE = """
            The Project Gutenberg eBook of Beowulf

            Title: Beowulf

            *** START OF THE PROJECT GUTENBERG EBOOK BEOWULF ***

            BEOWULF

            Translated by A. Translator.

            I.

            Lo, praise of the prowess of people-kings
            of spear-armed Danes, in days long sped,
            we have heard.



            II.

            Then Grendel came from the moor,
            GRENDEL the grim, to Hrothgar's hall.
               \s
            Hrothgar's warriors slept.

            III.

            The mighty Beowulf spoke.

            *** END OF THE PROJECT GUTENBERG EBOOK BEOWULF ***

            Licence text that mentions Grendel must not be indexed.
            """;

    private SampleTexts() {
    }
}
