package com.moleculepowered.spi;

import com.moleculepowered.api.MoleculeAPI;
import com.moleculepowered.api.console.Console;
import com.moleculepowered.api.exception.ServiceNotFoundException;
import com.moleculepowered.api.locale.LocaleManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.ServiceLoader;

import static com.moleculepowered.api.MoleculeAPI.translate;

/**
 * Manages Molecule services.
 *
 * <p>Developers may register, retrieve, require, remove, and clear services through
 * this manager. Registered services take priority over Molecule's internal fallback
 * services.</p>
 *
 * <p>Fallback services are loaded internally and are not directly exposed for
 * registration or removal. This allows Molecule to continue functioning when no
 * external service implementation is registered.</p>
 */
public final class ServiceManager
{
    private final Map<Class<? extends MoleculeService>, MoleculeService> fallbackServices = new HashMap<>();
    private final Map<Class<? extends MoleculeService>, MoleculeService> services = new HashMap<>();

    /**
     * Creates a new service manager and loads Molecule's internal fallback services.
     */
    public ServiceManager() {
        load(LocaleManager.class);
        load(Console.class);
    }

    /*
    REGISTRY MANAGEMENT
     */

    /**
     * Registers a service implementation.
     *
     * <p>If a service is already registered for the same type, the new service
     * replaces the previous one.</p>
     *
     * @param type    the service contract type
     * @param service the service implementation
     * @param <T>     the service type
     */
    public <T extends MoleculeService> void register(@NotNull Class<T> type, @NotNull T service) {
        Objects.requireNonNull(type, () -> MoleculeAPI.translate("molecule.service.error.null_type"));
        Objects.requireNonNull(service, () -> MoleculeAPI.translate("molecule.service.error.null_service"));
        services.put(type, service);
    }

    /**
     * Removes a registered service implementation.
     *
     * <p>This only removes developer-registered services. If Molecule has an
     * internal fallback for the same service type, future lookups may still
     * resolve successfully.</p>
     *
     * @param type the service contract type
     * @param <T>  the service type
     */
    public <T extends MoleculeService> void remove(@NotNull Class<T> type) {
        Objects.requireNonNull(type, () -> MoleculeAPI.translate("molecule.service.error.null_type"));
        services.remove(type);
    }

    /**
     * Clears all registered service implementations.
     *
     * <p>Internal fallback services remain available.</p>
     */
    public void clear() {
        services.clear();
    }

    /*
    GETTER METHOD(S)
     */

    /**
     * Gets the active service for the requested type.
     *
     * <p>Registered services are checked first. If no registered service exists,
     * Molecule checks its internal fallback services.</p>
     *
     * @param type the service contract type
     * @param <T>  the service type
     * @return the resolved service, or {@code null} if no service exists
     */
    public <T extends MoleculeService> @Nullable T get(@NotNull Class<T> type) {
        Objects.requireNonNull(type, () -> MoleculeAPI.translate("molecule.service.error.null_type"));
        MoleculeService service = services.get(type);

        if (service == null) service = fallbackServices.get(type);
        if (service == null) return null;

        return type.cast(service);
    }

    /**
     * Finds the active service for the requested type.
     *
     * <p>Use this when the service is optional.</p>
     *
     * @param type the service contract type
     * @param <T>  the service type
     * @return an optional containing the resolved service, or empty if none exists
     */
    public <T extends MoleculeService> @NotNull Optional<T> find(@NotNull Class<T> type) {
        Objects.requireNonNull(type, () -> MoleculeAPI.translate("molecule.service.error.null_type"));
        return Optional.ofNullable(get(type));
    }

    /**
     * Requires the active service for the requested type.
     *
     * <p>Use this when the service is required for normal operation.</p>
     *
     * @param type the service contract type
     * @param <T>  the service type
     * @return the resolved service
     * @throws ServiceNotFoundException if no service can be resolved
     */
    public <T extends MoleculeService> @NotNull T require(@NotNull Class<T> type) {
        Objects.requireNonNull(type, () -> MoleculeAPI.translate("molecule.service.error.null_type"));

        T service = get(type);
        if (service == null)
            throw new ServiceNotFoundException(translate("molecule.exception.service.required_not_registered", type.getName()));

        return service;
    }

    /**
     * Returns the number of explicitly registered service implementations.
     *
     * <p>This does not include internal fallback services.</p>
     *
     * @return the number of registered service implementations
     */
    public int size() {
        return services.size();
    }

    /*
    BOOLEAN METHOD(S)
     */

    /**
     * Returns whether a service can be resolved for the requested type.
     *
     * <p>This returns {@code true} if either a registered service or internal
     * fallback service exists.</p>
     *
     * @param type the service contract type
     * @param <T>  the service type
     * @return {@code true} if the service can be resolved
     */
    public <T extends MoleculeService> boolean isRegistered(@NotNull Class<T> type) {
        Objects.requireNonNull(type, () -> MoleculeAPI.translate("molecule.service.error.null_type"));
        return services.containsKey(type) || fallbackServices.containsKey(type);
    }

    /**
     * Returns whether no services have been explicitly registered.
     *
     * <p>This does not consider internal fallback services.</p>
     *
     * @return {@code true} if no services have been registered
     */
    public boolean isEmpty() {
        return services.isEmpty();
    }

    /*
    UTILITY METHOD(S)
     */

    /**
     * Loads an internal fallback service using {@link ServiceLoader}.
     *
     * <p>The provided type should be the actual service contract, such as
     * {@code LocaleManager.class}. The fallback implementation should be registered
     * as a provider for that same contract.</p>
     *
     * @param type the service contract type
     * @param <T>  the service type
     */
    private <T extends MoleculeService> void load(@NotNull Class<T> type) {
        Objects.requireNonNull(type, () -> MoleculeAPI.translate("molecule.service.error.null_type"));
        ServiceLoader<T> loader = ServiceLoader.load(type);

        for (T service : loader) {
            fallbackServices.put(type, service);
            return;
        }

        throw new ServiceNotFoundException(translate("molecule.exception.service.no_fallback", type.getName()));
    }
}