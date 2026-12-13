package com.moleculepowered.api;

import com.moleculepowered.api.console.Console;
import com.moleculepowered.api.locale.LocaleManager;
import com.moleculepowered.api.model.Platform;
import com.moleculepowered.spi.ServiceManager;
import org.jetbrains.annotations.NotNull;

public abstract class MoleculePlatform implements Platform
{
    /**
     * Retrieves the {@link ServiceManager} instance associated with this platform.
     * The service manager is responsible for registering, managing, and accessing
     * services within the platform's lifecycle.
     *
     * @return a non-null {@code ServiceManager} object representing the central
     * manager for the platform's services.
     */
    @NotNull
    public ServiceManager getServiceManager() {
        return MoleculeAPI.getServiceManager();
    }

    /**
     * Retrieves the {@link LocaleManager} instance associated with the platform.
     *
     * This method provides access to the platform's localization subsystem, which
     * is responsible for managing translation keys, parsers, bundles, and locales.
     * The {@link LocaleManager} allows for configuration and retrieval of
     * localization-related resources and operations.
     *
     * @return the {@link LocaleManager} instance for handling localization tasks
     */
    public LocaleManager getLocaleManager() {
        return MoleculeAPI.getLocaleManager();
    }

    /**
     * Retrieves the {@link Console} instance associated with the platform.
     *
     * This method provides access to an abstract console that serves as a medium for
     * sending messages or logging output, with potential support for structured message
     * formatting, pretty printing, and debugging. The returned console implementation
     * may vary based on the underlying platform configuration or requirements.
     *
     * @return the {@link Console} instance associated with the platform
     */
    public Console getConsole() {
        return MoleculeAPI.getConsole();
    }
}
