package com.moleculepowered.api.exception;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Thrown when a service requested from the Molecule service layer cannot be
 * located.
 *
 * <p>This exception is raised by the service resolution machinery (see
 * {@code ServiceManager#require(Class)}) whenever a required service has not
 * been registered and no internal fallback implementation is available. It is
 * also used internally to signal that an expected
 * {@link java.util.ServiceLoader} provider is missing at startup.</p>
 *
 * <p>The message accepted by the constructors is a translation key that will
 * be resolved by the locale subsystem when rendered. Optional formatting
 * arguments may be supplied to be interpolated into the localized message.</p>
 *
 * @author OMGitzFROST
 * @since 1.0.0
 */
public class ServiceNotFoundException extends MoleculeException
{
    /* ------------------------------------------------------------------
     * CONSTRUCTOR(S)
     * ------------------------------------------------------------------ */

    /**
     * Constructs a new {@code ServiceNotFoundException} with a (future-localized)
     * message key and optional formatting arguments.
     *
     * @param key  the translation key that identifies the missing-service
     *             message; must not be {@code null}
     * @param args optional arguments to be interpolated into the localized
     *             message; may be empty or {@code null}
     * @since 1.0.0
     */
    public ServiceNotFoundException(@NotNull String key, @Nullable Object... args) {
        super(key, args);
    }

    /**
     * Constructs a new {@code ServiceNotFoundException} with a (future-localized)
     * message key and a root cause.
     *
     * @param key   the translation key that identifies the missing-service
     *              message; must not be {@code null}
     * @param cause the underlying throwable that triggered this exception; may
     *              be {@code null} when no cause is available
     * @since 1.0.0
     */
    public ServiceNotFoundException(@NotNull String key, @Nullable Throwable cause) {
        super(key, cause);
    }
}
