package com.moleculepowered.internal.locale;

import com.moleculepowered.api.locale.bundle.AbstractBundle;
import com.moleculepowered.api.locale.bundle.InternalBundle;
import com.moleculepowered.api.locale.registry.ParserRegistry;
import org.jetbrains.annotations.NotNull;

/**
 * Built-in translation bundle that ships with the Molecule API.
 *
 * <p>{@code DefaultBundle} is the bundle that {@link DefaultLocaleManager}
 * always loads at start-up. It scans the {@code molecule-default/} folder on
 * the classpath for files prefixed with {@code molecule} (e.g.
 * {@code molecule.properties}, {@code molecule_en_US.properties}) and registers
 * the resulting translations as the API's last-resort fallback. This
 * guarantees that every key used by Molecule itself resolves to a sensible
 * value even when an integrator has not supplied a bundle of their own.</p>
 *
 * <p>The bundle cannot be removed from the locale manager: {@link DefaultLocaleManager}
 * tracks it as the protected default and rejects any attempt to deregister it
 * via {@code getBundleRegistry().remove(...)}. Developers who want to override
 * a message simply declare the same key inside one of their own bundles —
 * the lookup order consults user-registered bundles first and only falls back
 * to {@code DefaultBundle} when none of them provide a match. The class is
 * deliberately package-private so it can only be instantiated by
 * {@link DefaultLocaleManager}.</p>
 *
 * @author OMGitzFROST
 * @since 1.0.0
 */
final class DefaultBundle extends InternalBundle
{
    /**
     * Bundle-name prefix used to discover Molecule's built-in translation files.
     */
    static final String BUNDLE_NAME = "molecule";

    /**
     * Classpath folder scanned by ClassGraph for built-in translation files.
     */
    static final String ROOT_PATH = "molecule-default";

    /* ------------------------------------------------------------------
     * CONSTRUCTOR(S)
     * ------------------------------------------------------------------ */

    /**
     * Creates the singleton default bundle using the supplied registry.
     *
     * <p>Visibility is restricted to the enclosing package so only
     * {@link DefaultLocaleManager} can construct one. The registry is passed in
     * explicitly to avoid the bootstrap-time recursion that would otherwise
     * occur if the bundle tried to resolve its parser registry through
     * {@link com.moleculepowered.api.MoleculeAPI} while the locale manager is
     * still being constructed.</p>
     *
     * @param parserRegistry the parser registry the locale manager owns;
     *                       must not be {@code null}
     */
    DefaultBundle(@NotNull ParserRegistry parserRegistry) {
        super(BUNDLE_NAME, ROOT_PATH, parserRegistry);
    }

    /* ------------------------------------------------------------------
     * UTILITY METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Reports whether the supplied bundle is the protected Molecule default.
     *
     * <p>Used by {@link DefaultLocaleManager} to guard against attempts to
     * remove the default bundle from the {@link AbstractBundle} registry.</p>
     *
     * @param bundle the bundle to inspect; may be {@code null}
     * @return {@code true} when {@code bundle} is an instance of {@code DefaultBundle}
     */
    static boolean isDefault(AbstractBundle bundle) {
        return bundle instanceof DefaultBundle;
    }
}
