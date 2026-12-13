package com.moleculepowered.api.locale.bundle;

import com.moleculepowered.api.MoleculeAPI;
import com.moleculepowered.api.locale.LocaleManager;
import com.moleculepowered.api.locale.parser.AbstractParser;
import com.moleculepowered.api.locale.registry.ParserRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.IllformedLocaleException;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.moleculepowered.api.MoleculeAPI.translate;

/**
 * Base class for all translation bundles in the Molecule locale system.
 *
 * <p>A bundle represents a collection of translation files that share a common
 * <em>bundle name</em> (a file-name prefix). Each individual file inside a
 * bundle must encode the {@link Locale} it carries in its file name, separated
 * from the prefix by an underscore — for example {@code messages_en_US.properties}
 * or {@code lang_fr.yml}.</p>
 *
 * <p>Subclasses are responsible only for <em>discovering</em> the candidate
 * source files (from the classpath, the disk, an archive, etc.) and feeding
 * them into {@link #processFile(String, InputStreamSupplier)}. The
 * {@link AbstractBundle} itself performs locale extraction, parser lookup
 * via {@link ParserRegistry}, parsing, and bookkeeping (file list,
 * translations-per-locale, extensions used).</p>
 */
public abstract class AbstractBundle
{
    /**
     * Matches the trailing locale segment in a translation file's base name.
     * Captures patterns such as {@code _en}, {@code _en_US}, or {@code _en_US_POSIX}.
     */
    private static final Pattern LOCALE_SUFFIX = Pattern.compile("_([a-zA-Z]{2,3})(?:_([a-zA-Z]{2}|\\d{3}))?(?:_([0-9a-zA-Z]{1,8}))?$");

    private static final Logger LOGGER = Logger.getLogger(AbstractBundle.class.getName());

    private final ParserRegistry parserRegistry;
    private final String bundleName;

    private final Set<String> files = new LinkedHashSet<>();
    private final Set<String> extensions = new LinkedHashSet<>();
    private final Map<Locale, Map<String, String>> translations = new LinkedHashMap<>();

    /* ------------------------------------------------------------------
     * CONSTRUCTOR(S)
     * ------------------------------------------------------------------ */

    /**
     * Creates a new bundle bound to the supplied bundle name (file prefix).
     *
     * @param bundleName the shared file-name prefix used to identify member files
     */
    protected AbstractBundle(@NotNull String bundleName) {
        Objects.requireNonNull(bundleName, MoleculeAPI.translate("molecule.bundle.error.null_base_name"));
        this.bundleName = normalizeBundleName(bundleName);
        LocaleManager manager = MoleculeAPI.getLocaleManager();
        this.parserRegistry = manager.getParserRegistry();
    }

    /**
     * Creates a new bundle bound to the supplied bundle name and parser
     * registry, bypassing the {@link MoleculeAPI} service lookup.
     *
     * <p>This overload exists primarily for internal use during the
     * bootstrapping of the locale manager itself, where the manager has not
     * yet been published to {@link MoleculeAPI} and therefore cannot be
     * queried for its registry. External callers should prefer the
     * single-argument constructor.</p>
     *
     * @param bundleName     the shared file-name prefix used to identify
     *                       member files
     * @param parserRegistry the parser registry to consult when resolving
     *                       parsers for discovered files; must not be {@code null}
     */
    protected AbstractBundle(@NotNull String bundleName, @NotNull ParserRegistry parserRegistry) {
        this.bundleName = normalizeBundleName(bundleName);
        this.parserRegistry = Objects.requireNonNull(parserRegistry, "parserRegistry cannot be null because it is required to resolve parsers.");
    }

    /* ------------------------------------------------------------------
     * LIFE-CYCLE METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Loads (or reloads) this bundle from its underlying source.
     *
     * <p>Implementations must discover every candidate file that begins with
     * {@link #getBundleName()} and pass each one to
     * {@link #processFile(String, InputStreamSupplier)}.</p>
     */
    public abstract void load();

    /* ------------------------------------------------------------------
     * GETTER METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * @return the bundle name (file prefix) that identifies this bundle
     */
    public final @NotNull String getBundleName() {
        return bundleName;
    }

    /**
     * @return the parser registry used to resolve parsers by file extension
     */
    public final @NotNull ParserRegistry getParserRegistry() {
        return parserRegistry;
    }

    /**
     * @return the number of translation files successfully loaded by this bundle
     */
    public final int getFileCount() {
        return files.size();
    }

    /**
     * @return an unmodifiable view of the file identifiers (paths or resource names) loaded
     */
    @UnmodifiableView
    public final @NotNull Set<String> getFiles() {
        return Collections.unmodifiableSet(files);
    }

    /**
     * @return an unmodifiable view of the file extensions encountered while loading
     */
    @UnmodifiableView
    public final @NotNull Set<String> getExtensions() {
        return Collections.unmodifiableSet(extensions);
    }

    /**
     * @return an unmodifiable view of the locales this bundle has translations for
     */
    @UnmodifiableView
    public final @NotNull Set<Locale> getLocales() {
        return Collections.unmodifiableSet(translations.keySet());
    }

    /**
     * Returns the translations parsed for a specific locale.
     *
     * @param locale the locale to look up
     * @return an unmodifiable map of key-value translation pairs, or an empty map
     * if no translations exist for the locale
     */
    @UnmodifiableView
    public final @NotNull Map<String, String> getTranslations(@NotNull Locale locale) {
        Objects.requireNonNull(locale, () -> MoleculeAPI.translate("molecule.locale.error.null_locale"));
        Map<String, String> map = translations.get(locale);
        return map == null ? Collections.emptyMap() : Collections.unmodifiableMap(map);
    }

    /**
     * Returns every translation held by this bundle, grouped by locale.
     *
     * @return an unmodifiable map of locale → key/value translations
     */
    @UnmodifiableView
    public final @NotNull Map<Locale, Map<String, String>> getTranslations() {
        return Collections.unmodifiableMap(translations);
    }

    /* ------------------------------------------------------------------
     * SUBCLASS HELPER METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Resets the cached state. Subclasses should call this at the top of
     * {@link #load()} when re-loading is supported.
     */
    protected final void reset() {
        files.clear();
        extensions.clear();
        translations.clear();
    }

    /**
     * Processes a single discovered file: validates that it belongs to this
     * bundle, resolves a parser by its extension, extracts a locale from its
     * name, parses its contents, and records the result.
     *
     * @param fileName a human-readable identifier for the file (used for
     *                 logging and {@link #getFiles()} bookkeeping; typically
     *                 a resource path or absolute filesystem path)
     * @param source   a supplier that opens an {@link InputStream} for the
     *                 file's content; invoked at most once
     */
    protected final void processFile(@NotNull String fileName, @NotNull InputStreamSupplier source) {
        Objects.requireNonNull(fileName, "fileName cannot be null.");
        Objects.requireNonNull(source, "source cannot be null.");

        String simpleName = stripDirectory(fileName);
        String extension = extractExtension(simpleName);
        if (extension == null) {
            LOGGER.log(Level.FINE, translate(
                    "molecule.bundle.log.skip_no_extension",
                    fileName));
            return;
        }

        String baseName = simpleName.substring(0, simpleName.length() - extension.length() - 1);
        if (!baseName.equals(bundleName) && !baseName.startsWith(bundleName + "_")) {
            return;
        }

        Optional<AbstractParser> parserOpt = parserRegistry.find(extension);
        if (parserOpt.isEmpty()) {
            LOGGER.log(Level.FINE, translate(
                    "molecule.bundle.log.skip_no_parser",
                    fileName, extension));
            return;
        }

        Locale locale = extractLocale(baseName).orElse(Locale.ROOT);

        try (InputStream in = source.open()) {
            Map<String, String> parsed = parserOpt.get().parse(in);
            translations.computeIfAbsent(locale, l -> new LinkedHashMap<>()).putAll(parsed);
            files.add(fileName);
            extensions.add(extension);
        } catch (IOException ex) {
            LOGGER.log(Level.WARNING, translate(
                    "molecule.bundle.log.load_failed",
                    fileName), ex);
        }
    }

    /* ------------------------------------------------------------------
     * UTILITY METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Extracts the {@link Locale} encoded in a translation file's base name
     * (i.e. the file name without its extension).
     *
     * @param baseName the file's base name (e.g. {@code "messages_en_US"})
     * @return the parsed locale, or {@link Optional#empty()} if no locale
     * suffix is present
     */
    public static @NotNull Optional<Locale> extractLocale(@NotNull String baseName) {
        Objects.requireNonNull(baseName, () -> MoleculeAPI.translate("molecule.bundle.error.null_base_name"));
        Matcher matcher = LOCALE_SUFFIX.matcher(baseName);
        if (!matcher.find()) return Optional.empty();

        String language = matcher.group(1);
        String region = matcher.group(2);
        String variant = matcher.group(3);

        Locale.Builder builder = new Locale.Builder().setLanguage(language.toLowerCase(Locale.ROOT));
        if (region != null) builder.setRegion(region.toUpperCase(Locale.ROOT));
        if (variant != null) builder.setVariant(variant);
        try {
            return Optional.of(builder.build());
        } catch (IllformedLocaleException ex) {
            return Optional.empty();
        }
    }

    private static @NotNull String normalizeBundleName(@NotNull String bundleName) {
        Objects.requireNonNull(bundleName, "bundleName cannot be null.");
        String trimmed = bundleName.trim();
        if (trimmed.isEmpty())
            throw new IllegalArgumentException(MoleculeAPI.translate(
                    "molecule.bundle.error.name_blank"));
        if (trimmed.contains("/") || trimmed.contains("\\"))
            throw new IllegalArgumentException(MoleculeAPI.translate(
                    "molecule.bundle.error.name_is_path"));
        return trimmed;
    }

    private static @NotNull String stripDirectory(@NotNull String fileName) {
        String normalized = fileName.replace('\\', '/');
        int slash = normalized.lastIndexOf('/');
        return slash >= 0 ? normalized.substring(slash + 1) : normalized;
    }

    private static @Nullable String extractExtension(@NotNull String simpleName) {
        int dot = simpleName.lastIndexOf('.');
        if (dot <= 0 || dot == simpleName.length() - 1) return null;
        return simpleName.substring(dot + 1);
    }

    /**
     * Functional interface used by {@link #processFile(String, InputStreamSupplier)}
     * to lazily open the content of a discovered file.
     */
    @FunctionalInterface
    protected interface InputStreamSupplier
    {
        /**
         * Opens an input stream for the underlying file.
         *
         * @return an open stream; the caller is responsible for closing it
         * @throws IOException if the stream cannot be opened
         */
        @NotNull InputStream open() throws IOException;
    }

}
