package com.moleculepowered.api.locale.parser;

import com.moleculepowered.api.MoleculeAPI;
import org.jetbrains.annotations.NotNull;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Objects;

/**
 * A parser implementation for reading and processing YAML translation files.
 *
 * <p>This class extends {@code AbstractParser} and supports both "yml" and "yaml"
 * file extensions. It uses SnakeYAML to load and process YAML data, converting it
 * into a flat {@code Map<String, String>} of translation keys and values.</p>
 *
 * <p>The root of the YAML file must be an object/map. If the file is empty,
 * an empty map is returned. Nested YAML structures are flattened into dot-separated
 * keys, and only string values are retained in the result.</p>
 *
 * <p>See {@link AbstractParser} for common functionality and guidelines for extending
 * parsers.</p>
 */
public class YamlParser extends AbstractParser
{
    private final Yaml yaml;

    /* ------------------------------------------------------------------
     * CONSTRUCTOR(S)
     * ------------------------------------------------------------------ */

    /**
     * Constructs a new {@code YamlParser} instance.
     *
     * <p>This parser supports files with "yml" and "yaml" extensions.
     * It uses the SnakeYAML library to process YAML files and convert
     * their data into a flat map of string keys and string values.</p>
     *
     * <p>The default constructor initializes the internal YAML parser
     * and registers the supported file extensions with the parent
     * {@code AbstractParser} class.</p>
     */
    public YamlParser() {
        super("yml", "yaml");
        this.yaml = new Yaml();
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
        Objects.requireNonNull(inputStream, () -> MoleculeAPI.translateOrDefault("molecule.parser.error.null_input_stream", "inputStream cannot be null because it is required to read YAML translation data."));
        Object loaded = yaml.load(inputStream);

        if (loaded == null) return Map.of();
        if (!(loaded instanceof Map<?, ?>))
            throw new IOException(MoleculeAPI.translateOrDefault("molecule.parser.error.yaml.root_not_map", "YAML translation root must be an object/map."));

        return flatten((Map<?, ?>) loaded);
    }
}
