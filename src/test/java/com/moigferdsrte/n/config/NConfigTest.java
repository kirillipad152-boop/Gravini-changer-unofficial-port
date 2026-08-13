package com.moigferdsrte.n.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NConfigTest {
    @Test
    void defaultsEnableTenSecondLimit() {
        NConfig config = NConfig.defaults();

        assertTrue(config.directionalFallLimitEnabled());
        assertEquals(10, config.directionalFallLimitSeconds());
    }

    @Test
    void maximumFallTimeIsClampedToSupportedRange() {
        assertEquals(5, new NConfig(true, 1).directionalFallLimitSeconds());
        assertEquals(30, new NConfig(true, 100).directionalFallLimitSeconds());
    }
}
