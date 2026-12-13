package com.moleculepowered.api.locale.registry;

import com.moleculepowered.api.MoleculeAPI;
import com.moleculepowered.api.locale.parser.AbstractParser;
import com.moleculepowered.api.locale.parser.JsonParser;
import com.moleculepowered.api.locale.parser.PropertiesParser;
import com.moleculepowered.api.locale.parser.YamlParser;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Registry that tracks every {@link AbstractParser} known to the locale system.
 *
 * <p>The registry maintains two collections: parsers explicitly added by the
 * integrator and a separate set of built-in default parsers (properties, YAML,
 * JSON) that Molecule provides out of the box. Lookups via {@link #find(String)}
 * traverse user-registered parsers first so an integrator can override the
 * default behaviour for any extension simply by registering their own parser
 * for that extension.</p>
 *
 * @author OMGitzFROST
 * @since 1.0.0
 */
public class ParserRegistry
{
    private final List<AbstractParser> parsers = new ArrayList<>();
    private final List<AbstractParser> defaultParsers = new ArrayList<>();

    /* ------------------------------------------------------------------
     * CONSTRUCTOR(S)
     * ------------------------------------------------------------------ */

    /**
     * Creates a new registry pre-populated with Molecule's built-in default
     * parsers ({@link PropertiesParser}, {@link YamlParser}, {@link JsonParser}).
     */
    public ParserRegistry() {
        defaultParsers.add(new PropertiesParser());
        defaultParsers.add(new YamlParser());
        defaultParsers.add(new JsonParser());
    }

    /* ------------------------------------------------------------------
     * REGISTRY MANAGEMENT
     * ------------------------------------------------------------------ */

    /**
     * Registers a user-supplied parser with this registry.
     *
     * <p>User-registered parsers take precedence over the built-in defaults
     * during {@link #find(String) extension lookup}.</p>
     *
     * @param parser the parser to register
     */
    public void register(AbstractParser parser) {
        Objects.requireNonNull(parser, () -> MoleculeAPI.translate("molecule.parser.error.null_parser"));
        parsers.add(parser);
    }

    /**
     * Removes a previously registered parser from this registry.
     *
     * <p>Only parsers added via {@link #register(AbstractParser)} may be
     * removed; the built-in defaults remain in place.</p>
     *
     * @param parser the parser to remove
     */
    public void remove(AbstractParser parser) {
        Objects.requireNonNull(parser, () -> MoleculeAPI.translate("molecule.parser.error.null_parser"));
        parsers.remove(parser);
    }

    /* ------------------------------------------------------------------
     * GETTER METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Locates the first parser that {@linkplain AbstractParser#supports(String)
     * supports} the supplied file extension.
     *
     * <p>User-registered parsers are checked before built-in defaults so that
     * integrators can transparently override the bundled behaviour.</p>
     *
     * @param ext the file extension to resolve (with or without a leading dot)
     * @return an {@link Optional} containing the matching parser, or empty if
     *         no parser supports the extension
     */
    public Optional<AbstractParser> find(String ext) {
        Objects.requireNonNull(ext, () -> MoleculeAPI.translate("molecule.parser.error.null_extension"));
        return getParsers().stream().filter(parser -> parser.supports(ext)).findFirst();
    }

    /**
     * Returns the combined view of user-registered and default parsers.
     *
     * <p>User-registered parsers appear first, followed by the built-in
     * defaults. The returned list is a fresh copy and may be modified without
     * affecting the registry.</p>
     *
     * @return the union of registered and default parsers, in lookup order
     */
    public List<AbstractParser> getParsers() {
        List<AbstractParser> parsers = new ArrayList<>();
        parsers.addAll(this.parsers);
        parsers.addAll(defaultParsers);
        return parsers;
    }
}
