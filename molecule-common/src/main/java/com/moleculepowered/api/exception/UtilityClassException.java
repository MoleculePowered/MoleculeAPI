package com.moleculepowered.api.exception;

/**
 * Thrown by the private constructor of a utility class to enforce its
 * non-instantiable contract.
 *
 * <p>A utility class is one that exposes only {@code static} members and is
 * never meant to be instantiated. Throwing this exception from its private
 * constructor protects against accidental instantiation via reflection and
 * makes the intent of the constructor explicit to readers.</p>
 *
 * <p>The translation key {@code molecule.exception.utility_class} is used so
 * that the user-facing message can be localised by the locale subsystem.</p>
 *
 * @author OMGitzFROST
 * @since 1.0.0
 */
public class UtilityClassException extends MoleculeException
{
    /* ------------------------------------------------------------------
     * CONSTRUCTOR(S)
     * ------------------------------------------------------------------ */

    /**
     * Creates a new {@code UtilityClassException} for the supplied utility
     * class type.
     *
     * @param clazz the utility class whose constructor was illegally invoked;
     *              currently retained for future message formatting (e.g. to
     *              embed the class name in the localized output)
     * @since 1.0.0
     */
    public UtilityClassException(Class<?> clazz) {
        super("molecule.exception.utility_class", clazz != null ? clazz.getSimpleName() : "unknown");
    }
}
