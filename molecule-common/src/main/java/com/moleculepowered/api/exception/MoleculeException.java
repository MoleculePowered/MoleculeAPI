package com.moleculepowered.api.exception;

import com.moleculepowered.api.MoleculeAPI;

/**
 * Base unchecked exception thrown by all Molecule API components.
 *
 * <p>{@code MoleculeException} acts as the common superclass for every
 * Molecule-specific runtime failure. Centralising exceptions under a single
 * root makes it straightforward for callers to handle Molecule-related errors
 * with a single {@code catch} block while still allowing more specific
 * subclasses (such as {@link ServiceNotFoundException} or
 * {@link UtilityClassException}) to be thrown for finer-grained handling.</p>
 *
 * <p>The message accepted by the constructors may be a translation key or
 * ordinary text. It is localized when the exception is constructed, and the
 * original message is preserved if no translation is available. The optional
 * {@code args} are interpolated into the translated or original message.</p>
 *
 * @author OMGitzFROST
 * @since 1.0.0
 */
public class MoleculeException extends RuntimeException
{
    /* ------------------------------------------------------------------
     * CONSTRUCTOR(S)
     * ------------------------------------------------------------------ */

    /**
     * Creates a new {@code MoleculeException} with a (future-localized) message
     * key and optional formatting arguments.
     *
     * @param message the translation key (or raw message) describing the failure
     * @param args    optional formatting arguments to be applied when the
     *                message is later localized; may be empty
     * @since 1.0.0
     */
    public MoleculeException(String message, Object... args) {
        super(resolveMessage(message, args));
    }

    /**
     * Creates a new {@code MoleculeException} with a (future-localized) message
     * key and a root cause.
     *
     * @param message the translation key (or raw message) describing the failure
     * @param cause   the underlying throwable that triggered this exception; may
     *                be {@code null} when no cause is available
     * @since 1.0.0
     */
    public MoleculeException(String message, Throwable cause) {
        super(resolveMessage(message), cause);
    }

    private static String resolveMessage(String message, Object... args) {
        if (message == null) return null;
        String translated = MoleculeAPI.translate(message, args);
        if (args == null || args.length == 0 || !message.equals(translated)) return translated;
        try {
            return java.text.MessageFormat.format(message, args);
        } catch (IllegalArgumentException ex) {
            return message;
        }
    }
}
