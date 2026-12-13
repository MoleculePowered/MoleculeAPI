package com.moleculepowered.api;

import com.moleculepowered.api.console.Console;
import com.moleculepowered.api.locale.LocaleManager;
import com.moleculepowered.spi.ServiceManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * A core class of the Molecule API framework that provides centralized access to
 * the {@link ServiceManager}, enabling the registration, retrieval, management, and
 * lifecycle handling of various services within the framework.
 *
 * <p>
 * The {@code MoleculeAPI} serves as an entry point for applications and integrations
 * interacting with the Molecule ecosystem. It ensures that a central {@link ServiceManager}
 * instance is always available and can be used to manage the services necessary for
 * the operation of the platform or application.
 *
 * <p>
 * This class is immutable and thread-safe.
 */
public final class MoleculeAPI
{
    private static final ServiceManager sm = new ServiceManager();
    private static final LocaleManager lm = sm.require(LocaleManager.class);
    private static final Console co = sm.require(Console.class);

    /**
     * Retrieves the {@link ServiceManager} instance that manages the services
     * within the framework. The returned {@code ServiceManager} provides functionality
     * for registering, retrieving, and managing both default and custom services.
     *
     * @return the {@link ServiceManager} instance associated with this class.
     */
    public static ServiceManager getServiceManager() {
        return sm;
    }

    /**
     * Retrieves the {@link LocaleManager} instance associated with the {@link ServiceManager}.
     * The {@code LocaleManager} facilitates localization by managing locale settings,
     * translation utilities, and resource bundles within the framework.
     *
     * @return the {@link LocaleManager} instance used for managing localization and translation services.
     */
    public static LocaleManager getLocaleManager() {
        return lm;
    }

    /**
     * Retrieves the {@link Console} instance associated with this class.
     * The {@code Console} instance provides methods for interacting with
     * the standard input, output, and error streams, as well as other
     * console-related functionality.
     *
     * @return the {@link Console} instance associated with this class,
     * or {@code null} if the console is unavailable.
     */
    public static Console getConsole() {
        return co;
    }

    /* ------------------------------------------------------------------
     * TRANSLATION METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Translates a key using the active locale configured in the {@link LocaleManager}.
     *
     * @param key  the translation key to resolve
     * @param args optional formatting arguments interpolated into the resolved translation
     * @return the resolved and formatted translation, or the key when no translation is found
     */
    public static @NotNull String translate(@NotNull String key, Object... args) {
        return lm.translate(key, args);
    }

    /**
     * Translates a key using the active locale configured in the {@link LocaleManager},
     * returning the specified default value if no translation is found.
     *
     * @param key          the translation key to resolve
     * @param defaultValue the fallback value to return when no translation is found
     * @param args         optional formatting arguments interpolated into the resolved translation
     * @return the resolved and formatted translation for the specified key, or {@code defaultValue} if not found
     */
    public static @Nullable String translateOrDefault(@NotNull String key, @Nullable String defaultValue, Object... args) {
        String result = lm.translateOrNull(lm.getLocale(), key, args);
        return result != null ? result : defaultValue;
    }

    /**
     * Translates a key for the supplied locale using the {@link LocaleManager}.
     *
     * @param locale the target locale, or {@code null} to use the active locale
     * @param key    the translation key to resolve
     * @param args   optional formatting arguments interpolated into the resolved translation
     * @return the resolved and formatted translation, or the key when no translation is found
     */
    public static @NotNull String translate(@Nullable Locale locale, @NotNull String key, Object... args) {
        return lm.translate(locale != null ? locale : lm.getLocale(), key, args);
    }
}
