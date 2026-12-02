package org.fintech.transfer.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyUtilTest {

    @Test
    void roundsHalfUp() {
        assertEquals("10.56", MoneyUtil.format(new BigDecimal("10.555")));
        assertEquals("10.55", MoneyUtil.format(new BigDecimal("10.554")));
    }

    @Test
    void alwaysTwoDecimals() {
        assertEquals("10.00", MoneyUtil.format(new BigDecimal("10")));
        assertEquals("10.50", MoneyUtil.format(new BigDecimal("10.5")));
    }

    @Test
    void noGrouping() {
        assertEquals("1234567.89", MoneyUtil.format(new BigDecimal("1234567.891")));
        assertEquals("1000.00", MoneyUtil.format(new BigDecimal("1000")));
    }

    @Test
    void negativeValue() {
        assertEquals("-12.35", MoneyUtil.format(new BigDecimal("-12.345")));
    }

    @Test
    void nullThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> MoneyUtil.format(null));
    }
}
