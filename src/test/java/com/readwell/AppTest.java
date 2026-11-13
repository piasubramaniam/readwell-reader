package com.readwell;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AppTest {

    @Test
    void nameIsReadWellReader() {
        assertEquals("ReadWell Reader", App.name());
    }
}
