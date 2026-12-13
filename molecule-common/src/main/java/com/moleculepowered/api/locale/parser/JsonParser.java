package com.moleculepowered.api.locale.parser;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.moleculepowered.api.MoleculeAPI;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;

/**
 * A specialized parser for reading and interpreting JSON translation files.
 *
 * <p>This class is responsible for parsing JSON files containing key-value pairs
 * and flattening the data structure into a dot-separated {@code Map<String, String>}
 * format. It relies on the Gson library for JSON deserialization.</p>
 *
 * <h2>Features:</h2>
 * <ul>
 *     - Supports JSON translation files with the "json" extension.
 *     - Processes nested JSON structures into flat, dot-separated paths.
 *     - Works with UTF-8 encoded JSON files.
 * </ul>
 *
 * <p>The class extends {@code AbstractParser} and overrides its {@code parse}
 * method to process input streams of JSON files.</p>
 */
public class JsonParser extends AbstractParser
{
    private static final Type TYPE = new TypeToken<Map<String, Object>>()
    {
    }.getType();
    private final Gson gson;

    /* ------------------------------------------------------------------
     * CONSTRUCTOR(S)
     * ------------------------------------------------------------------ */

    /**
     * Constructs a new {@code JsonParser} instance.
     *
     * <p>This parser extends {@code AbstractParser} and is designed to process
     * JSON translation files. It supports files with the "json" extension
     * and uses the Gson library for JSON deserialization.</p>
     *
     * <p>The constructor initializes the internal Gson object and registers
     * the "json" extension with the parent {@code AbstractParser} class.</p>
     *
     * <p>The resulting JSON file is expected to contain key-value pairs,
     * which are flattened into a dot-separated {@code Map<String, String>}
     * representation during parsing.</p>
     */
    public JsonParser() {
        super("json");
        this.gson = new Gson();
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
     * @param inputStream the input stream containing translation data
     * @return a flat map of translation keys and values
     * @throws IOException if the stream cannot be read or parsed
     */
    @Override
    public @NotNull Map<String, String> parse(@NotNull InputStream inputStream) throws IOException {
        Objects.requireNonNull(inputStream, () -> MoleculeAPI.translate("molecule.parser.error.null_input_stream"));

        try (InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
            Map<String, Object> values = gson.fromJson(reader, TYPE);

            if (values == null) return Map.of();
            return flatten(values);
        }
    }
}
