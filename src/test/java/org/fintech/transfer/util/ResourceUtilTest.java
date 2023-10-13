package org.fintech.transfer.util;

import org.junit.jupiter.api.Test;

import java.util.MissingResourceException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ResourceUtilTest {

    @Test
    void keyExistInBundle() {
        assertEquals("Validation Failed", ResourceUtil.getMessage("error.validationFailed"));
    }

    @Test
    void keyDoesNotExistInBundle() {
        assertThrows(MissingResourceException.class, () -> ResourceUtil.getMessage("nonExistKey"));

    }
}