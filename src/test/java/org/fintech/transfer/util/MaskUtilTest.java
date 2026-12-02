package org.fintech.transfer.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MaskUtilTest {

    @Test
    void masksAllButLastFourCharacters() {
        assertEquals("*****6789", MaskUtil.maskAccount("123456789"));
    }

    @Test
    void returnsUnchangedForExactlyFourCharacters() {
        assertEquals("1234", MaskUtil.maskAccount("1234"));
    }

    @Test
    void returnsUnchangedForFewerThanFourCharacters() {
        assertEquals("123", MaskUtil.maskAccount("123"));
    }

    @Test
    void returnsUnchangedForEmptyString() {
        assertEquals("", MaskUtil.maskAccount(""));
    }

    @Test
    void returnsNullForNullInput() {
        assertNull(MaskUtil.maskAccount(null));
    }
}
