package com.moleculepowered.api.console;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ConsoleStyle
{
    private final int red;
    private final int green;
    private final int blue;
    private final boolean bold;
    private final boolean underlined;
    private final boolean italic;
    private final int[] background; // null when no background set; otherwise [r, g, b]

    private ConsoleStyle(int red, int green, int blue, boolean bold, boolean underlined, boolean italic, int[] background) {
        if (red < 0 || red > 255 || green < 0 || green > 255 || blue < 0 || blue > 255)
            throw new IllegalArgumentException("RGB components must be between 0 and 255");
        if (background != null && (background[0] < 0 || background[0] > 255 || background[1] < 0 || background[1] > 255 || background[2] < 0 || background[2] > 255))
            throw new IllegalArgumentException("Background RGB components must be between 0 and 255");
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.bold = bold;
        this.underlined = underlined;
        this.italic = italic;
        this.background = background;
    }

    @Contract(value = "_, _, _ -> new", pure = true)
    public static @NotNull ConsoleStyle rgb(int red, int green, int blue) {
        return new ConsoleStyle(red, green, blue, false, false, false, null);
    }

    @Contract(value = "_ -> new", pure = true)
    public static @NotNull ConsoleStyle of(@NotNull ConsoleColor color) {
        Objects.requireNonNull(color, "color");
        String code = color.toString();
        boolean bold = BOLD_PREFIX.matcher(code).find();

        Matcher trueColor = TRUE_COLOR.matcher(code);
        if (trueColor.find()) {
            int r = Integer.parseInt(trueColor.group(1));
            int g = Integer.parseInt(trueColor.group(2));
            int b = Integer.parseInt(trueColor.group(3));
            return new ConsoleStyle(r, g, b, bold, false, false, null);
        }

        Matcher basic = BASIC_FG.matcher(code);
        if (basic.find()) {
            int key = Integer.parseInt(basic.group(1));
            int[] rgb = key >= 0 && key < BASIC_RGB.length ? BASIC_RGB[key] : null;
            if (rgb != null) return new ConsoleStyle(rgb[0], rgb[1], rgb[2], bold, false, false, null);
        }
        throw new IllegalArgumentException("Color has no extractable foreground RGB components: " + color.name());
    }

    // Anchored to the full ANSI escape so we never mis-capture digits from inside a true-color sequence.
    private static final Pattern TRUE_COLOR = Pattern.compile("\\033\\[(?:[01];)?38;2;(\\d{1,3});(\\d{1,3});(\\d{1,3})m");
    private static final Pattern BASIC_FG = Pattern.compile("\\033\\[[01];?(3[0-7]|9[0-7])m");
    private static final Pattern BOLD_PREFIX = Pattern.compile("\\033\\[1;");
    private static final int[][] BASIC_RGB = new int[98][];

    static {
        // Standard (30–37)
        BASIC_RGB[30] = new int[]{0, 0, 0};
        BASIC_RGB[31] = new int[]{205, 49, 49};
        BASIC_RGB[32] = new int[]{13, 188, 121};
        BASIC_RGB[33] = new int[]{229, 229, 16};
        BASIC_RGB[34] = new int[]{36, 114, 200};
        BASIC_RGB[35] = new int[]{188, 63, 188};
        BASIC_RGB[36] = new int[]{17, 168, 205};
        BASIC_RGB[37] = new int[]{229, 229, 229};
        // Bright (90–97)
        BASIC_RGB[90] = new int[]{102, 102, 102};
        BASIC_RGB[91] = new int[]{241, 76, 76};
        BASIC_RGB[92] = new int[]{35, 209, 139};
        BASIC_RGB[93] = new int[]{245, 245, 67};
        BASIC_RGB[94] = new int[]{59, 142, 234};
        BASIC_RGB[95] = new int[]{214, 112, 214};
        BASIC_RGB[96] = new int[]{41, 184, 219};
        BASIC_RGB[97] = new int[]{255, 255, 255};
    }

    /**
     * Creates a color from a six- or three-digit hex value, with or without the leading {@code #}.
     * Input is case-insensitive; a three-digit shorthand (e.g. {@code "#abc"}) is expanded to six
     * digits by duplicating each nibble (e.g. {@code "#aabbcc"}). Throws {@link IllegalArgumentException}
     * for any other shape.
     */
    public static @NotNull ConsoleStyle hex(String hex) {
        Objects.requireNonNull(hex, "hex");
        String value = hex.startsWith("#") ? hex.substring(1) : hex;
        if (!value.matches("[0-9a-fA-F]{3}|[0-9a-fA-F]{6}"))
            throw new IllegalArgumentException("Expected a 3- or 6-digit hexadecimal color");
        if (value.length() == 3)
            value = "" + value.charAt(0) + value.charAt(0) + value.charAt(1) + value.charAt(1) + value.charAt(2) + value.charAt(2);
        return rgb(Integer.parseInt(value.substring(0, 2), 16), Integer.parseInt(value.substring(2, 4), 16), Integer.parseInt(value.substring(4, 6), 16));
    }

    /**
     * Returns a bold version of this style.
     */
    @Contract(value = " -> new", pure = true)
    public @NotNull ConsoleStyle bold() {
        return new ConsoleStyle(red, green, blue, true, underlined, italic, background);
    }

    /**
     * Returns an underlined version of this style.
     */
    @Contract(value = " -> new", pure = true)
    public @NotNull ConsoleStyle underlined() {
        return new ConsoleStyle(red, green, blue, bold, true, italic, background);
    }

    /**
     * Returns an italic version of this style. Italic rendering is terminal-dependent.
     */
    @Contract(value = " -> new", pure = true)
    public @NotNull ConsoleStyle italic() {
        return new ConsoleStyle(red, green, blue, bold, underlined, true, background);
    }

    /**
     * Returns a copy of this style with the given background color applied, using
     * 24-bit true-color ({@code ESC[48;2;r;g;bm}). Components must be in the range
     * 0–255. Pass {@code 0, 0, 0} for pure black; use {@link #withoutBackground()}
     * to clear.
     */
    @Contract(value = "_, _, _ -> new", pure = true)
    public @NotNull ConsoleStyle background(int red, int green, int blue) {
        return new ConsoleStyle(this.red, this.green, this.blue, bold, underlined, italic, new int[]{red, green, blue});
    }

    /**
     * Returns a copy of this style with the background set to the given style's foreground color.
     */
    @Contract(value = "_ -> new", pure = true)
    public @NotNull ConsoleStyle background(@NotNull ConsoleStyle color) {
        Objects.requireNonNull(color, "color");
        return background(color.red, color.green, color.blue);
    }

    /**
     * Returns a copy of this style with the background set from a {@link ConsoleColor}.
     * Only {@link ConsoleColor.Kind#FOREGROUND} entries are accepted (the enum
     * background variants carry no extractable RGB); for those, call {@link #background(int, int, int)}
     * or chain with {@link #background(ConsoleStyle)}.
     */
    @Contract(value = "_ -> new", pure = true)
    public @NotNull ConsoleStyle background(@NotNull ConsoleColor color) {
        return background(of(color));
    }

    /**
     * Returns a copy of this style with the background color removed.
     */
    @Contract(value = " -> new", pure = true)
    public @NotNull ConsoleStyle withoutBackground() {
        return new ConsoleStyle(red, green, blue, bold, underlined, italic, null);
    }

    /**
     * Styles text and resets terminal formatting afterward.
     */
    public @NotNull String apply(String text) {
        return this + Objects.requireNonNull(text, "text") + ConsoleColor.RESET;
    }

    /**
     * Convenience overload — colors text from this style to the given named color.
     */
    public @NotNull String gradient(String text, @NotNull ConsoleColor end) {
        return gradient(text, of(end));
    }

    /**
     * Colors text from this color to the end color, interpolating by Unicode code point.
     */
    public @NotNull String gradient(String text, ConsoleStyle end) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(end, "end");
        int[] points = text.codePoints().toArray();
        if (points.length == 0) return "";
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < points.length; i++) {
            double fraction = points.length == 1 ? 0 : (double) i / (points.length - 1);
            int r = (int) Math.round(red + (end.red - red) * fraction);
            int g = (int) Math.round(green + (end.green - green) * fraction);
            int b = (int) Math.round(blue + (end.blue - blue) * fraction);
            result.append(new ConsoleStyle(r, g, b, bold, underlined, italic, background)).appendCodePoint(points[i]);
        }
        return result.append(ConsoleColor.RESET).toString();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("\033[");
        if (bold) sb.append("1;");
        if (italic) sb.append("3;");
        if (underlined) sb.append("4;");
        sb.append("38;2;").append(red).append(';').append(green).append(';').append(blue).append('m');
        if (background != null) {
            sb.append("\033[48;2;").append(background[0]).append(';').append(background[1]).append(';').append(background[2]).append('m');
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof ConsoleStyle)) return false;
        ConsoleStyle that = (ConsoleStyle) other;
        return red == that.red && green == that.green && blue == that.blue && bold == that.bold && underlined == that.underlined && italic == that.italic && java.util.Arrays.equals(background, that.background);
    }

    @Override
    public int hashCode() {
        return Objects.hash(red, green, blue, bold, underlined, italic, java.util.Arrays.hashCode(background));
    }
}