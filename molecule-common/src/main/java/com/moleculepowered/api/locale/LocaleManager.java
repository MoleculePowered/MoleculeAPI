package com.moleculepowered.api.locale;

import com.moleculepowered.api.locale.bundle.AbstractBundle;
import com.moleculepowered.api.locale.parser.AbstractParser;
import com.moleculepowered.api.locale.registry.BundleRegistry;
import com.moleculepowered.api.locale.registry.ParserRegistry;
import com.moleculepowered.api.model.Manager;
import com.moleculepowered.spi.MoleculeService;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * Defines the central contract for locale-aware translation management.
 * <p>
 * A {@code LocaleManager} coordinates the locale used for translation,
 * registered translation parsers, and registered translation bundles. It
 * provides methods for configuring the default locale, adding parsers and
 * bundles, accessing the underlying registries, checking locale support, and
 * resolving translation keys into localized text.
 * <p>
 * Implementations are responsible for determining how bundles are loaded,
 * how parsers are selected for translation resources, and how fallback
 * behavior is applied when a translation is unavailable for a requested
 * locale.
 *
 * @since 1.0.0
 *
 * @see Manager
 * @see Translator
 * @see Locale
 * @see AbstractParser
 * @see AbstractBundle
 *
 * @author OMGitzFROST
 */
public abstract class LocaleManager implements Manager, Translator, MoleculeService
{
    // ------------------------------------------------------------------
    // CONFIGURATION METHOD(S)
    // ------------------------------------------------------------------

    /**
     * Sets the default locale for this {@code LocaleManager}.
     *
     * <p>The default locale is used as the ultimate fallback by
     * {@link #translate(String, Object...)} and as the implicit target when no
     * locale is supplied explicitly.</p>
     *
     * @param locale the locale to set as default; must not be {@code null}
     */
    public abstract void setLocale(@NotNull Locale locale);

    /**
     * Registers a single {@link AbstractParser} with this manager.
     *
     * <p>Parsers are consulted in registration order when a bundle needs to
     * convert a discovered file into translation entries; the first parser
     * that {@linkplain AbstractParser#supports(String) supports} the file's
     * extension wins.</p>
     *
     * @param parser the parser to register; must not be {@code null}
     */
    public abstract void addParser(AbstractParser parser);

    /**
     * Registers a single {@link AbstractBundle} with this manager.
     *
     * <p>Bundles registered at runtime are typically loaded immediately by the
     * default implementation, so their translations become available to the
     * next {@link #translate(Locale, String, Object...)} call.</p>
     *
     * @param bundle the bundle to register; must not be {@code null}
     */
    public abstract void addBundle(AbstractBundle bundle);

    /**
     * Registers one or more parsers in a single call.
     *
     * <p>Equivalent to invoking {@link #addParser(AbstractParser)} for each
     * element in order.</p>
     *
     * @param parsers the parsers to register; none of the supplied entries may
     *                be {@code null}
     */
    public abstract void addParsers(AbstractParser... parsers);

    /**
     * Registers one or more bundles in a single call.
     *
     * <p>Equivalent to invoking {@link #addBundle(AbstractBundle)} for each
     * element in order.</p>
     *
     * @param bundles the bundles to register; none of the supplied entries may
     *                be {@code null}
     */
    public abstract void addBundles(AbstractBundle... bundles);

    /* ------------------------------------------------------------------
     * GETTER METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Returns the locale currently configured as the default.
     *
     * @return the active default {@link Locale}; never {@code null}
     */
    public abstract @NotNull Locale getDefaultLocale();

    /**
     * Retrieves the locale currently set or configured for this instance.
     *
     * @return the currently active {@link Locale}; never {@code null}
     */
    public abstract Locale getLocale();

    /**
     * Retrieves the {@link ParserRegistry} backing this manager.
     *
     * <p>The registry exposes the full collection of registered parsers and
     * may be used by advanced callers that need to inspect or manipulate
     * parser registration directly.</p>
     *
     * @return the active parser registry; never {@code null}
     */
    public abstract ParserRegistry getParserRegistry();

    /**
     * Retrieves the {@link BundleRegistry} backing this manager.
     *
     * <p>The registry exposes the full collection of registered bundles and
     * may be used by advanced callers that need to inspect or manipulate
     * bundle registration directly.</p>
     *
     * @return the active bundle registry; never {@code null}
     */
    public abstract BundleRegistry getBundleRegistry();

    /**
     * Checks whether the specified locale is supported by any registered bundle.
     *
     * @param locale the locale to check; must not be {@code null}
     * @return {@code true} if translations exist for the given locale or its language,
     *         or if it is English/ROOT fallback
     */
    public abstract boolean isSupported(@NotNull Locale locale);

    /* ------------------------------------------------------------------
     * DEFAULT METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Attempts to resolve the specified key for the supplied locale.
     *
     * <p>This nullable lookup is the provider extension point: implementations can
     * resolve translations from bundles or another translation service without
     * deciding the caller's fallback policy. Public {@code translate} methods
     * wrap it and return the original key when no provider resolves it.</p>
     *
     * @param locale the locale to translate into; must not be {@code null}
     * @param key the translation key to resolve; must not be {@code null}
     * @param param optional formatting arguments to apply to the resolved text; may be empty or {@code null}
     * @return the localized translation, or {@code null} when no translation is available
     */
    public abstract @Nullable String translateOrNull(@NotNull Locale locale, @NotNull String key, @Nullable Object... param);

    /**
     * Translates the specified key into a localized string for the supplied locale.
     * <p>
     * If no translation can be resolved, the original key is returned as a fallback.
     * Optional parameters may be used to format or interpolate values into the
     * resolved translation.
     *
     * @param locale the locale to translate into; must not be {@code null}
     * @param key the translation key to resolve; must not be {@code null}
     * @param param optional formatting arguments to apply to the resolved text; may be empty or {@code null}
     * @return the localized translation, or the original key when no translation is available
     */
    public abstract @NotNull String translate(@NotNull Locale locale, @NotNull String key, @Nullable Object... param);

    /**
     * Translates the specified key using the currently active locale.
     * <p>
     * If no translation can be resolved, the original key is returned as a fallback.
     * Optional parameters may be used to format or interpolate values into the
     * resolved translation.
     *
     * @param key the translation key to resolve; must not be {@code null}
     * @param param optional formatting arguments to apply to the resolved text; may be empty or {@code null}
     * @return the localized translation for the current locale, or the original key when no translation is available
     */
    public abstract @NotNull String translate(String key, Object... param);
}
