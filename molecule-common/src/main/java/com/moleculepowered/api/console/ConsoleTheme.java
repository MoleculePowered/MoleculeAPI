package com.moleculepowered.api.console;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * A reusable collection of named console styles. For example,
 * {@code ConsoleTheme.of(Map.of("accent", ConsoleStyle.hex("#ff8800"))).apply("accent", "Hello")}.
 * Themes style message text explicitly; they do not replace the console's severity colors.
 */
public final class ConsoleTheme
{
    private final Map<String, ConsoleStyle> styles;

    private ConsoleTheme(Map<String, ConsoleStyle> styles) {
        this.styles = Map.copyOf(styles);
    }

    /** Creates a theme from named styles. The supplied map is copied. */
    @Contract("_ -> new")
    public static @NotNull ConsoleTheme of(Map<String, ConsoleStyle> styles) {
        return new ConsoleTheme(Objects.requireNonNull(styles, "styles"));
    }

    /** Returns a copy of this theme with the named style added or replaced. */
    @Contract("_, _ -> new")
    public @NotNull ConsoleTheme with(String name, ConsoleStyle style) {
        Map<String, ConsoleStyle> copy = new LinkedHashMap<>(styles);
        copy.put(Objects.requireNonNull(name, "name"), Objects.requireNonNull(style, "style"));
        return new ConsoleTheme(copy);
    }

    /** Applies a named style, rejecting unknown names. */
    public @NotNull String apply(String name, String text) {
        ConsoleStyle style = styles.get(Objects.requireNonNull(name, "name"));
        if (style == null) throw new IllegalArgumentException("Unknown theme style: " + name);
        return style.apply(text);
    }

    /** Applies a named style, or falls back to the given style when the name is unknown. */
    public @NotNull String applyOrDefault(String name, String text, @NotNull ConsoleStyle fallback) {
        Objects.requireNonNull(fallback, "fallback");
        ConsoleStyle style = styles.get(Objects.requireNonNull(name, "name"));
        return (style == null ? fallback : style).apply(text);
    }

    /** Returns {@code true} when a style is registered under the given name. */
    public boolean has(String name) {
        return styles.containsKey(Objects.requireNonNull(name, "name"));
    }

    /** Returns the style registered under the given name, if any. */
    public @NotNull Optional<ConsoleStyle> get(String name) {
        return Optional.ofNullable(styles.get(Objects.requireNonNull(name, "name")));
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ConsoleTheme)) return false;
        return styles.equals(((ConsoleTheme) other).styles);
    }

    @Override
    public int hashCode() {
        return styles.hashCode();
    }

    /**
     * Returns a theme populating the well-known {@code severity.*} keys
     * ({@code severity.info}, {@code severity.success}, {@code severity.warn},
     * {@code severity.error}, {@code severity.severe}, {@code severity.debug})
     * with styles equivalent to the console's built-in severity colors. Pass
     * this to {@link Console#setTheme(ConsoleTheme)} to re-anchor defaults,
     * or extend via {@link #with(String, ConsoleStyle)} / {@link Builder}.
     */
    @Contract(value = " -> new", pure = true)
    public static @NotNull ConsoleTheme defaultSeverity() {
        return builder()
                .style("severity.info",    ConsoleStyle.of(ConsoleColor.CYAN_BOLD_BRIGHT))
                .style("severity.success", ConsoleStyle.of(ConsoleColor.GREEN_BOLD_BRIGHT))
                .style("severity.warn",    ConsoleStyle.of(ConsoleColor.YELLOW_BOLD_BRIGHT))
                .style("severity.error",   ConsoleStyle.of(ConsoleColor.RED_BRIGHT))
                .style("severity.severe",  ConsoleStyle.of(ConsoleColor.RED_BOLD_BRIGHT))
                .style("severity.debug",   ConsoleStyle.of(ConsoleColor.MAGENTA_BOLD_BRIGHT))
                .build();
    }

    /**
     * Returns a general-purpose dark-terminal preset: severity keys from
     * {@link #defaultSeverity()} plus {@code headline}, {@code accent},
     * {@code muted}, {@code success}, {@code warn}, {@code error}, and
     * {@code danger} tuned for dark backgrounds.
     */
    @Contract(value = " -> new", pure = true)
    public static @NotNull ConsoleTheme dark() {
        return builder()
                .styles(defaultSeverity().styles)
                .style("headline", ConsoleStyle.hex("#00ccff").bold())
                .style("accent",   ConsoleStyle.hex("#ff8800"))
                .style("muted",    ConsoleStyle.rgb(140, 140, 140))
                .style("success",  ConsoleStyle.hex("#00e676").bold())
                .style("warn",     ConsoleStyle.hex("#ffcc00").bold())
                .style("error",    ConsoleStyle.hex("#ff4d4f").bold())
                .style("danger",   ConsoleStyle.hex("#ff0033").bold())
                .build();
    }

    /**
     * Returns a general-purpose light-terminal preset: severity keys from
     * {@link #defaultSeverity()} plus {@code headline}, {@code accent},
     * {@code muted}, {@code success}, {@code warn}, {@code error}, and
     * {@code danger} tuned for light backgrounds.
     */
    @Contract(value = " -> new", pure = true)
    public static @NotNull ConsoleTheme light() {
        return builder()
                .styles(defaultSeverity().styles)
                .style("headline", ConsoleStyle.hex("#005fa3").bold())
                .style("accent",   ConsoleStyle.hex("#c25a00"))
                .style("muted",    ConsoleStyle.rgb(90, 90, 90))
                .style("success",  ConsoleStyle.hex("#007a33").bold())
                .style("warn",     ConsoleStyle.hex("#9a6a00").bold())
                .style("error",    ConsoleStyle.hex("#b00020").bold())
                .style("danger",   ConsoleStyle.hex("#8b0000").bold())
                .build();
    }

    /** Creates a new, empty {@link Builder} for fluently assembling a theme. */
    @Contract(value = " -> new", pure = true)
    public static @NotNull Builder builder() {
        return new Builder();
    }

    /**
     * Fluent builder for {@link ConsoleTheme}. Prefer this over {@link #of(Map)}
     * + {@link #with(String, ConsoleStyle)} chains when assembling larger themes.
     * <p>
     * Example:
     * <pre>{@code
     * ConsoleTheme theme = ConsoleTheme.builder()
     *     .style("accent",   ConsoleStyle.hex("#ff8800"))
     *     .style("headline", ConsoleStyle.hex("#00ccff").bold())
     *     .style("muted",    ConsoleStyle.rgb(120, 120, 120))
     *     .build();
     * }</pre>
     * The builder is not thread-safe; {@link #build()} may be called multiple
     * times and produces independent, immutable themes.
     *
     * @since 1.0.0
     */
    public static final class Builder {
        private final Map<String, ConsoleStyle> styles = new LinkedHashMap<>();

        private Builder() {}

        /** Registers a named style, replacing any previous entry under the same name. */
        @Contract("_, _ -> this")
        public @NotNull Builder style(@NotNull String name, @NotNull ConsoleStyle style) {
            styles.put(Objects.requireNonNull(name, "name"), Objects.requireNonNull(style, "style"));
            return this;
        }

        /** Registers every entry from the given map, replacing existing names on collision. */
        @Contract("_ -> this")
        public @NotNull Builder styles(@NotNull Map<String, ConsoleStyle> entries) {
            Objects.requireNonNull(entries, "entries").forEach(this::style);
            return this;
        }

        /** Removes any style registered under the given name. */
        @Contract("_ -> this")
        public @NotNull Builder remove(@NotNull String name) {
            styles.remove(Objects.requireNonNull(name, "name"));
            return this;
        }

        /** Builds an immutable {@link ConsoleTheme} snapshot of the current entries. */
        @Contract(value = " -> new", pure = true)
        public @NotNull ConsoleTheme build() {
            return new ConsoleTheme(styles);
        }
    }
}