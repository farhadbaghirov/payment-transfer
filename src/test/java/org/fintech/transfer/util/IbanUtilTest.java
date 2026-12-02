package org.fintech.transfer.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IbanUtilTest {

    @Test
    void acceptsValidIban() {
        assertTrue(IbanUtil.isValid("GB82WEST12345698765432"));
        assertTrue(IbanUtil.isValid("GB82 WEST 1234 5698 7654 32"));
    }

    @Test
    void acceptsLowercaseAndMixedCaseIban() {
        assertTrue(IbanUtil.isValid("gb82west12345698765432"));
        assertTrue(IbanUtil.isValid("gB82 wEsT 1234 5698 7654 32"));
    }

    @Test
    void rejectsNullInput() {
        assertFalse(IbanUtil.isValid(null));
    }

    @Test
    void rejectsEmptyOrBlankInput() {
        assertFalse(IbanUtil.isValid(""));
        assertFalse(IbanUtil.isValid("   "));
    }

    @Test
    void rejectsTooShortInput() {
        assertFalse(IbanUtil.isValid("GB82WEST1234"));
    }

    @Test
    void rejectsTooLongInput() {
        assertFalse(IbanUtil.isValid("GB82WEST12345698765432X"));
    }

    @Test
    void rejectsUnknownCountryPrefix() {
        assertFalse(IbanUtil.isValid("XX82WEST12345698765432"));
    }

    @Test
    void rejectsNonAlphanumericCharacters() {
        assertFalse(IbanUtil.isValid("GB82WEST12345698765!32"));
    }

    @Test
    void rejectsStructurallyValidIbanWithBadChecksum() {
        assertFalse(IbanUtil.isValid("GB81WEST12345698765432"));
    }
}
