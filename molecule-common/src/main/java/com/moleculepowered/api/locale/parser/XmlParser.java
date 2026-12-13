package com.moleculepowered.api.locale.parser;

import com.moleculepowered.api.MoleculeAPI;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

/**
 * Parser implementation for handling XML-based translation files.
 *
 * <p>This class provides functionality to parse XML files that follow the
 * standard Java XML {@link java.util.Properties} DTD, where each translation
 * entry is expressed as an {@code <entry key="...">value</entry>} element.
 * Files are read as a flat key-value map suitable for translation lookups.</p>
 *
 * <p>Supported file extension: {@code .xml}.</p>
 *
 * <p>See {@link AbstractParser} for common functionality and guidelines for
 * extending parsers.</p>
 */
public class XmlParser extends AbstractParser
{
    /* ------------------------------------------------------------------
     * CONSTRUCTOR(S)
     * ------------------------------------------------------------------ */

    /**
     * Creates a parser that handles files with the {@code .xml} extension.
     *
     * <p>The XML payload is expected to conform to the standard Java
     * {@link java.util.Properties} XML DTD.</p>
     */
    public XmlParser() {
        super("xml");
    }

    /* ------------------------------------------------------------------
     * PARSING METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Parses translations from an input stream.
     *
     * <p>This implementation delegates to
     * {@link java.util.Properties#loadFromXML(InputStream)} for the underlying
     * decoding and normalises every key through {@link #normalizeKey(String)}
     * before returning the result.</p>
     *
     * @param inputStream the input stream containing translation data
     * @return a flat map of translation keys and values
     * @throws IOException if the stream cannot be read or parsed
     */
    @Override
    public @NotNull Map<String, String> parse(@NotNull InputStream inputStream) throws IOException {
        Objects.requireNonNull(inputStream, () -> MoleculeAPI.translateOrDefault("molecule.parser.error.null_input_stream", "inputStream cannot be null because it is required to read translation data."));
        Properties properties = new Properties();
        properties.loadFromXML(inputStream);

        Map<String, String> translations = new LinkedHashMap<>();

        for (String key : properties.stringPropertyNames()) {
            translations.put(normalizeKey(key), properties.getProperty(key));
        }

        return translations;
    }
}
