package com.moleculepowered.api.locale.parser;

import com.moleculepowered.api.MoleculeAPI;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

/**
 * Parser implementation for handling {@code .properties} files.
 *
 * <p>This class provides functionality to parse {@code .properties} files
 * into a flat key-value map for translation purposes. It extends the
 * {@link AbstractParser} base class and specifies support for the
 * {@code .properties} file extension.</p>
 */
public class PropertiesParser extends AbstractParser
{
    /* ------------------------------------------------------------------
     * CONSTRUCTOR(S)
     * ------------------------------------------------------------------ */

    /**
     * Creates a parser that handles files with the {@code .properties} extension.
     */
    public PropertiesParser() {
        super("properties");
    }

    /* ------------------------------------------------------------------
     * PARSING METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Parses translations from an input stream.
     *
     * <p>Implementations should return a flat {@code Map<String, String>}
     * where each key is the translation path and each value is the translated
     * message.</p>
     *
     * <p>This implementation delegates to {@link java.util.Properties} for the
     * underlying decoding and normalises every key through
     * {@link #normalizeKey(String)} before returning the result.</p>
     *
     * @param inputStream the input stream containing translation data
     * @return a flat map of translation keys and values
     * @throws IOException if the stream cannot be read or parsed
     */
    @Override
    public @NotNull Map<String, String> parse(@NotNull InputStream inputStream) throws IOException {
        Objects.requireNonNull(inputStream, () -> MoleculeAPI.translateOrDefault("molecule.parser.error.null_input_stream", "inputStream cannot be null because it is required to read translation data."));
        Properties properties = new Properties();
        try (InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }

        Map<String, String> translations = new LinkedHashMap<>();

        for (String key : properties.stringPropertyNames()) {
            translations.put(normalizeKey(key), properties.getProperty(key));
        }

        return translations;
    }
}
