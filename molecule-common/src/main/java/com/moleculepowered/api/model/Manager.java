package com.moleculepowered.api.model;

/**
 * Represents a general manager interface that provides lifecycle management
 * methods and a way to retrieve an instance of the manager. This interface
 * serves as a blueprint for managing components in a structured system.
 *
 * @author OMGitzFROST
 * @since 1.0.0
 */
public interface Manager
{
    /*
    LIFE-CYCLE METHOD(S)
     */

    /**
     * Invoked when the manager is enabled.
     * This method is intended to perform initialization tasks or to prepare the manager
     * for operation. It is typically called during the startup process or when
     * the manager transitions into an active state.
     *
     * @since 1.0.0
     */
    void onEnable();

    /**
     * Invoked when the manager is disabled.
     * This method is intended to perform cleanup tasks or to ensure that the manager
     * is properly shut down. It is typically called during the shutdown process or when
     * the manager transitions out of an active state.
     *
     * @since 1.0.0
     */
    void onDisable();

    /**
     * Invoked when the manager is reloaded.
     * This method is intended to allow reinitialization or reconfiguration of the manager
     * without requiring a full shutdown and restart. By default, this operation is not
     * supported and will throw an exception.
     * <p>
     * Implementations can override this method to provide specific reload behavior.
     *
     * @throws UnsupportedOperationException if the reload operation is not supported.
     * @since 1.0.0
     */
    default void onReload() {
        //TODO: DETERMINE IF THIS SHOULD THROW EXCEPTION, IF WE SHOULD LEAVE BLANK OR IF WE SHOULD IMPLEMENT A DEFAULT BEHAVIOR
    }
}
