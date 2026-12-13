package com.moleculepowered.api.locale.registry;

import com.moleculepowered.api.MoleculeAPI;
import com.moleculepowered.api.locale.bundle.AbstractBundle;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Registry that tracks every {@link AbstractBundle} known to the locale system.
 *
 * <p>The registry stores bundles in insertion order so that callers iterating
 * over {@link #getBundles()} observe a deterministic, predictable sequence —
 * a property the translation fallback chain relies on to resolve keys from
 * the bundles a developer registered first before falling back to those
 * registered later.</p>
 *
 * @author OMGitzFROST
 * @since 1.0.0
 */
public class BundleRegistry
{
    private final List<AbstractBundle> bundles = new ArrayList<>();
    private final Set<AbstractBundle> locked =
            Collections.newSetFromMap(new IdentityHashMap<>());

    /* ------------------------------------------------------------------
     * REGISTRY MANAGEMENT
     * ------------------------------------------------------------------ */

    /**
     * Registers the supplied bundle with this registry.
     *
     * <p>The bundle is appended to the end of the internal list; subsequent
     * iterations preserve registration order.</p>
     *
     * @param bundle the bundle to register; must not be {@code null}
     */
    public void register(@NotNull AbstractBundle bundle) {
        Objects.requireNonNull(bundle, () -> MoleculeAPI.translate("molecule.bundle.error.null_bundle"));
        bundles.add(bundle);
    }

    /**
     * Registers the supplied bundle and marks it as protected.
     *
     * <p>A protected bundle behaves identically to a normal one during lookups,
     * but any attempt to remove it through {@link #remove(AbstractBundle)} is
     * rejected with an {@link IllegalStateException}. This mechanism is used
     * by the locale manager to seed and guard built-in default bundles that
     * must remain available for the lifetime of the application.</p>
     *
     * @param bundle the bundle to register and lock; must not be {@code null}
     */
    public void registerLocked(@NotNull AbstractBundle bundle) {
        register(bundle);
        locked.add(bundle);
    }

    /**
     * Reports whether the supplied bundle is protected from removal.
     *
     * @param bundle the bundle to inspect; may be {@code null}
     * @return {@code true} when the bundle was registered with
     *         {@link #registerLocked(AbstractBundle)}
     */
    public boolean isLocked(AbstractBundle bundle) {
        return bundle != null && locked.contains(bundle);
    }

    /**
     * Removes the supplied bundle from this registry.
     *
     * <p>If the bundle is not currently registered the call is a no-op. Bundles
     * registered via {@link #registerLocked(AbstractBundle)} cannot be removed
     * and will cause an {@link IllegalStateException} to be thrown.</p>
     *
     * @param bundle the bundle to remove
     * @throws IllegalStateException if {@code bundle} is protected
     */
    public void remove(@NotNull AbstractBundle bundle) {
        Objects.requireNonNull(bundle, () -> MoleculeAPI.translate("molecule.bundle.error.null_bundle"));
        if (locked.contains(bundle)) {
            throw new IllegalStateException(MoleculeAPI.translate(
                    "molecule.bundle.error.locked", bundle.getBundleName()));
        }
        bundles.remove(bundle);
    }

    /* ------------------------------------------------------------------
     * GETTER METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Returns every bundle currently held by this registry.
     *
     * @return an unmodifiable, insertion-ordered view of all registered bundles
     */
    @UnmodifiableView
    public @NotNull List<AbstractBundle> getBundles() {
        return Collections.unmodifiableList(bundles);
    }
}
