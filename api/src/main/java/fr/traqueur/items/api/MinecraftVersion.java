package fr.traqueur.items.api;

import org.bukkit.Bukkit;

/**
 * Utility class for parsing and comparing Minecraft server versions.
 *
 * <p>Parses the version from {@link Bukkit#getBukkitVersion()} (e.g. {@code "1.21.4-R0.1-SNAPSHOT"})
 * and provides comparison utilities used by {@code VersionFilter} to evaluate
 * {@link fr.traqueur.items.api.annotations.SinceVersion} and
 * {@link fr.traqueur.items.api.annotations.UntilVersion} annotations.
 */
public final class MinecraftVersion implements Comparable<MinecraftVersion> {

    private static final java.util.regex.Pattern VERSION =
            java.util.regex.Pattern.compile("^(\\d+)(?:\\.(\\d+))?(?:\\.(\\d+))?");

    private static MinecraftVersion current;

    private final int major;
    private final int minor;
    private final int patch;

    private MinecraftVersion(int major, int minor, int patch) {
        this.major = major;
        this.minor = minor;
        this.patch = patch;
    }

    /**
     * Returns the current server's Minecraft version, parsed once and cached.
     */
    public static MinecraftVersion current() {
        if (current == null) {
            current = parse(Bukkit.getBukkitVersion());
        }
        return current;
    }

    /**
     * Parses a version string such as {@code "1.21.4"}, {@code "1.21.4-R0.1-SNAPSHOT"} or
     * {@code "26.2.build.135-stable"}.
     * If parsing fails, returns {@code (0, 0, 0)} and logs a warning — this causes all
     * {@code @SinceVersion} checks to fail conservatively rather than crashing.
     */
    public static MinecraftVersion parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return new MinecraftVersion(0, 0, 0);
        }
        // Only the leading numeric part counts: "1.21.4-R0.1-SNAPSHOT" and, since 26.x,
        // "26.2.build.135-stable" both carry a dotted version followed by build metadata.
        java.util.regex.Matcher m = VERSION.matcher(raw);
        if (!m.find()) {
            // Unexpected format — degrade gracefully
            if (Bukkit.getServer() != null) {
                Bukkit.getLogger().warning("[zItems] Could not parse Minecraft version '" + raw
                        + "'. Version-gated classes will be skipped.");
            }
            return new MinecraftVersion(0, 0, 0);
        }
        int major = Integer.parseInt(m.group(1));
        int minor = m.group(2) != null ? Integer.parseInt(m.group(2)) : 0;
        int patch = m.group(3) != null ? Integer.parseInt(m.group(3)) : 0;
        return new MinecraftVersion(major, minor, patch);
    }

    /**
     * Returns {@code true} if this version is greater than or equal to {@code other}.
     */
    public boolean isAtLeast(MinecraftVersion other) {
        return compareTo(other) >= 0;
    }

    /**
     * Returns {@code true} if this version is less than or equal to {@code other}.
     */
    public boolean isAtMost(MinecraftVersion other) {
        return compareTo(other) <= 0;
    }

    public int getMajor() { return major; }
    public int getMinor() { return minor; }
    public int getPatch() { return patch; }

    @Override
    public int compareTo(MinecraftVersion other) {
        if (this.major != other.major) return Integer.compare(this.major, other.major);
        if (this.minor != other.minor) return Integer.compare(this.minor, other.minor);
        return Integer.compare(this.patch, other.patch);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof MinecraftVersion other)) return false;
        return major == other.major && minor == other.minor && patch == other.patch;
    }

    @Override
    public int hashCode() {
        return 31 * (31 * major + minor) + patch;
    }

    @Override
    public String toString() {
        return major + "." + minor + (patch != 0 ? "." + patch : "");
    }
}
