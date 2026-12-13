package com.moleculepowered.api.version;

import com.moleculepowered.api.MoleculeAPI;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.moleculepowered.api.MoleculeAPI.translate;

/**
 * An immutable representation of a Semantic Version (SemVer 2.0.0).
 * <p>
 * A version is composed of three required numeric identifiers — {@code MAJOR},
 * {@code MINOR}, and {@code PATCH} — and two optional labels: a pre-release
 * identifier (e.g. {@code -alpha.1}) and build metadata (e.g. {@code +build.42}).
 * <p>
 * Instances can be created either by parsing a version string via {@link #of(String)},
 * or programmatically using the fluent {@link Builder}.
 * <p>
 * Versions are fully comparable: precedence is determined strictly by the rules
 * defined in the <a href="https://semver.org">SemVer 2.0.0 specification</a>.
 * Build metadata is ignored when determining precedence but is preserved in
 * {@link #toString()} and {@link #equals(Object)}.
 *
 * @see <a href="https://semver.org">https://semver.org</a>
 */
public class Version implements Comparable<Version>
{
    private static final Pattern SEMVER_PATTERN = Pattern.compile("^(?<major>0|[1-9]\\d*)" + "\\.(?<minor>0|[1-9]\\d*)" + "\\.(?<patch>0|[1-9]\\d*)" + "(?:-(?<prerelease>" + "(?:0|[1-9]\\d*|\\d*[a-zA-Z-][0-9a-zA-Z-]*)" + "(?:\\.(?:0|[1-9]\\d*|\\d*[a-zA-Z-][0-9a-zA-Z-]*))*" + "))?" + "(?:\\+(?<build>[0-9a-zA-Z-]+(?:\\.[0-9a-zA-Z-]+)*))?$");
    private static final Pattern NUMERIC = Pattern.compile("\\d+");

    private final long major;
    private final long minor;
    private final long patch;
    private final String preRelease; // null if absent
    private final String buildMetadata; // null if absent

    /* ------------------------------------------------------------------
     * CONSTRUCTOR(S)
     * ------------------------------------------------------------------ */

    /**
     * Constructs a new version with the specified major, minor, and patch components.
     *
     * @param major the major version (must be non-negative)
     * @param minor the minor version (must be non-negative)
     * @param patch the patch version (must be non-negative)
     */
    private Version(long major, long minor, long patch) {
        this(major, minor, patch, null, null);
    }

    /**
     * Constructs a new version with the specified core components and pre-release label.
     *
     * @param major      the major version (must be non-negative)
     * @param minor      the minor version (must be non-negative)
     * @param patch      the patch version (must be non-negative)
     * @param preRelease the pre-release identifier (e.g. {@code "alpha.1"}), or {@code null}
     */
    private Version(long major, long minor, long patch, @Nullable String preRelease) {
        this(major, minor, patch, preRelease, null);
    }

    /**
     * Constructs a new version with all SemVer components.
     *
     * @param major         the major version (must be non-negative)
     * @param minor         the minor version (must be non-negative)
     * @param patch         the patch version (must be non-negative)
     * @param preRelease    the pre-release identifier (e.g. {@code "alpha.1"}), or {@code null}
     * @param buildMetadata the build metadata (e.g. {@code "build.42"}), or {@code null}
     * @throws IllegalArgumentException if any numeric component is negative, or if
     *                                  {@code preRelease}/{@code buildMetadata} are non-null
     *                                  but malformed per the SemVer spec
     */
    private Version(long major, long minor, long patch, @Nullable String preRelease, @Nullable String buildMetadata) {
        if (major < 0 || minor < 0 || patch < 0) {
            throw new IllegalArgumentException(MoleculeAPI.translate("molecule.version.error.negative_components"));
        }
        if (preRelease != null && !isValidPreRelease(preRelease)) {
            throw new IllegalArgumentException(translate("molecule.version.error.invalid_prerelease", preRelease));
        }
        if (buildMetadata != null && !isValidBuildMetadata(buildMetadata)) {
            throw new IllegalArgumentException(translate("molecule.version.error.invalid_build_metadata", buildMetadata));
        }

        this.major = major;
        this.minor = minor;
        this.patch = patch;
        this.preRelease = preRelease;
        this.buildMetadata = buildMetadata;
    }

    /* ------------------------------------------------------------------
     * FACTORY METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Parses a SemVer 2.0.0 compliant version string.
     *
     * @param version the version string (e.g. {@code "1.2.3-alpha.1+build.42"})
     * @return a new {@link Version} instance representing the parsed value
     * @throws IllegalArgumentException if {@code version} is null or not SemVer-compliant
     */
    public static @NotNull Version of(String version) {
        if (version == null) throw new IllegalArgumentException(MoleculeAPI.translate("molecule.version.error.null_string"));

        Matcher m = SEMVER_PATTERN.matcher(version.trim());
        if (!m.matches()) throw new IllegalArgumentException(translate("molecule.version.error.invalid_semver", version));

        return new Version(Long.parseLong(m.group("major")), Long.parseLong(m.group("minor")), Long.parseLong(m.group("patch")), m.group("prerelease"), m.group("build"));
    }

    /**
     * Returns a new {@link Builder} for fluent construction.
     *
     * @return a fresh builder
     */
    public static @NotNull Builder builder() {
        return new Builder();
    }

    /* ------------------------------------------------------------------
     * GETTER METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Retrieves the major version number of this {@link Version} instance.
     *
     * @return the major version, which is a non-negative integer
     */
    public long getMajor() {
        return major;
    }

    /**
     * Retrieves the minor version number of this {@link Version} instance.
     *
     * @return the minor version, which is a non-negative integer
     */
    public long getMinor() {
        return minor;
    }

    /**
     * Retrieves the patch version number of this {@link Version} instance.
     *
     * @return the patch version, which is a non-negative integer
     */
    public long getPatch() {
        return patch;
    }

    /**
     * Retrieves the pre-release version of the application or library, if available.
     *
     * @return the pre-release version as a String, or null if no pre-release version is set.
     */
    public @Nullable String getPreRelease() {
        return preRelease;
    }

    /**
     * Retrieves the build metadata associated with the current build.
     *
     * @return the build metadata as a String, or null if no metadata is available
     */
    public @Nullable String getBuildMetadata() {
        return buildMetadata;
    }

    /* ------------------------------------------------------------------
     * BOOLEAN METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Determines if the current version is a pre-release version.
     *
     * @return true if the version is marked as a pre-release, false otherwise.
     */
    public boolean isPreRelease() {
        return preRelease != null;
    }

    /**
     * Determines if the current version is stable. A version is considered stable if it is not a pre-release
     * (indicated by a null value in the preRelease field), and the major version is greater than or equal to 1.
     *
     * @return true if the version is stable, false otherwise
     */
    public boolean isStable() {
        return preRelease == null && major >= 1;
    }

    /* ------------------------------------------------------------------
     * COMPARISON METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Tests whether this version is strictly newer than {@code other}.
     *
     * @param other the version to compare against
     * @return {@code true} if {@code this > other}
     */
    public boolean isNewerThan(Version other) {
        return compareTo(other) > 0;
    }

    /**
     * Tests whether this version is strictly older than {@code other}.
     *
     * @param other the version to compare against
     * @return {@code true} if {@code this < other}
     */
    public boolean isOlderThan(Version other) {
        return compareTo(other) < 0;
    }

    /**
     * Tests precedence equality (ignores build metadata, per SemVer spec).
     *
     * @param other the version to compare against
     * @return {@code true} if both versions have identical precedence
     */
    public boolean isEqualTo(Version other) {
        return compareTo(other) == 0;
    }

    /**
     * Compares this version object with the specified version object for order.
     *
     * @param other the version object to be compared to this instance; must not be null.
     * @return a negative integer, zero, or a positive integer as this version is
     * less than, equal to, or greater than the specified version.
     */
    @Override
    public int compareTo(@NotNull Version other) {
        Objects.requireNonNull(other, () -> MoleculeAPI.translate("molecule.version.error.null_other"));

        int c = Long.compare(this.major, other.major);
        if (c != 0) return c;

        c = Long.compare(this.minor, other.minor);
        if (c != 0) return c;

        c = Long.compare(this.patch, other.patch);
        if (c != 0) return c;

        return comparePreRelease(this.preRelease, other.preRelease);
    }

    /* ------------------------------------------------------------------
     * UTILITY METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Compares two pre-release identifiers according to Semantic Versioning (SemVer) 2.0.0 precedence rules.
     * Pre-release versions are compared lexically and numerically based on their components,
     * where versions without pre-release identifiers are considered to have higher precedence.
     *
     * @param a the first pre-release identifier, or {@code null} if the version is stable
     * @param b the second pre-release identifier, or {@code null} if the version is stable
     * @return an integer representing the comparison result:
     * a negative number if {@code a} has lower precedence than {@code b},
     * zero if they are equal in precedence,
     * or a positive number if {@code a} has higher precedence than {@code b}
     */
    private static int comparePreRelease(String a, String b) {
        // A version without a pre-release has higher precedence than one with.
        if (Objects.equals(a, b)) return 0;
        if (a == null) return 1;
        if (b == null) return -1;

        String[] left = a.split("\\.");
        String[] right = b.split("\\.");
        int len = Math.min(left.length, right.length);

        for (int i = 0; i < len; i++) {
            int cmp = compareIdentifier(left[i], right[i]);
            if (cmp != 0) return cmp;
        }
        return Integer.compare(left.length, right.length);
    }

    /**
     * Compares two identifiers according to Semantic Versioning (SemVer) 2.0.0 precedence rules.
     * Numeric identifiers are compared numerically, while non-numeric identifiers are compared lexically.
     * Numeric identifiers always have lower precedence than non-numeric identifiers.
     *
     * @param a the first identifier to compare
     * @param b the second identifier to compare
     * @return a negative integer if {@code a} has lower precedence than {@code b},
     * zero if they are equal in precedence,
     * or a positive integer if {@code a} has higher precedence than {@code b}
     */
    private static int compareIdentifier(String a, String b) {
        boolean aNum = NUMERIC.matcher(a).matches();
        boolean bNum = NUMERIC.matcher(b).matches();

        // Compare numerically; use long to avoid overflow on huge identifiers.
        if (aNum && bNum) return Long.compare(Long.parseLong(a), Long.parseLong(b));

        // Numeric identifiers always have lower precedence than non-numeric.
        if (aNum) return -1;
        if (bNum) return 1;
        return a.compareTo(b);
    }

    /**
     * Validates whether the input string represents a valid pre-release identifier
     * according to the Semantic Versioning (SemVer) 2.0.0 specification.
     *
     * @param s the pre-release identifier to validate, which may consist of alphanumeric
     *          characters and dots, and must adhere to the SemVer specification.
     * @return {@code true} if the input string is a valid pre-release identifier,
     * {@code false} otherwise.
     */
    private static boolean isValidPreRelease(String s) {
        return SEMVER_PATTERN.matcher("0.0.0-" + s).matches();
    }

    /**
     * Validates whether the input string represents a valid build metadata identifier
     * according to the Semantic Versioning (SemVer) 2.0.0 specification.
     *
     * @param s the build metadata identifier to validate, which may consist of alphanumeric
     *          characters and dots, and must adhere to the SemVer specification.
     * @return {@code true} if the input string is a valid build metadata identifier,
     * {@code false} otherwise.
     */
    private static boolean isValidBuildMetadata(String s) {
        return SEMVER_PATTERN.matcher("0.0.0+" + s).matches();
    }

    /* ------------------------------------------------------------------
     * OBJECT METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Compares this object with the specified object to determine equality.
     *
     * @param o the object to be compared for equality with this instance
     * @return true if the specified object is equal to this instance, otherwise false
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Version)) return false;
        Version v = (Version) o;
        return major == v.major && minor == v.minor && patch == v.patch && Objects.equals(preRelease, v.preRelease) && Objects.equals(buildMetadata, v.buildMetadata);
    }

    /**
     * Returns the hash code value for this object. The hash code is computed based
     * on the values of the major, minor, patch, preRelease, and buildMetadata fields.
     *
     * @return the hash code value of this object.
     */
    @Override
    public int hashCode() {
        return Objects.hash(major, minor, patch, preRelease, buildMetadata);
    }

    /**
     * Returns a string representation of the object, formatted as
     * "major.minor.patch" with optional pre-release and build metadata
     * included if available.
     *
     * @return the string representation of the object in semantic version format
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(major).append('.').append(minor).append('.').append(patch);
        if (preRelease != null) sb.append('-').append(preRelease);
        if (buildMetadata != null) sb.append('+').append(buildMetadata);
        return sb.toString();
    }

    /* ------------------------------------------------------------------
     * NESTED TYPE(S)
     * ------------------------------------------------------------------ */

    /**
     * A builder class for constructing instances of {@link Version}.
     * This class provides methods to set individual version components,
     * such as major, minor, and patch numbers, as well as pre-release
     * and build metadata identifiers. Instances of {@code Builder} can
     * be used in a fluent style by chaining method calls.
     */
    public static class Builder
    {
        private long major;
        private long minor;
        private long patch;
        private String preRelease;
        private String buildMetadata;

        /**
         * Sets the major version number for the {@link Version} being built.
         *
         * @param major the major version number to set
         * @return the current {@code Builder} instance for method chaining
         */
        public Builder major(long major) {
            this.major = major;
            return this;
        }

        /**
         * Sets the minor version number for the {@link Version} being built.
         *
         * @param minor the minor version number to set
         * @return the current {@code Builder} instance for method chaining
         */
        public Builder minor(long minor) {
            this.minor = minor;
            return this;
        }

        /**
         * Sets the patch version number for the {@link Version} being built.
         *
         * @param patch the patch version number to set
         * @return the current {@code Builder} instance for method chaining
         */
        public Builder patch(long patch) {
            this.patch = patch;
            return this;
        }

        /**
         * Sets the pre-release version identifier for the {@link Version} being built.
         *
         * @param preRelease the pre-release version identifier to set
         * @return the current {@code Builder} instance for method chaining
         */
        public Builder preRelease(String preRelease) {
            this.preRelease = preRelease;
            return this;
        }

        /**
         * Sets the build metadata for the {@link Version} being built.
         *
         * @param metadata the build metadata to set
         * @return the current {@code Builder} instance for method chaining
         */
        public Builder buildMetadata(String metadata) {
            this.buildMetadata = metadata;
            return this;
        }

        /**
         * Shorthand to set the three core numeric components at once.
         *
         * @param major the major version
         * @param minor the minor version
         * @param patch the patch version
         * @return the current {@code Builder} instance for method chaining
         */
        public @NotNull Builder version(long major, long minor, long patch) {
            return major(major).minor(minor).patch(patch);
        }

        /**
         * Builds a {@link Version} instance using the current state of the {@code Builder}.
         *
         * @return a new {@link Version} instance constructed with the specified major, minor, patch,
         * pre-release, and build metadata values.
         */
        public @NotNull Version build() {
            return new Version(major, minor, patch, preRelease, buildMetadata);
        }
    }
}
