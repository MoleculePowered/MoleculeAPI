package com.moleculepowered.api.locale;

import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * Functional contract for resolving translation keys into localized strings.
 *
 * <p>{@code Translator} is the minimal abstraction over the locale subsystem
 * that callers depend on when they only need to render text and do not care
 * about how bundles, parsers, or registries are configured. By keeping the
 * contract to a single method it can be implemented either by a full
 * {@code LocaleManager} or by lightweight, test-only stand-ins.</p>
 *
 * <p>Implementations are expected to be thread-safe — translation lookups
 * frequently occur from multiple threads (chat handlers, schedulers, async
 * tasks) — and must tolerate missing keys gracefully by returning {@code null}
 * rather than throwing. This nullable result lets a caller compose multiple
 * translation providers before applying its chosen fallback, such as returning
 * the original key.</p>
 *
 * @author OMGitzFROST
 * @since 1.0.0
 */
@FunctionalInterface
public interface Translator
{
    /* ------------------------------------------------------------------
     * TRANSLATION METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Translates a key into a localized string for the supplied locale.
     *
     * <p>The contract is intentionally permissive: implementations may apply
     * locale fallbacks (e.g. requested locale → language-only → default
     * locale → {@link Locale#ROOT}) before giving up. When optional
     * formatting arguments are provided they are interpolated into the
     * resolved value, typically through {@link java.text.MessageFormat}.</p>
     *
     * @param locale the locale to translate into; implementations may fall
     *               back to a default when the requested locale has no entry
     * @param key    the translation key to resolve
     * @param args   optional formatting arguments to interpolate into the
     *               resolved text; may be empty
     * @return the localized string, or {@code null} when this translator cannot
     *         resolve the key
     */
    @Nullable String translate(Locale locale, String key, Object... args);
}
