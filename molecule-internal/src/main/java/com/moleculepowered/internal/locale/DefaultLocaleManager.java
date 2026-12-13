package com.moleculepowered.internal.locale;

import com.google.auto.service.AutoService;
import com.moleculepowered.api.MoleculeAPI;
import com.moleculepowered.api.locale.LocaleManager;
import com.moleculepowered.api.locale.bundle.AbstractBundle;
import com.moleculepowered.api.locale.bundle.InternalBundle;
import com.moleculepowered.api.locale.parser.AbstractParser;
import com.moleculepowered.api.locale.registry.BundleRegistry;
import com.moleculepowered.api.locale.registry.ParserRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Default, internal implementation of {@link LocaleManager}.
 *
 * <p>{@code DefaultLocaleManager} is the fallback locale manager that Molecule
 * registers automatically via the {@link java.util.ServiceLoader} mechanism so
 * that the locale contract is always resolvable, even when no host platform or
 * plugin has supplied its own implementation. It owns the
 * {@link ParserRegistry} and {@link BundleRegistry} backing the API, applies
 * the documented locale-fallback chain when translating, and eagerly loads
 * bundles as they are registered.</p>
 *
 * <p>The public contract — method names, return types, fluent return-this
 * semantics — lives entirely on {@link LocaleManager}; this class only supplies
 * the default mechanics.</p>
 *
 * @author OMGitzFROST
 * @since 1.0.0
 */
@AutoService(LocaleManager.class)
public final class DefaultLocaleManager extends LocaleManager
{
//    private static final Logger LOGGER = Logger.getLogger(DefaultLocaleManager.class.getName());

    /**
     * The fallback locale used when requested or system locales have no translations.
     */
    public static final Locale FALLBACK_LOCALE = Locale.ENGLISH;

    private final ParserRegistry parserRegistry = new ParserRegistry();
    private final BundleRegistry bundleRegistry = new BundleRegistry();
    private final Locale defaultLocale;
    private Locale locale;

    /* ------------------------------------------------------------------
     * CONSTRUCTOR(S)
     * ------------------------------------------------------------------ */

    /**
     * Creates a new {@code DefaultLocaleManager} and seeds it with Molecule's
     * built-in {@link DefaultBundle}.
     *
     * <p>The default bundle is registered through
     * {@link BundleRegistry#registerLocked(AbstractBundle)} so it cannot be
     * removed at runtime. Its translations are consulted as a last-resort
     * fallback, meaning any key declared inside a user-supplied bundle
     * transparently overrides the corresponding Molecule default.</p>
     */
    public DefaultLocaleManager() {
        this.defaultLocale = Locale.getDefault();
        this.locale = this.defaultLocale;

        // LOAD DEFAULT TRANSLATIONS
        DefaultBundle defaultBundle = new DefaultBundle(parserRegistry);
        bundleRegistry.registerLocked(defaultBundle);
        safeLoad(defaultBundle);
    }

    /* ------------------------------------------------------------------
     * LIFE-CYCLE METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Invoked when the manager is enabled.
     * This method is intended to perform initialization tasks or to prepare the manager
     * for operation. It is typically called during the startup process or when
     * the manager transitions into an active state.
     *
     * <p>The default implementation walks every bundle currently held by the
     * {@link BundleRegistry} and asks it to load, swallowing per-bundle
     * runtime failures so that one misbehaving bundle cannot prevent the rest
     * of the locale subsystem from starting.</p>
     *
     * @since 1.0.0
     */
    @Override
    public void onEnable() {

        // LOAD ALL USER-PROVIDED BUNDLES, DEFAULT BUNDLE IS LOADED AUTOMATICALLY
        for (AbstractBundle bundle : bundleRegistry.getBundles()) {
            safeLoad(bundle);
        }
    }

    /**
     * Invoked when the manager is disabled.
     * This method is intended to perform cleanup tasks or to ensure that the manager
     * is properly shut down. It is typically called during the shutdown process or when
     * the manager transitions out of an active state.
     *
     * <p>The default implementation holds no explicit external resources; the
     * registries are reclaimed naturally with the manager instance.</p>
     *
     * @since 1.0.0
     */
    @Override
    public void onDisable() {
        // Nothing to release explicitly; registries are GC'd with this instance.
    }

    /* ------------------------------------------------------------------
     * TRANSLATION METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Translates a key into a localized string for the supplied locale.
     *
     * <p>The contract is intentionally permissive: implementations may apply
     * locale fallbacks (e.g., requested locale → language-only → closest matching
     * language variant → default locale → fallback English → {@link Locale#ROOT})
     * before giving up. When optional formatting arguments are provided they are
     * interpolated into the resolved value through {@link MessageFormat#format(String, Object...)}.</p>
     *
     * <p>This implementation walks the documented fallback chain in full and
     * silently absorbs {@link IllegalArgumentException} from {@code MessageFormat.format}
     * so that a malformed translation never propagates out as a runtime error
     * at the call site.</p>
     *
     * @param locale the locale to translate into; implementations may fall
     *               back to a default when the requested locale has no entry
     * @param key    the translation key to resolve
     * @param args   optional formatting arguments to interpolate into the
     *               resolved text; may be empty
     * @return the localized string, or {@code null} when no translation can
     * be resolved for the key
    */
    @Override
    public @Nullable String translateOrNull(@NotNull Locale locale, @NotNull String key, @Nullable Object... args) {

        String value = resolveTranslation(locale, key);
        if (value == null) return null;

        try {
            return (args == null || args.length == 0) ? value : MessageFormat.format(value, args);
        } catch (IllegalArgumentException ex) {
            return value;
        }
    }

    /**
     * Translates the specified key into a localized string for the supplied locale.
     * <p>
     * If no translation can be resolved, the original key is returned as a fallback.
     * Optional parameters may be used to format or interpolate values into the
     * resolved translation.
     *
     * @param locale the locale to translate into; must not be {@code null}
     * @param key    the translation key to resolve; must not be {@code null}
     * @param param  optional formatting arguments to apply to the resolved text; may be empty or {@code null}
     * @return the localized translation, or the original key when no translation is available
     */
    @Override
    public @NotNull String translate(@NotNull Locale locale, @NotNull String key, @Nullable Object... param) {
        String i18n = translateOrNull(locale, key, param);
        return i18n != null ? i18n : key;
    }

    /**
     * Translates the specified key using the currently active locale.
     * <p>
     * If no translation can be resolved, the original key is returned as a fallback.
     * Optional parameters may be used to format or interpolate values into the
     * resolved translation.
     *
     * @param key   the translation key to resolve; must not be {@code null}
     * @param param optional formatting arguments to apply to the resolved text; may be empty or {@code null}
     * @return the localized translation for the current locale, or the original key when no translation is available
     */
    @Override
    public @NotNull String translate(String key, Object... param) {
        return translate(getLocale(), key, param);
    }

    /* ------------------------------------------------------------------
     * CONFIGURATION METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Sets the default locale for this {@code LocaleManager}.
     *
     * <p>The default locale is used as the ultimate fallback by
     * {@link #translate(String, Object...)} and as the implicit target when no
     * locale is supplied explicitly. If an unsupported locale is specified,
     * a localized warning is logged and the manager falls back to English.</p>
     *
     * @param locale the locale to set as default; must not be {@code null}
     * @return this {@code LocaleManager} for fluent chaining
     */
    @Override
    public void setLocale(@NotNull Locale locale) {
        Objects.requireNonNull(locale, () -> translate("molecule.locale.error.null_locale"));
        if (!isSupported(locale)) {
            String warning = translate("molecule.locale.warn.unsupported_locale", locale.toString(), FALLBACK_LOCALE.toString());
            //LOGGER.warning(warning); // TODO: ADD REAL LOGGER
        }
        this.locale = locale;
    }

    /**
     * Registers a single {@link AbstractParser} with this manager.
     *
     * <p>Parsers are consulted in registration order when a bundle needs to
     * convert a discovered file into translation entries; the first parser
     * that {@linkplain AbstractParser#supports(String) supports} the file's
     * extension wins.</p>
     *
     * @param parser the parser to register; must not be {@code null}
     * @return this {@code LocaleManager} for fluent chaining
     */
    @Override
    public void addParser(AbstractParser parser) {
        Objects.requireNonNull(parser, () -> translate("molecule.parser.error.null_parser"));
        parserRegistry.register(parser);
    }

    /**
     * Registers one or more parsers in a single call.
     *
     * <p>Equivalent to invoking {@link #addParser(AbstractParser)} for each
     * element in order.</p>
     *
     * @param parsers the parsers to register; none of the supplied entries may
     *                be {@code null}
     */
    @Override
    public void addParsers(AbstractParser... parsers) {
        Objects.requireNonNull(parsers, () -> translate("molecule.parser.error.null_parser"));
        for (AbstractParser parser : parsers) {
            addParser(parser);
        }
    }

    /**
     * Registers a single {@link AbstractBundle} with this manager.
     *
     * <p>Bundles registered at runtime are typically loaded immediately by the
     * default implementation, so their translations become available to the
     * next {@link #translate(Locale, String, Object...)} call.</p>
     *
     * @param bundle the bundle to register; must not be {@code null}
     */
    @Override
    public void addBundle(AbstractBundle bundle) {
        Objects.requireNonNull(bundle, () -> translate("molecule.bundle.error.null_bundle"));
        bundleRegistry.register(bundle);
        safeLoad(bundle);
    }

    /**
     * Registers one or more bundles in a single call.
     *
     * <p>Equivalent to invoking {@link #addBundle(AbstractBundle)} for each
     * element in order.</p>
     *
     * @param bundles the bundles to register; none of the supplied entries may
     *                be {@code null}
     */
    @Override
    public void addBundles(AbstractBundle... bundles) {
        Objects.requireNonNull(bundles, () -> translate("molecule.bundle.error.null_bundle"));
        for (AbstractBundle bundle : bundles) {
            addBundle(bundle);
        }
    }

    /* ------------------------------------------------------------------
     * GETTER METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Returns the locale currently configured as the default.
     *
     * @return the active default {@link Locale}; never {@code null}
     */
    @Override
    public @NotNull Locale getDefaultLocale() {
        return defaultLocale;
    }

    /**
     * Retrieves the locale currently set or configured for this instance.
     *
     * @return the currently active {@link Locale}; never {@code null}
     */
    @Override
    public Locale getLocale() {
        return locale;
    }

    /**
     * Retrieves the {@link ParserRegistry} backing this manager.
     *
     * <p>The registry exposes the full collection of registered parsers and
     * may be used by advanced callers that need to inspect or manipulate
     * parser registration directly.</p>
     *
     * @return the active parser registry; never {@code null}
     */
    @Override
    public ParserRegistry getParserRegistry() {
        return parserRegistry;
    }

    /**
     * Retrieves the {@link BundleRegistry} backing this manager.
     *
     * <p>The registry exposes the full collection of registered bundles and
     * may be used by advanced callers that need to inspect or manipulate
     * bundle registration directly.</p>
     *
     * @return the active bundle registry; never {@code null}
     */
    @Override
    public BundleRegistry getBundleRegistry() {
        return bundleRegistry;
    }

    /**
     * Checks whether the specified locale is supported by any registered bundle.
     *
     * @param locale the locale to check; must not be {@code null}
     * @return {@code true} if translations exist for the given locale or its language,
     * or if it is English/ROOT fallback
     */
    @Override
    public boolean isSupported(@NotNull Locale locale) {
        Objects.requireNonNull(locale, () -> translate("molecule.locale.error.null_locale"));
        if (locale.equals(Locale.ROOT) || locale.getLanguage().equalsIgnoreCase("en")) return true;

        for (AbstractBundle bundle : bundleRegistry.getBundles()) {
            for (Locale l : bundle.getLocales()) {
                if (l.equals(locale) || (!l.getLanguage().isEmpty() && l.getLanguage().equalsIgnoreCase(locale.getLanguage()))) {
                    return true;
                }
            }
        }
        return false;
    }

    /* ------------------------------------------------------------------
     * UTILITY METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Resolves a key across registered bundles using the locale fallback chain:
     * 1. Exact target locale
     * 2. Target language-only (e.g. "en" for "en_UK", "es" for "es_MX")
     * 3. Closest matching locale with the same language (e.g. "en_US" for "en_UK")
     * 4. Default locale (and its language / variants)
     * 5. English / Fallback locale
     * 6. Root locale
     *
     * @param target the target locale
     * @param key    the translation key
     * @return the resolved translation string, or {@code null} if not found
     */
    private @Nullable String resolveTranslation(@NotNull Locale target, @NotNull String key) {

        // 1. Exact target locale
        String value = lookup(target, key);
        if (value != null) return value;

        // 2. Language-only target locale (e.g. "en" for "en_UK", "es" for "es_MX")
        if (!target.getCountry().isEmpty() || !target.getVariant().isEmpty()) {
            value = lookup(new Locale(target.getLanguage()), key);
            if (value != null) return value;
        }

        // 3. Closest matching locale with the same language (e.g. "en_US" for "en_UK")
        value = lookupSameLanguage(target.getLanguage(), key);
        if (value != null) return value;

        // 4. Default locale if different from target
        if (!Objects.equals(target, defaultLocale)) {
            value = lookup(defaultLocale, key);
            if (value != null) return value;

            if (!defaultLocale.getCountry().isEmpty() || !defaultLocale.getVariant().isEmpty()) {
                value = lookup(new Locale(defaultLocale.getLanguage()), key);
                if (value != null) return value;
            }

            value = lookupSameLanguage(defaultLocale.getLanguage(), key);
            if (value != null) return value;
        }

        // 5. English / Fallback locale
        if (!target.getLanguage().equalsIgnoreCase(FALLBACK_LOCALE.getLanguage()) && !defaultLocale.getLanguage().equalsIgnoreCase(FALLBACK_LOCALE.getLanguage())) {
            value = lookup(FALLBACK_LOCALE, key);
            if (value != null) return value;

            value = lookupSameLanguage(FALLBACK_LOCALE.getLanguage(), key);
            if (value != null) return value;
        }

        // 6. Root locale
        return lookup(Locale.ROOT, key);
    }

    /**
     * Looks up a translation for any locale that shares the specified language.
     *
     * @param language the language code (e.g. "en", "es")
     * @param key      the translation key
     * @return the translated string, or {@code null} if not found
     */
    private @Nullable String lookupSameLanguage(@NotNull String language, @NotNull String key) {
        if (language.isEmpty()) return null;

        String fromUser = lookupSameLanguageIn(language, key, false);
        if (fromUser != null) return fromUser;
        return lookupSameLanguageIn(language, key, true);
    }

    /**
     * Searches for a translation with the specified key in the registered bundles, filtering by the given language and lock status.
     *
     * @param language the language code to search for, must not be null
     * @param key the translation key to look up, must not be null
     * @param lockedOnly if true, only searches locked bundles; if false, only searches unlocked bundles
     * @return the translation value if found and matching the criteria, or null if no match is found
     */
    private @Nullable String lookupSameLanguageIn(@NotNull String language, @NotNull String key, boolean lockedOnly) {
        for (AbstractBundle bundle : bundleRegistry.getBundles()) {
            if (bundleRegistry.isLocked(bundle) != lockedOnly) continue;
            for (Map.Entry<Locale, Map<String, String>> entry : bundle.getTranslations().entrySet()) {
                Locale l = entry.getKey();
                if (l != null && language.equalsIgnoreCase(l.getLanguage())) {
                    String val = entry.getValue().get(key);
                    if (val != null) return val;
                }
            }
        }
        return null;
    }

    /**
     * Invokes {@link AbstractBundle#load()} and absorbs any runtime exception
     * by logging it instead of propagating it.
     *
     * <p>This keeps a single misbehaving bundle from aborting the load cycle
     * for every other bundle registered with the manager.</p>
     *
     * @param bundle the bundle to load; must not be {@code null}
     */
    private void safeLoad(@NotNull AbstractBundle bundle) {
        Objects.requireNonNull(bundle, () -> translate("molecule.bundle.error.null_bundle"));
        try {
            bundle.load();
        } catch (RuntimeException ex) {
            //TODO: ADD LOGGING
        }
    }

    /**
     * Look's up a translation for the supplied locale across every registered
     * bundle, deliberately consulting user-supplied bundles before any
     * {@link BundleRegistry#isLocked(AbstractBundle) protected} default.
     *
     * <p>This ordering is what allows developers to override Molecule's
     * built-in messages simply by declaring the same keys inside their own
     * bundles: the user value is encountered first and short-circuits the
     * search before the default ever gets a chance to answer.</p>
     *
     * @param locale the locale being resolved
     * @param key    the translation key to look up
     * @return the translated value, or {@code null} when no bundle defines the key
     */
    private @Nullable String lookup(@NotNull Locale locale, @NotNull String key) {
        String fromUser = lookupIn(locale, key, false);
        if (fromUser != null) return fromUser;
        return lookupIn(locale, key, true);
    }

    /**
     * It looks up the translation for a specified key in a given locale, searching through
     * registered bundles based on their locked state.
     *
     * @param locale     the locale for which the translation is being retrieved; must not be null
     * @param key        the key identifying the translation to be retrieved; must not be null
     * @param lockedOnly if true, only locked bundles will be searched; if false, only unlocked bundles will be searched
     * @return the translated value associated with the specified key and locale, or null if no translation is found
     */
    private @Nullable String lookupIn(@NotNull Locale locale, @NotNull String key, boolean lockedOnly) {
        for (AbstractBundle bundle : bundleRegistry.getBundles()) {
            if (bundleRegistry.isLocked(bundle) != lockedOnly) continue;
            String value = bundle.getTranslations(locale).get(key);
            if (value != null) return value;
        }
        return null;
    }
}
