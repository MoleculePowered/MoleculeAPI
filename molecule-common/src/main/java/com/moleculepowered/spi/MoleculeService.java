package com.moleculepowered.spi;

/**
 * Marker interface for every service managed by the Molecule API.
 *
 * <p>{@code MoleculeService} carries no methods; its sole purpose is to act as
 * a compile-time tag that constrains what may be registered with, or retrieved
 * from, {@code ServiceManager}. By forcing service contracts to extend this
 * interface, the framework guarantees that only deliberately exposed services
 * participate in service-locator lookups, preventing accidental use of
 * unrelated types as service keys.</p>
 *
 * <p>Implementations are typically abstract service contracts (such as
 * {@code LocaleManager} or {@code AbstractUpdater}) whose concrete
 * implementations are provided through {@link java.util.ServiceLoader} or
 * explicit registration.</p>
 *
 * @author OMGitzFROST
 * @since 1.0.0
 */
public interface MoleculeService
{
}
