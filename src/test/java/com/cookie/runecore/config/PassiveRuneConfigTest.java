package com.cookie.runecore.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PassiveRuneConfigTest {

    @Test
    void sanitizeClampsNegativeAndHugeValues() {
        assertEquals(0, PassiveRuneConfig.sanitize(-5));
        assertEquals(8, PassiveRuneConfig.sanitize(8));
        assertEquals(PassiveRuneConfig.MAX_PASSIVE_RUNES_LIMIT,
                PassiveRuneConfig.sanitize(PassiveRuneConfig.MAX_PASSIVE_RUNES_LIMIT + 100));
    }

    @Test
    void defaultLimitIsEight() {
        assertEquals(8, PassiveRuneConfig.DEFAULT_MAX_PASSIVE_RUNES);
    }
}
