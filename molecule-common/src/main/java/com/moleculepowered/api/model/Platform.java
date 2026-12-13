package com.moleculepowered.api.model;

import com.moleculepowered.api.MoleculeAPI;
import com.moleculepowered.spi.ServiceManager;
import com.moleculepowered.api.version.Version;
import org.jetbrains.annotations.NotNull;

import java.io.File;

/**
 * Represents the core interface for a platform within the Molecule API.
 * <p>
 * The MoleculePlatform interface defines methods that must be implemented by platform-specific
 * classes. These methods handle initialization, shutdown logic, and provide platform metadata.
 * It is designed to standardize platform behavior when integrating with the Molecule framework.
 *
 * @author OMGitzFROST
 * @since 1.0.0
 */
public interface Platform
{
    /**
     * Lifecycle callback invoked when the underlying host platform enters its
     * enabled state.
     * <p>
     * This method acts as the API-level adapter to the platform’s native enable
     * mechanism. Implementations must place all startup logic here that would normally be
     * executed during the host platform’s enable phase.
     * <p>
     * Typical responsibilities include bootstrapping services, registering
     * components, initializing integrations, and preparing the runtime for
     * operational use. This method is called by the framework and must not be
     * invoked manually.
     *
     * @since 1.0.0
     */
    void onPlatformEnable();

    /**
     * Lifecycle callback invoked when the underlying host platform enters its
     * disabled state.
     * <p>
     * This method serves as the API-level adapter to the platform’s native disable
     * mechanism. Implementations must place all shutdown logic here that would normally be
     * executed during the host platform’s disable phase.
     * <p>
     * Typical responsibilities include releasing resources, stopping services,
     * unregistering components, and performing any required cleanup to ensure
     * a safe and predictable shutdown. This method is called by the framework
     * and must not be invoked manually.
     *
     * @since 1.0.0
     */
    void onPlatformDisable();

    /**
     * Lifecycle callback invoked to reload the underlying host platform.
     * <p>
     * This method is a predefined sequence that first disables the platform by
     * invoking {@code onPlatformDisable()}, and then enables the platform by
     * invoking {@code onPlatformEnable()}. It is intended to provide a
     * streamlined mechanism for reinitializing the platform during runtime,
     * ensuring that both shutdown and startup routines are executed in the
     * correct order.
     * <p>
     * Implementations using this method should avoid manual invocation of
     * {@code onPlatformDisable()} or {@code onPlatformEnable()} when leveraging
     * this default method, as it guarantees a consistent reload behavior.
     */
    default void onPlatformReload() {
        // TODO: DETERMINE WHAT THIS SHOULD BE USED FOR, ARE WE RELOADING THE FULL LIFECYCLE OR RELOADING THINGS LIKE TRANSLATIONS, UPDATER DATA, ETC.
    }

    /*
    MANAGER GETTER(S)
     */

    /**
     * Retrieves the name of this application.
     *
     * @return a non-null string representing the name of the application.
     * @since 1.0.0
     */
    @NotNull String getName();

    /**
     * Retrieves the current version of the platform.
     *
     * @return a non-null {@code Version} object representing the platform's version.
     */
    @NotNull Version getVersion();

    /**
     * Retrieves the directory designated for storing data and configuration files
     * related to the platform or application.
     *
     * @return a non-null {@code File} object representing the data folder.
     */
    @NotNull File getDataFolder();
}
