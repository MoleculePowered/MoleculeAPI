package com.moleculepowered.api.console;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Named ANSI colors and text attributes for terminal output.
 * <p>
 * This enum bundles two different generations of ANSI sequences:
 * <ul>
 *   <li>The classic <b>16-color palette</b> (foreground, background, bold,
 *       underlined, and bright variants) supported by virtually every terminal.</li>
 *   <li>An <b>extended true-color palette</b> of named colors
 *       (e.g. {@link #DODGER_BLUE}, {@link #CRIMSON}, {@link #EMERALD}) that uses
 *       24-bit ANSI sequences ({@code ESC[38;2;R;G;Bm}). These require a
 *       true-color capable terminal.</li>
 * </ul>
 * Use {@link #apply(String)} to wrap a snippet of text in the color and reset
 * the terminal afterwards. For arbitrary colors beyond this list, or to compose
 * gradients, see {@link ConsoleStyle#hex(String)} and {@link ConsoleStyle#rgb(int, int, int)}.
 * <p>
 * Each entry is tagged with a {@link Kind} ({@link Kind#FOREGROUND},
 * {@link Kind#BACKGROUND}, {@link Kind#DECORATION}, or {@link Kind#RESET}) so
 * callers can distinguish them at runtime. Only {@link Kind#FOREGROUND} entries
 * can be converted to a {@link ConsoleStyle} via {@link #toStyle()} or used as
 * endpoints of {@link #gradient(String, ConsoleColor)}; any other kind throws
 * {@link IllegalArgumentException}.
 *
 * @since 1.0.0
 */
public enum ConsoleColor
{
    //Color end string, color reset
    RESET("\033[0m", Kind.RESET),

    // Regular Colors. Normal color, no bold, background color etc.
    BLACK("\033[0;30m", Kind.FOREGROUND),
    RED("\033[0;31m", Kind.FOREGROUND),
    GREEN("\033[0;32m", Kind.FOREGROUND),
    YELLOW("\033[0;33m", Kind.FOREGROUND),
    BLUE("\033[0;34m", Kind.FOREGROUND),
    MAGENTA("\033[0;35m", Kind.FOREGROUND),
    CYAN("\033[0;36m", Kind.FOREGROUND),
    WHITE("\033[0;37m", Kind.FOREGROUND),

    // Bold
    BLACK_BOLD("\033[1;30m", Kind.FOREGROUND),
    RED_BOLD("\033[1;31m", Kind.FOREGROUND),
    GREEN_BOLD("\033[1;32m", Kind.FOREGROUND),
    YELLOW_BOLD("\033[1;33m", Kind.FOREGROUND),
    BLUE_BOLD("\033[1;34m", Kind.FOREGROUND),
    MAGENTA_BOLD("\033[1;35m", Kind.FOREGROUND),
    CYAN_BOLD("\033[1;36m", Kind.FOREGROUND),
    WHITE_BOLD("\033[1;37m", Kind.FOREGROUND),

    // Underline
    BLACK_UNDERLINED("\033[4;30m", Kind.DECORATION),
    RED_UNDERLINED("\033[4;31m", Kind.DECORATION),
    GREEN_UNDERLINED("\033[4;32m", Kind.DECORATION),
    YELLOW_UNDERLINED("\033[4;33m", Kind.DECORATION),
    BLUE_UNDERLINED("\033[4;34m", Kind.DECORATION),
    MAGENTA_UNDERLINED("\033[4;35m", Kind.DECORATION),
    CYAN_UNDERLINED("\033[4;36m", Kind.DECORATION),
    WHITE_UNDERLINED("\033[4;37m", Kind.DECORATION),

    // Background
    BLACK_BACKGROUND("\033[40m", Kind.BACKGROUND),
    RED_BACKGROUND("\033[41m", Kind.BACKGROUND),
    GREEN_BACKGROUND("\033[42m", Kind.BACKGROUND),
    YELLOW_BACKGROUND("\033[43m", Kind.BACKGROUND),
    BLUE_BACKGROUND("\033[44m", Kind.BACKGROUND),
    MAGENTA_BACKGROUND("\033[45m", Kind.BACKGROUND),
    CYAN_BACKGROUND("\033[46m", Kind.BACKGROUND),
    WHITE_BACKGROUND("\033[47m", Kind.BACKGROUND),

    // High Intensity
    BLACK_BRIGHT("\033[0;90m", Kind.FOREGROUND),
    RED_BRIGHT("\033[0;91m", Kind.FOREGROUND),
    GREEN_BRIGHT("\033[0;92m", Kind.FOREGROUND),
    YELLOW_BRIGHT("\033[0;93m", Kind.FOREGROUND),
    BLUE_BRIGHT("\033[0;94m", Kind.FOREGROUND),
    MAGENTA_BRIGHT("\033[0;95m", Kind.FOREGROUND),
    CYAN_BRIGHT("\033[0;96m", Kind.FOREGROUND),
    WHITE_BRIGHT("\033[0;97m", Kind.FOREGROUND),

    // Bold High Intensity
    BLACK_BOLD_BRIGHT("\033[1;90m", Kind.FOREGROUND),
    RED_BOLD_BRIGHT("\033[1;91m", Kind.FOREGROUND),
    GREEN_BOLD_BRIGHT("\033[1;92m", Kind.FOREGROUND),
    YELLOW_BOLD_BRIGHT("\033[1;93m", Kind.FOREGROUND),
    BLUE_BOLD_BRIGHT("\033[1;94m", Kind.FOREGROUND),
    MAGENTA_BOLD_BRIGHT("\033[1;95m", Kind.FOREGROUND),
    CYAN_BOLD_BRIGHT("\033[1;96m", Kind.FOREGROUND),
    WHITE_BOLD_BRIGHT("\033[1;97m", Kind.FOREGROUND),

    // High Intensity backgrounds
    BLACK_BACKGROUND_BRIGHT("\033[0;100m", Kind.BACKGROUND),
    RED_BACKGROUND_BRIGHT("\033[0;101m", Kind.BACKGROUND),
    GREEN_BACKGROUND_BRIGHT("\033[0;102m", Kind.BACKGROUND),
    YELLOW_BACKGROUND_BRIGHT("\033[0;103m", Kind.BACKGROUND),
    BLUE_BACKGROUND_BRIGHT("\033[0;104m", Kind.BACKGROUND),
    MAGENTA_BACKGROUND_BRIGHT("\033[0;105m", Kind.BACKGROUND),
    CYAN_BACKGROUND_BRIGHT("\033[0;106m", Kind.BACKGROUND),
    WHITE_BACKGROUND_BRIGHT("\033[0;107m", Kind.BACKGROUND),

    // ──────────────────────────────────────────────────────────────────────
    // EXTENDED TRUE-COLOR PALETTE
    // ──────────────────────────────────────────────────────────────────────
    // A large library of named colors for general use, grouped by family
    // (Blues, Greens, Reds/Pinks, Oranges/Yellows/Golds, Purples/Violets,
    // Browns, Grays, Cyans/Teals, and Vibrant/neon accents). All entries
    // below are 24-bit ("true color") ANSI foreground sequences
    // (ESC[38;2;R;G;Bm) and render in most modern terminals. For arbitrary
    // colors beyond this list, see ConsoleStyle.hex(...) and ConsoleStyle.rgb(...).

    /**
     * Start of the extended true-color palette — "Blues" family.
     * See the class-level Javadoc for the full list of families and guidance
     * on choosing between the legacy 16-color entries and the true-color palette.
     * For arbitrary colors beyond this list, use {@link ConsoleStyle#hex(String)}
     * or {@link ConsoleStyle#rgb(int, int, int)}.
     */
    DODGER_BLUE("\033[38;2;30;144;255m"),
    ROYAL_BLUE("\033[38;2;65;105;225m"),
    STEEL_BLUE("\033[38;2;70;130;180m"),
    SKY_BLUE("\033[38;2;135;206;235m"),
    DEEP_SKY_BLUE("\033[38;2;0;191;255m"),
    LIGHT_SKY_BLUE("\033[38;2;135;206;250m"),
    CORNFLOWER_BLUE("\033[38;2;100;149;237m"),
    MIDNIGHT_BLUE("\033[38;2;25;25;112m"),
    NAVY_BLUE("\033[38;2;0;0;128m"),
    POWDER_BLUE("\033[38;2;176;224;230m"),
    SLATE_BLUE("\033[38;2;106;90;205m"),
    CADET_BLUE("\033[38;2;95;158;160m"),
    ELECTRIC_BLUE("\033[38;2;125;249;255m"),
    AZURE("\033[38;2;0;127;255m"),
    COBALT("\033[38;2;0;71;171m"),
    DENIM("\033[38;2;21;96;189m"),
    PERIWINKLE("\033[38;2;204;204;255m"),

    // Greens
    FOREST_GREEN("\033[38;2;34;139;34m"),
    SEA_GREEN("\033[38;2;46;139;87m"),
    MEDIUM_SEA_GREEN("\033[38;2;60;179;113m"),
    LIME_GREEN("\033[38;2;50;205;50m"),
    LIME("\033[38;2;0;255;0m"),
    SPRING_GREEN("\033[38;2;0;255;127m"),
    MINT("\033[38;2;189;252;201m"),
    MINT_GREEN("\033[38;2;152;255;152m"),
    OLIVE("\033[38;2;128;128;0m"),
    OLIVE_DRAB("\033[38;2;107;142;35m"),
    DARK_OLIVE_GREEN("\033[38;2;85;107;47m"),
    EMERALD("\033[38;2;80;200;120m"),
    JADE("\033[38;2;0;168;107m"),
    CHARTREUSE("\033[38;2;127;255;0m"),
    PISTACHIO("\033[38;2;147;197;114m"),
    SAGE("\033[38;2;188;184;138m"),
    MOSS_GREEN("\033[38;2;138;154;91m"),
    HUNTER_GREEN("\033[38;2;53;94;59m"),
    NEON_GREEN("\033[38;2;57;255;20m"),
    TURQUOISE("\033[38;2;64;224;208m"),
    AQUAMARINE("\033[38;2;127;255;212m"),

    // Reds / Pinks
    CRIMSON("\033[38;2;220;20;60m"),
    SCARLET("\033[38;2;255;36;0m"),
    FIREBRICK("\033[38;2;178;34;34m"),
    MAROON("\033[38;2;128;0;0m"),
    DARK_RED("\033[38;2;139;0;0m"),
    INDIAN_RED("\033[38;2;205;92;92m"),
    TOMATO("\033[38;2;255;99;71m"),
    CORAL("\033[38;2;255;127;80m"),
    SALMON("\033[38;2;250;128;114m"),
    LIGHT_SALMON("\033[38;2;255;160;122m"),
    RUBY("\033[38;2;224;17;95m"),
    CARDINAL("\033[38;2;196;30;58m"),
    ROSE("\033[38;2;255;0;127m"),
    HOT_PINK("\033[38;2;255;105;180m"),
    DEEP_PINK("\033[38;2;255;20;147m"),
    PINK("\033[38;2;255;192;203m"),
    LIGHT_PINK("\033[38;2;255;182;193m"),
    FUCHSIA("\033[38;2;255;0;255m"),

    // Oranges / Yellows / Golds
    ORANGE("\033[38;2;255;165;0m"),
    DARK_ORANGE("\033[38;2;255;140;0m"),
    PUMPKIN("\033[38;2;255;117;24m"),
    TANGERINE("\033[38;2;242;133;0m"),
    PEACH("\033[38;2;255;218;185m"),
    APRICOT("\033[38;2;251;206;177m"),
    AMBER("\033[38;2;255;191;0m"),
    GOLD("\033[38;2;255;215;0m"),
    GOLDENROD("\033[38;2;218;165;32m"),
    DARK_GOLDENROD("\033[38;2;184;134;11m"),
    MUSTARD("\033[38;2;255;219;88m"),
    LEMON("\033[38;2;255;247;0m"),
    LEMON_CHIFFON("\033[38;2;255;250;205m"),
    KHAKI("\033[38;2;240;230;140m"),
    SAND("\033[38;2;194;178;128m"),
    WHEAT("\033[38;2;245;222;179m"),
    CREAM("\033[38;2;255;253;208m"),
    IVORY("\033[38;2;255;255;240m"),

    // Purples / Violets
    PURPLE("\033[38;2;128;0;128m"),
    DARK_PURPLE("\033[38;2;48;25;52m"),
    INDIGO("\033[38;2;75;0;130m"),
    VIOLET("\033[38;2;238;130;238m"),
    DARK_VIOLET("\033[38;2;148;0;211m"),
    BLUE_VIOLET("\033[38;2;138;43;226m"),
    MEDIUM_PURPLE("\033[38;2;147;112;219m"),
    ORCHID("\033[38;2;218;112;214m"),
    PLUM("\033[38;2;221;160;221m"),
    LAVENDER("\033[38;2;230;230;250m"),
    MAUVE("\033[38;2;224;176;255m"),
    AMETHYST("\033[38;2;153;102;204m"),
    LILAC("\033[38;2;200;162;200m"),
    EGGPLANT("\033[38;2;97;64;81m"),

    // Browns / Earth tones
    BROWN("\033[38;2;165;42;42m"),
    SADDLE_BROWN("\033[38;2;139;69;19m"),
    CHOCOLATE("\033[38;2;210;105;30m"),
    SIENNA("\033[38;2;160;82;45m"),
    TAN("\033[38;2;210;180;140m"),
    BEIGE("\033[38;2;245;245;220m"),
    COFFEE("\033[38;2;111;78;55m"),
    ESPRESSO("\033[38;2;75;54;33m"),
    MOCHA("\033[38;2;190;164;147m"),
    CARAMEL("\033[38;2;175;114;56m"),
    RUST("\033[38;2;183;65;14m"),
    BURGUNDY("\033[38;2;128;0;32m"),
    MAHOGANY("\033[38;2;192;64;0m"),
    TERRACOTTA("\033[38;2;226;114;91m"),

    // Grays / Neutrals
    SLATE_GRAY("\033[38;2;112;128;144m"),
    DIM_GRAY("\033[38;2;105;105;105m"),
    LIGHT_GRAY("\033[38;2;211;211;211m"),
    SILVER("\033[38;2;192;192;192m"),
    GAINSBORO("\033[38;2;220;220;220m"),
    CHARCOAL("\033[38;2;54;69;79m"),
    ONYX("\033[38;2;53;56;57m"),
    GUNMETAL("\033[38;2;42;52;57m"),
    PLATINUM("\033[38;2;229;228;226m"),
    SNOW("\033[38;2;255;250;250m"),

    // Cyans / Aquas
    AQUA("\033[38;2;0;255;255m"),
    LIGHT_CYAN("\033[38;2;224;255;255m"),
    DARK_CYAN("\033[38;2;0;139;139m"),
    TEAL("\033[38;2;0;128;128m"),
    DARK_TURQUOISE("\033[38;2;0;206;209m"),
    MEDIUM_TURQUOISE("\033[38;2;72;209;204m"),
    PALE_TURQUOISE("\033[38;2;175;238;238m"),

    // Vibrant / neon / brand-ish accents
    NEON_PINK("\033[38;2;255;16;240m"),
    NEON_YELLOW("\033[38;2;255;240;31m"),
    NEON_ORANGE("\033[38;2;255;95;31m"),
    NEON_BLUE("\033[38;2;77;77;255m"),
    NEON_PURPLE("\033[38;2;188;19;254m"),
    HOT_MAGENTA("\033[38;2;255;29;206m"),
    ELECTRIC_LIME("\033[38;2;204;255;0m"),
    SUNSET_ORANGE("\033[38;2;253;94;83m"),
    OCEAN_BLUE("\033[38;2;0;119;190m"),
    SEAFOAM("\033[38;2;159;226;191m");

    private final String code;
    private final Kind kind;

    ConsoleColor(String code) {
        this(code, Kind.FOREGROUND);
    }

    ConsoleColor(String code, Kind kind) {
        this.code = code;
        this.kind = kind;
    }

    /**
     * Classification of a {@link ConsoleColor} entry. Determines which operations
     * are valid for the entry (e.g. only {@link #FOREGROUND} entries can be
     * converted to a {@link ConsoleStyle}).
     *
     * @since 1.0.0
     */
    public enum Kind {
        /** A foreground color (standard, bright, bold, or 24-bit true-color). Can be converted to {@link ConsoleStyle}. */
        FOREGROUND,
        /** A background color. Cannot be converted to {@link ConsoleStyle}. */
        BACKGROUND,
        /** A text decoration such as underline. Cannot be converted to {@link ConsoleStyle}. */
        DECORATION,
        /** The terminal-reset sequence ({@link ConsoleColor#RESET}). Not a renderable color. */
        RESET
    }

    /**
     * Returns the {@link Kind} of this color, indicating how it may be used.
     * Only {@link Kind#FOREGROUND} entries can be converted via {@link #toStyle()}.
     */
    @Contract(pure = true)
    public @NotNull Kind kind() {
        return kind;
    }

    /**
     * Wraps text in this ANSI style and resets the terminal afterward.
     * For example, {@code ConsoleColor.RED.apply("Error")} colors just that text.
     * A console with color disabled removes these styles when it logs the message.
     *
     * @param text the text to style
     * @return the styled text
     */
    @Contract(pure = true)
    public @NotNull String apply(String text) {
        return code + Objects.requireNonNull(text, "text") + RESET;
    }

    /**
     * Converts this color to a {@link ConsoleStyle} so it can be composed with
     * true-color operations such as {@link ConsoleStyle#gradient(String, ConsoleStyle)}.
     * For example, {@code ConsoleColor.DODGER_BLUE.toStyle().bold()}.
     *
     * @throws IllegalArgumentException if this entry is not a {@link Kind#FOREGROUND}
     *                                  (backgrounds, decorations, and {@link #RESET} have no foreground RGB)
     */
    @Contract(value = " -> new", pure = true)
    public @NotNull ConsoleStyle toStyle() {
        requireForeground(this);
        return ConsoleStyle.of(this);
    }

    /**
     * Builds a gradient from this color to the given color across the supplied text.
     * For example, {@code ConsoleColor.DODGER_BLUE.gradient("Hello", ConsoleColor.HOT_PINK)}.
     *
     * @throws IllegalArgumentException if either endpoint is not a {@link Kind#FOREGROUND}
     */
    @Contract(pure = true)
    public @NotNull String gradient(String text, @NotNull ConsoleColor end) {
        requireForeground(this);
        requireForeground(end);
        return ConsoleStyle.of(this).gradient(text, ConsoleStyle.of(end));
    }

    private static void requireForeground(@NotNull ConsoleColor color) {
        if (color.kind != Kind.FOREGROUND) {
            throw new IllegalArgumentException(
                    "ConsoleColor." + color.name() + " is a " + color.kind
                            + " and has no foreground RGB; only FOREGROUND entries can be converted to a ConsoleStyle."
                            + " Use ConsoleStyle.hex(...) / ConsoleStyle.rgb(...) for arbitrary colors.");
        }
    }

    @Override
    public String toString() {
        return code;
    }
}
