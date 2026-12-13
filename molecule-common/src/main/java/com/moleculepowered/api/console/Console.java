package com.moleculepowered.api.console;

import com.moleculepowered.api.model.Identifiable;
import com.moleculepowered.spi.MoleculeService;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Represents an abstract console that serves as a medium for sending messages or logging output.
 * A console implementation may provide functionality for structured message formatting,
 * pretty printing, and debugging.
 * <p>
 * The {@code Console} class enforces a common contract for interacting with console-like
 * systems through the {@code sendMessage} methods, while offering flexibility for customization
 * via optional configurations such as debug mode and pretty formatting.
 * <p>
 * Implements the {@link Identifiable} interface to provide unique identity information,
 * such as a canonical name and an optional display name.
 *
 * @since 1.0.0
 * @author OMGitzFROST
 */
public abstract class Console implements MoleculeService, Identifiable
{
    private final String name;

    /*
    CONSTRUCTOR(S)
     */

    /**
     * Constructs a new {@code Console} instance with the specified canonical name.
     * The name serves as the machine-friendly identifier for this console.
     *
     * @param name the canonical name of the console; must not be {@code null}
     *             and intended to be a stable identifier for machine processing
     * @since 1.0.0
     */
    public Console(@NotNull String name) {
        this.name = name;
    }

    /*
    SETTER METHOD(S)
     */

    /**
     * Configures whether debug mode is enabled for this console.
     * When debug mode is enabled, additional diagnostic information may be logged
     * or displayed to help in troubleshooting and development.
     *
     * @param debug {@code true} to enable debug mode, {@code false} to disable it
     * @since 1.0.0
     */
    public abstract void setDebug(boolean debug);

    /**
     * Sets whether console messages use color and styles. Use
     * {@link ConsoleColor#apply(String)} or {@link ConsoleStyle#hex(String)} to
     * style individual parts of a message. Custom colors require a true-color terminal.
     *
     * @param enabled {@code true} to enable colored formatting, {@code false} to disable it
     * @since 1.0.0
     */
    public abstract void setColorEnabled(boolean enabled);

    /**
     * Installs a {@link ConsoleTheme} that drives the colors used by severity helpers
     * such as {@link #info(String, Object...)}, {@link #success(String, Object...)},
     * {@link #warn(String, Object...)}, {@link #error(String, Object...)}, and
     * {@link #severe(String, Object...)}. Implementations look up the well-known keys
     * {@code "severity.info"}, {@code "severity.success"}, {@code "severity.warn"},
     * {@code "severity.error"}, {@code "severity.severe"}, and {@code "severity.debug"};
     * missing keys fall back to the built-in defaults.
     *
     * @param theme the theme to install, or {@code null} to clear the theme and
     *              restore the built-in severity colors
     * @since 1.0.0
     */
    public abstract void setTheme(@Nullable ConsoleTheme theme);

    /**
     * Sets the human-readable display name for this console.
     * <p>
     * The display name is intended to be used in user-facing contexts, and its value
     * may be {@code null} if no display name is explicitly assigned.
     *
     * @param displayName the new display name to set, or {@code null} to clear the display name
     * @since 1.0.0
     */
    public abstract void setDisplayName(@Nullable String displayName);

    /*
    GETTER METHOD(S)
     */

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
    @Override
    public @NotNull String getName() {
        return name;
    }

    /**
     * Retrieves the human-readable display name of this console.
     * <p>
     * The display name is intended for presentation in user-facing contexts and
     * may be {@code null} if no display name has been explicitly set.
     *
     * @return the display name, or {@code null} if none is set
     * @since 1.0.0
     */
    public abstract @Nullable String getDisplayName();

    /**
     * Retrieves the unique identifier associated with this console.
     *
     * @return the unique identifier of this console
     * @since 1.0.0
     */
    public abstract @NotNull UUID getUniqueId();

    /**
     * Indicates whether debug mode is currently enabled for this console.
     *
     * @return {@code true} if debug mode is enabled, {@code false} otherwise
     * @since 1.0.0
     */
    public abstract boolean isDebugEnabled();

    /**
     * Indicates whether color is enabled for this console.
     *
     * @return {@code true} if color is enabled, {@code false} otherwise
     * @since 1.0.0
     */
    public abstract boolean isColorEnabled();

    /*
    STANDARD MESSAGING METHOD(S)
     */

    /**
     * Sends a message to the console using the string representation of the specified object
     * as a translation key or ordinary message, with an optional logging level and formatting parameters.
     *
     * @param level the logging level for the message; may be {@code null} if no specific level is required
     * @param obj the object whose string representation is translated when possible and otherwise sent unchanged; must not be {@code null}
     * @param param optional parameters to format or include additional context in the message; may be {@code null}
     * @since 1.0.0
     */
    public abstract void message(@NotNull Level level, @NotNull Object obj, @Nullable Object... param);

    /**
     * Sends a message to the console. This method provides a general-purpose mechanism for
     * delivering console messages that are not explicitly tied to a logging level or key.
     *
     * @param obj   the message object to be sent to the console; must not be {@code null}
     * @param param optional parameters to format or include additional context in the message; may be {@code null}
     * @since 1.0.0
     */
    public abstract void message(@NotNull Object obj, @Nullable Object... param);

    /**
     * Sends multiple messages to the console using the specified logging level.
     * Each element in the provided collection is treated as a separate translation key or ordinary message.
     *
     * @param level the logging level to apply to each message; must not be {@code null}
     * @param list the collection of messages to be sent to the console; must not be {@code null}
     * @since 1.0.0
     */
    public abstract void message(@NotNull Level level, @NotNull Collection<?> list);

    /**
     * Sends multiple messages to the console in a batch operation.
     * Each element in the provided collection is treated as a separate translation key or ordinary message.
     *
     * @param list the collection of messages to be sent to the console; must not be {@code null}
     * @since 1.0.0
     */
    public abstract void message(@NotNull Collection<?> list);

    /*
    LEVEL-BASED MESSAGING METHOD(S)
     */

    /**
     * Sends a message to the console using the specified translation key and parameters.
     * The message is formatted using the provided parameters and sent to the console.
     *
     * @param key the translation key to use for the message; must not be {@code null}
     * @param param the parameters to use for formatting the message; may be {@code null}
     * @since 1.0.0
     */
    public abstract void success(String key, Object... param);

    /**
     * Sends a message to the console using the specified translation key and parameters.
     * The message is formatted using the provided parameters and sent to the console.
     *
     * @param key the translation key to use for the message; must not be {@code null}
     * @param param the parameters to use for formatting the message; may be {@code null}
     * @since 1.0.0
     */
    public abstract void info(String key, Object... param);

    /**
     * Sends a warning message to the console using the specified translation key and parameters.
     * The message is formatted using the provided parameters and delivered with warning severity.
     *
     * @param key the translation key to use for the warning message; must not be {@code null}
     * @param param the parameters to use for formatting the warning message; may be {@code null}
     * @since 1.0.0
     */
    public abstract void warn(String key, Object... param);

    /**
     * Sends an error message to the console using the specified translation key and parameters.
     * The message is formatted using the provided parameters and delivered with error severity.
     *
     * @param key the translation key to use for the error message; must not be {@code null}
     * @param param the parameters to use for formatting the error message; may be {@code null}
     * @since 1.0.0
     */
    public abstract void error(String key, Object... param);

    /**
     * Sends a severe message to the console using the specified translation key and parameters.
     * The message is formatted using the provided parameters and delivered with severe severity.
     *
     * @param key the translation key to use for the severe message; must not be {@code null}
     * @param param the parameters to use for formatting the severe message; may be {@code null}
     * @since 1.0.0
     */
    public abstract void severe(String key, Object... param);

    /**
     * Sends a debug message to the console using the specified translation key and parameters.
     * <p>
     * Debug messages are only emitted when debug mode is enabled (see
     * {@link #setDebug(boolean)} / {@link #isDebugEnabled()}). When debug mode is
     * disabled, calls to this method are silently ignored — the message is neither
     * formatted nor printed. This makes it safe to leave debug calls in production
     * code without impacting normal output.
     *
     * @param key the translation key or raw message to log; must not be {@code null}
     * @param param the parameters to use for formatting the message; may be {@code null}
     * @since 1.0.0
     */
    public abstract void debug(String key, Object... param);
}
