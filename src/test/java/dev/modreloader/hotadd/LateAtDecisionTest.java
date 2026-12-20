package dev.modreloader.hotadd;

import dev.modreloader.inspect.JbrSupport;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The "prepare once" contract: late AT follows enhanced JBR unless the user
 * explicitly overrides it. A missing/blank property must not become a second
 * switch that the player has to discover.
 */
class LateAtDecisionTest {
    @Test
    void enhancedJbrEnablesLateAtWithoutTheProperty() {
        assertTrue(JbrSupport.lateAtEnabled(null, true));
        assertTrue(JbrSupport.lateAtEnabled(" ", true));
    }

    @Test
    void stockStaysOffWithoutTheProperty() {
        assertFalse(JbrSupport.lateAtEnabled(null, false));
        assertFalse(JbrSupport.lateAtEnabled("", false));
    }

    @Test
    void explicitPropertyWinsInBothDirections() {
        assertTrue(JbrSupport.lateAtEnabled("true", false));
        assertFalse(JbrSupport.lateAtEnabled("false", true));
    }
}
