package com.qianjh.ryzen.framework.common.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AgeUtilsTest {

    @Test
    void isAdultByDefaultAge() {
        LocalDate today = LocalDate.now();
        assertTrue(AgeUtils.isAdult(today.minusYears(18)));
        assertFalse(AgeUtils.isAdult(today.minusYears(17).plusDays(1)));
        assertFalse(AgeUtils.isAdult(null));
    }

    @Test
    void isMinorMatchesOppositeOfIsAdult() {
        LocalDate birthDate = LocalDate.now().minusYears(10);
        assertTrue(AgeUtils.isMinor(birthDate, 18));
        assertFalse(AgeUtils.isAdult(birthDate, 18));
        assertTrue(AgeUtils.isAdult(birthDate, 10));
    }
}
