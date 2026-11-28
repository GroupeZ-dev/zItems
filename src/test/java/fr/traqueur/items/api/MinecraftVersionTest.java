package fr.traqueur.items.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinecraftVersionTest {

    @Test
    void parsesTheLegacyBukkitVersion() {
        assertEquals("1.21.4", MinecraftVersion.parse("1.21.4-R0.1-SNAPSHOT").toString());
    }

    @Test
    void parsesThe26xBuildVersion() {
        MinecraftVersion version = MinecraftVersion.parse("26.2.build.135-stable");
        assertEquals(26, version.getMajor());
        assertEquals(2, version.getMinor());
        assertEquals(0, version.getPatch());
        assertTrue(version.isAtLeast(MinecraftVersion.parse("1.21.4")));
    }

    @Test
    void unparseableDegradesToZero() {
        assertEquals("0.0", MinecraftVersion.parse("unknown").toString());
    }
}
