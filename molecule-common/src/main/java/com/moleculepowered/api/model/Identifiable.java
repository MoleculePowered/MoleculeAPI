package com.moleculepowered.api.model;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Represents an entity that can be uniquely identified and named.
 * This interface provides methods to retrieve essential identifying
 * information, including a unique identifier, a canonical name, and
 * an optional human-readable display name.
 * <p>
 * Implementing this interface allows an entity to be consistently
 * referenced in various contexts, such as logging, configuration,
 * and user interfaces.
 *
 * @see UUID
 */
public interface Identifiable
{
    /* ------------------------------------------------------------------
     * GETTER METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Retrieves the unique identifier associated with the entity.
     *
     * @return the UUID that uniquely identifies the entity
     * @since 1.0.0
     */
    @NotNull UUID getUniqueId();

    /**
     * Retrieves the canonical, machine-friendly name of the entity.
     *
     * <p>The name is the stable identifier used by code paths that need to
     * refer to the entity in logs, configuration, or persistence — it should
     * not change across renames of the human-facing label.</p>
     *
     * @return the canonical name of the entity; never {@code null}
     * @since 1.0.0
     */
    @NotNull String getName();

    /**
     * Retrieves the human-facing display name of the entity.
     *
     * <p>Unlike {@link #getName()}, this value is intended for presentation to
     * end users and may be {@code null} when no display name has been assigned.</p>
     *
     * @return the display name, or {@code null} if none is set
     * @since 1.0.0
     */
    @Nullable String getDisplayName();
}
