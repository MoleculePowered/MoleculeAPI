package com.moleculepowered.internal.console;

import com.google.auto.service.AutoService;
import com.moleculepowered.api.console.Console;
import com.moleculepowered.api.console.ConsoleColor;
import com.moleculepowered.api.console.ConsoleStyle;
import com.moleculepowered.api.console.ConsoleTheme;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.ServiceLoader;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

import static com.moleculepowered.api.MoleculeAPI.translate;

/**
 * Represents a default implementation of the {@link Console} interface.
 * This class provides a mechanism for sending messages to the console
 * with optional parameters, logging levels, and structured formatting.
 * Additionally, it assigns a unique identifier to each instance for tracking purposes.
 * <p>
 * This implementation supports the use of a canonical name as a stable identifier
 * and integrates with a logger to handle console message delivery.
 *
 * <p>The class is designed to be instantiated by {@link ServiceLoader}
 * as an internal fallback service, where the default canonical name is "Molecule".</p>
 */
@AutoService(Console.class)
public final class DefaultConsole extends Console
{
    // \033 and \u001B are the same byte (ESC); this pattern strips any ANSI SGR sequence.
    private static final Pattern ANSI_STYLE = Pattern.compile("\u001B\\[[0-9;:]*m");

    /**
     * Well-known {@link ConsoleTheme} keys used by severity helpers. Missing keys fall back to defaults.
     */
    public static final String THEME_INFO = "severity.info";
    public static final String THEME_SUCCESS = "severity.success";
    public static final String THEME_WARN = "severity.warn";
    public static final String THEME_ERROR = "severity.error";
    public static final String THEME_SEVERE = "severity.severe";
    public static final String THEME_DEBUG = "severity.debug";
    private final Logger logger;
    private final UUID uuid;
    private String displayName;
    private boolean debug;
    private boolean colorEnabled;
    private @Nullable ConsoleTheme theme;

    /*
    CONSTRUCTOR(S)
     */

    /**
     * Constructs a new {@code DefaultConsole} with the specified canonical name.
     * The name is used to initialize the base console identity and to obtain the
     * associated logger for this console. A new unique identifier is generated,
     * debug mode is disabled, and colored output is enabled by default.
     *
     * @param name the canonical name of the console; must not be {@code null}
     * @since 1.0.0
     */
    public DefaultConsole(String name) {
        super(name);
        this.logger = Logger.getLogger(name);
        this.uuid = UUID.randomUUID();
        this.debug = false;
        // Default color on only when attached to a real terminal and NO_COLOR is not set (https://no-color.org).
        this.colorEnabled = System.console() != null && System.getenv("NO_COLOR") == null;

        // SET FORMAT HANDLER
        logger.setUseParentHandlers(false);
        logger.addHandler(new DefaultConsoleHandler());
    }

    /**
     * Constructs a new {@code DefaultConsole} with a default canonical name.
     *
     * <p>This no-argument constructor is required so that this class can be
     * instantiated by {@link ServiceLoader} as an internal fallback
     * service.</p>
     */
    public DefaultConsole() {
        this("CONSOLE");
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
    @Override
    public void setDebug(boolean debug) {
        this.debug = debug;
    }

    /**
     * Sets whether ANSI color and style sequences are included in console messages.
     *
     * @param enabled {@code true} to enable colored formatting, {@code false} to disable it
     * @since 1.0.0
     */
    @Override
    public void setColorEnabled(boolean enabled) {
        this.colorEnabled = enabled;
    }

    /**
     * Installs a {@link ConsoleTheme} that overrides the built-in severity colors.
     * Pass {@code null} to restore defaults.
     *
     * @param theme the theme to install, or {@code null} to clear it
     * @since 1.0.0
     */
    @Override
    public void setTheme(@Nullable ConsoleTheme theme) {
        this.theme = theme;
    }

    /**
     * Sets the human-readable display name for this console.
     * <p>
     * The display name is intended to be used in user-facing contexts, and its value
     * may be {@code null} if no display name is explicitly assigned.
     *
     * @param displayName the new display name to set, or {@code null} to clear the display name
     * @since 1.0.0
     */
    @Override
    public void setDisplayName(@Nullable String displayName) {
        this.displayName = displayName;
    }

    /*
    GETTER METHOD(S)
     */

    /**
     * Retrieves the human-readable display name of this console.
     * <p>
     * The display name is intended for presentation in user-facing contexts and
     * may be {@code null} if no display name has been explicitly set.
     *
     * @return the display name, or {@code null} if none is set
     * @since 1.0.0
     */
    @Override
    public @Nullable String getDisplayName() {
        return displayName;
    }

    /**
     * Retrieves the unique identifier associated with this console.
     *
     * @return the unique identifier of this console
     * @since 1.0.0
     */
    @Override
    public @NotNull UUID getUniqueId() {
        return uuid;
    }

    /**
     * Indicates whether debug mode is currently enabled for this console.
     *
     * @return {@code true} if debug mode is enabled, {@code false} otherwise
     * @since 1.0.0
     */
    @Override
    public boolean isDebugEnabled() {
        return debug;
    }

    /**
     * Indicates whether ANSI color and style sequences are enabled for this console.
     *
     * @return {@code true} if color is enabled, {@code false} otherwise
     * @since 1.0.0
     */
    @Override
    public boolean isColorEnabled() {
        return colorEnabled;
    }

    /*
    STANDARD MESSAGING METHOD(S)
     */

    /**
     * Sends a message to the console using the string representation of the specified object
     * as a translation key or ordinary message, with an optional logging level and formatting parameters.
     *
     * @param level the logging level for the message; may be {@code null} if no specific level is required
     * @param obj   the object whose string representation is translated when possible and otherwise sent unchanged; must not be {@code null}
     * @param param optional parameters to format or include additional context in the message; may be {@code null}
     * @since 1.0.0
     */
    @Override
    public void message(@NotNull Level level, @NotNull Object obj, @Nullable Object... param) {
        logger.log(level, wrapper(obj, param));
    }

    /**
     * Sends a message to the console. This method provides a general-purpose mechanism for
     * delivering console messages that are not explicitly tied to a logging level or key.
     *
     * @param obj   the message object to be sent to the console; must not be {@code null}
     * @param param optional parameters to format or include additional context in the message; may be {@code null}
     * @since 1.0.0
     */
    @Override
    public void message(@NotNull Object obj, @Nullable Object... param) {
        logger.log(Level.INFO, wrapper(obj, param));
    }

    /**
     * Sends multiple messages to the console using the specified logging level.
     * Each element in the provided collection is treated as a separate translation key or ordinary message.
     *
     * @param level the logging level to apply to each message; must not be {@code null}
     * @param list  the collection of messages to be sent to the console; must not be {@code null}
     * @since 1.0.0
     */
    @Override
    public void message(@NotNull Level level, @NotNull Collection<?> list) {
        list.forEach(obj -> logger.log(level, wrapper(obj)));
    }

    /**
     * Sends multiple messages to the console in a batch operation.
     * Each element in the provided collection is treated as a separate translation key or ordinary message.
     *
     * @param list the collection of messages to be sent to the console; must not be {@code null}
     * @since 1.0.0
     */
    @Override
    public void message(@NotNull Collection<?> list) {
        list.forEach(obj -> logger.log(Level.INFO, wrapper(obj)));
    }

    /*
    LEVEl-BASED MESSAGING METHOD(S)
     */

    /**
     * Sends a success message to the console. When a {@link ConsoleTheme} is installed,
     * the {@code "severity.success"} style is used; otherwise the built-in bright green color applies.
     *
     * @param key   the translation key to use for the message; must not be {@code null}
     * @param param the parameters to use for formatting the message; may be {@code null}
     * @since 1.0.0
     */
    @Override
    public void success(String key, Object... param) {
        logger.log(Level.INFO, severityWrapper(THEME_SUCCESS, ConsoleColor.GREEN_BOLD_BRIGHT, key, param));
    }

    /**
     * Sends a message to the console using the specified translation key and parameters.
     * The message is formatted using the provided parameters and sent to the console.
     *
     * @param key   the translation key to use for the message; must not be {@code null}
     * @param param the parameters to use for formatting the message; may be {@code null}
     * @since 1.0.0
     */
    @Override
    public void info(String key, Object... param) {
        logger.log(Level.INFO, severityWrapper(THEME_INFO, ConsoleColor.CYAN_BOLD_BRIGHT, key, param));
    }

    /**
     * Sends a warning message to the console using the specified translation key and parameters.
     * The message is formatted using the provided parameters and delivered with warning severity.
     *
     * @param key   the translation key to use for the warning message; must not be {@code null}
     * @param param the parameters to use for formatting the warning message; may be {@code null}
     * @since 1.0.0
     */
    @Override
    public void warn(String key, Object... param) {
        logger.log(Level.WARNING, severityWrapper(THEME_WARN, ConsoleColor.YELLOW_BOLD_BRIGHT, key, param));
    }

    /**
     * Sends an error message to the console using the specified translation key and parameters.
     * The message is formatted using the provided parameters and delivered with error severity.
     *
     * @param key   the translation key to use for the error message; must not be {@code null}
     * @param param the parameters to use for formatting the error message; may be {@code null}
     * @since 1.0.0
     */
    @Override
    public void error(String key, Object... param) {
        logger.log(Level.WARNING, severityWrapper(THEME_ERROR, ConsoleColor.RED_BRIGHT, key, param));
    }

    /**
     * Sends a severe message to the console using the specified translation key and parameters.
     * The message is formatted using the provided parameters and delivered with severe severity.
     *
     * @param key   the translation key to use for the severe message; must not be {@code null}
     * @param param the parameters to use for formatting the severe message; may be {@code null}
     * @since 1.0.0
     */
    @Override
    public void severe(String key, Object... param) {
        logger.log(Level.SEVERE, severityWrapper(THEME_SEVERE, ConsoleColor.RED_BOLD_BRIGHT, key, param));
    }

    /**
     * Sends a debug message to the console. The message is only emitted when
     * debug mode is enabled; otherwise this call is a no-op and the message is
     * neither formatted nor printed.
     *
     * @param key   the translation key or raw message to log; must not be {@code null}
     * @param param the parameters to use for formatting the message; may be {@code null}
     * @since 1.0.0
     */
    @Override
    public void debug(String key, Object... param) {
        if (!isDebugEnabled()) return;
        logger.log(Level.INFO, debugWrapper(key, param));
    }

    /*
    UTILITY METHOD(S)
     */

    /**
     * Builds a formatted log message by prefixing the translated message with the current name
     * and, when debug mode is enabled, a debug marker.
     *
     * @param key   the message key or value to translate
     * @param param optional parameters used for message translation
     * @return the formatted message string
     * @since 1.0.0
     */
    private @NotNull String wrapper(Object key, Object... param) {
        return wrapper(null, String.valueOf(key), param);
    }

    /**
     * Builds a plain (non-severity) line. Translates the message and optionally wraps it in {@code color}.
     */
    private @NotNull String wrapper(ConsoleColor color, String key, Object... param) {
        String message = translate(key, param);
        return "[" + getName() + "] " + applyColor(message, color == null ? null : color.toString());
    }

    /**
     * Builds a severity line, preferring the matching {@link ConsoleTheme} entry when a theme is installed
     * and the style is registered. Falls back to {@code fallback} otherwise.
     */
    private @NotNull String severityWrapper(String themeKey, @NotNull ConsoleColor fallback, String key, Object... param) {
        String message = translate(key, param);
        String opener = fallback.toString();
        if (theme != null) {
            ConsoleStyle style = theme.get(themeKey).orElse(null);
            if (style != null) opener = style.toString();
        }
        return "[" + getName() + "] " + applyColor(message, opener);
    }

    /**
     * Builds a formatted debug message with a dedicated {@code [DEBUG]} marker.
     * Invoked only when debug mode is enabled.
     */
    private @NotNull String debugWrapper(String key, Object... param) {
        String message = translate(key, param);
        String opener = ConsoleColor.MAGENTA_BOLD_BRIGHT.toString();
        if (theme != null) {
            ConsoleStyle style = theme.get(THEME_DEBUG).orElse(null);
            if (style != null) opener = style.toString();
        }
        return "[" + getName() + "] [DEBUG] " + applyColor(message, opener);
    }

    /**
     * Applies the given ANSI opener to {@code message}, restoring the opener after any embedded
     * {@link ConsoleColor#RESET} so nested styles don't bleed into the rest of the line. When
     * color is disabled, any existing ANSI sequences in {@code message} are stripped. When
     * {@code opener} is {@code null}, the message is emitted as-is (color-permitting).
     */
    private @NotNull String applyColor(@NotNull String message, @Nullable String opener) {
        if (!isColorEnabled()) return ANSI_STYLE.matcher(message).replaceAll("");
        if (opener == null) return message;
        return opener + message.replace(ConsoleColor.RESET.toString(), opener) + ConsoleColor.RESET;
    }
}
