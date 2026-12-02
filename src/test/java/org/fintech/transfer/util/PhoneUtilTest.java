package org.fintech.transfer.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PhoneUtilTest {

    @Test
    void normalizesLocalNumberWithLeadingZero() {
        assertEquals("+994501234567", PhoneUtil.normalize("050 123 45 67"));
    }

    @Test
    void normalizesInternationalWithPlus() {
        assertEquals("+994501234567", PhoneUtil.normalize("+994 50 123 45 67"));
    }

    @Test
    void normalizesInternationalWithoutPlus() {
        assertEquals("+994501234567", PhoneUtil.normalize("994501234567"));
    }

    @Test
    void stripsSeparators() {
        assertEquals("+994501234567", PhoneUtil.normalize("(050) 123-45-67"));
        assertEquals("+994501234567", PhoneUtil.normalize("050-123-45-67"));
    }

    @Test
    void nullThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> PhoneUtil.normalize(null));
    }

    @Test
    void invalidInputThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> PhoneUtil.normalize("abc"));
        assertThrows(IllegalArgumentException.class, () -> PhoneUtil.normalize(""));
        assertThrows(IllegalArgumentException.class, () -> PhoneUtil.normalize("123456789"));
    }
}
