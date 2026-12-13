package com.moleculepowered.api.locale.parser;

import com.moleculepowered.api.MoleculeAPI;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * An abstract base class for parsers that process translation files.
 *
 * <p>Subclasses must define the logic to parse data from an InputStream
 * into a flat {@code Map<String, String>} of translation keys and values
 * by implementing the {@link #parse(InputStream)} method.</p>
 *
 * <p>This class ensures that subclasses only process files with specified
 * extensions and provides utility methods for common tasks such as
 * normalizing keys and flattening nested data structures.</p>
 */
public abstract class AbstractParser
{
    private final Set<String> supportedExtensions;

    /* ------------------------------------------------------------------
     * CONSTRUCTOR(S)
     * ------------------------------------------------------------------ */

    /**
     * Creates a parser with the file extensions it supports.
     *
     * <p>Extensions may be provided with or without a leading dot.
     * For example, both {@code "json"} and {@code ".json"} are valid.</p>
     *
     * @param supportedExtensions the file extensions supported by this parser
     */
    protected AbstractParser(String... supportedExtensions) {
        Objects.requireNonNull(supportedExtensions, "supportedExtensions cannot be null because each parser must declare which file extensions it supports.");
        this.supportedExtensions = Arrays.stream(supportedExtensions).map(AbstractParser::normalizeExtension).collect(Collectors.toUnmodifiableSet());
    }

    /* ------------------------------------------------------------------
     * GETTER METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Returns the normalized file extensions supported by this parser.
     *
     * @return an immutable set of supported file extensions
     */
    @UnmodifiableView
    public final @NotNull Set<String> supportedExtensions() {
        return supportedExtensions;
    }

    /* ------------------------------------------------------------------
     * BOOLEAN METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Returns whether this parser supports the provided file extension.
     *
     * @param extension the file extension to check
     * @return {@code true} if this parser supports the extension
     */
    public final boolean supports(@NotNull String extension) {
        Objects.requireNonNull(extension, () -> MoleculeAPI.translate("molecule.parser.error.null_extension"));
        return supportedExtensions.contains(normalizeExtension(extension));
    }

    /* ------------------------------------------------------------------
     * PARSING METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Parses translations from a file path.
     *
     * <p>This method opens the file as an {@link InputStream} and delegates to
     * {@link #parse(InputStream)}.</p>
     *
     * @param path the translation file path
     * @return a flat map of translation keys and values
     * @throws IOException if the file cannot be read or parsed
     */
    public final @NotNull Map<String, String> parse(@NotNull Path path) throws IOException {
        Objects.requireNonNull(path, () -> MoleculeAPI.translate("molecule.parser.error.null_path"));

        try (InputStream inputStream = Files.newInputStream(path)) {
            return parse(inputStream);
        }
    }

    /**
     * Parses translations from an input stream.
     *
     * <p>Implementations should return a flat {@code Map<String, String>}
     * where each key is the translation path and each value is the translated
     * message.</p>
     *
     * @param inputStream the input stream containing translation data
     * @return a flat map of translation keys and values
     * @throws IOException if the stream cannot be read or parsed
     */
    public abstract @NotNull Map<String, String> parse(@NotNull InputStream inputStream) throws IOException;

    /* ------------------------------------------------------------------
     * UTILITY METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Flattens a nested map into dot-separated translation keys.
     *
     * @param source the nested source map
     * @return a flat map of dot-separated keys and string values
     */
    protected final @NotNull Map<String, String> flatten(@NotNull Map<?, ?> source) {
        Objects.requireNonNull(source, () -> MoleculeAPI.translate("molecule.parser.error.null_source"));

        Map<String, String> result = new LinkedHashMap<>();
        flattenInto(result, null, source);
        return result;
    }

    /**
     * Flattens a nested map into dot-separated translation keys.
     *
     * @param result the target map to store flattened key-value pairs
     * @param prefix the current prefix for nested keys (null for top-level)
     * @param source the nested source map to be flattened
     */
    private void flattenInto(@NotNull Map<String, String> result, @Nullable String prefix, @NotNull Map<?, ?> source) {
        for (Map.Entry<?, ?> entry : source.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null) {
                continue;
            }

            String key = normalizeKey(String.valueOf(entry.getKey()));
            String fullKey = prefix == null ? key : prefix + "." + key;
            Object value = entry.getValue();

            if (value instanceof Map<?, ?>) {
                flattenInto(result, fullKey, (Map<?, ?>) value);
                continue;
            }

            result.put(fullKey, String.valueOf(value));
        }
    }

    /**
     * Normalizes a translation key.
     *
     * <p>The default behavior trims surrounding whitespace and rejects blank
     * keys.</p>
     *
     * @param key the translation key
     * @return the normalized key
     */
    protected final @NotNull String normalizeKey(@NotNull String key) {
        Objects.requireNonNull(key, () -> MoleculeAPI.translate("molecule.parser.error.null_key"));

        String normalized = key.trim();

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(MoleculeAPI.translate("molecule.parser.error.blank_key"));
        }

        return normalized;
    }

    /**
     * Normalizes a file extension.
     *
     * <p>The default behavior lowercases the extension, trims whitespace,
     * and removes a leading dot when present.</p>
     *
     * @param extension the file extension
     * @return the normalized extension
     */
    protected static @NotNull String normalizeExtension(@NotNull String extension) {
        Objects.requireNonNull(extension, "extension cannot be null because it is required to normalize the file extension.");

        String normalized = extension.trim().toLowerCase(Locale.ROOT);

        if (normalized.startsWith(".")) {
            normalized = normalized.substring(1);
        }

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(MoleculeAPI.translate("molecule.parser.error.blank_extension"));
        }

        return normalized;
    }
}