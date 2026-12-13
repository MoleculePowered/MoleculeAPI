package com.moleculepowered.api.console;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleStyleTest
{
    @Test
    void createsAndValidatesColors() {
        assertEquals("\033[38;2;170;187;204mtext\033[0m", ConsoleStyle.hex("#abc").apply("text"));
        assertEquals("\033[1;38;2;170;187;204mtext\033[0m", ConsoleStyle.hex("AABBCC").bold().apply("text"));
        assertEquals(ConsoleStyle.hex("#010203").toString(), ConsoleStyle.rgb(1, 2, 3).toString());
        assertThrows(IllegalArgumentException.class, () -> ConsoleStyle.hex("#12345g"));
        assertThrows(IllegalArgumentException.class, () -> ConsoleStyle.hex("1234"));
        assertThrows(IllegalArgumentException.class, () -> ConsoleStyle.rgb(-1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> ConsoleStyle.rgb(0, 256, 0));
        assertThrows(NullPointerException.class, () -> ConsoleStyle.hex(null));
    }

    @Test
    void gradientsHandleEndpointsUnicodeAndEmptyText() {
        ConsoleStyle start = ConsoleStyle.rgb(0, 0, 0);
        ConsoleStyle end = ConsoleStyle.rgb(255, 0, 0);
        assertEquals("\033[38;2;0;0;0mA\033[38;2;128;0;0m😀\033[38;2;255;0;0mZ\033[0m", start.gradient("A😀Z", end));
        assertEquals(start.apply("x"), start.gradient("x", end));
        assertEquals("", start.gradient("", end));
        assertEquals("\033[1;38;2;0;0;0mA\033[1;38;2;255;0;0mB\033[0m", start.bold().gradient("AB", end));
    }

    @Test
    void ofConsoleColorHandlesTrueColorStandardBrightAndBold() {
        // true-color entry
        ConsoleStyle dodger = ConsoleStyle.of(ConsoleColor.DODGER_BLUE);
        assertEquals("\033[38;2;30;144;255m", dodger.toString());

        // standard 30–37
        ConsoleStyle red = ConsoleStyle.of(ConsoleColor.RED);
        assertEquals("\033[38;2;205;49;49m", red.toString());

        // bright 90–97
        ConsoleStyle cyanBright = ConsoleStyle.of(ConsoleColor.CYAN_BRIGHT);
        assertEquals("\033[38;2;41;184;219m", cyanBright.toString());

        // bold variant preserves boldness
        ConsoleStyle redBold = ConsoleStyle.of(ConsoleColor.RED_BOLD);
        assertEquals("\033[1;38;2;205;49;49m", redBold.toString());

        // backgrounds / decorations have no extractable foreground
        assertThrows(IllegalArgumentException.class, () -> ConsoleStyle.of(ConsoleColor.BLACK_BACKGROUND));
        assertThrows(NullPointerException.class, () -> ConsoleStyle.of(null));
    }

    @Test
    void consoleColorKindAndNonForegroundConversionsFail() {
        assertEquals(ConsoleColor.Kind.FOREGROUND, ConsoleColor.DODGER_BLUE.kind());
        assertEquals(ConsoleColor.Kind.FOREGROUND, ConsoleColor.RED_BOLD.kind());
        assertEquals(ConsoleColor.Kind.BACKGROUND, ConsoleColor.BLACK_BACKGROUND.kind());
        assertEquals(ConsoleColor.Kind.DECORATION, ConsoleColor.RED_UNDERLINED.kind());
        assertEquals(ConsoleColor.Kind.RESET, ConsoleColor.RESET.kind());

        assertThrows(IllegalArgumentException.class, ConsoleColor.BLACK_BACKGROUND::toStyle);
        assertThrows(IllegalArgumentException.class, ConsoleColor.RED_UNDERLINED::toStyle);
        assertThrows(IllegalArgumentException.class, ConsoleColor.RESET::toStyle);
        assertThrows(IllegalArgumentException.class,
                () -> ConsoleColor.DODGER_BLUE.gradient("hi", ConsoleColor.BLACK_BACKGROUND));
    }

    @Test
    void consoleColorToStyleAndGradientRoundTrip() {
        ConsoleStyle style = ConsoleColor.DODGER_BLUE.toStyle();
        assertEquals(ConsoleStyle.of(ConsoleColor.DODGER_BLUE), style);
        assertEquals(
                ConsoleStyle.of(ConsoleColor.DODGER_BLUE).gradient("hi", ConsoleStyle.of(ConsoleColor.HOT_PINK)),
                ConsoleColor.DODGER_BLUE.gradient("hi", ConsoleColor.HOT_PINK));
    }

    @Test
    void underlinedAndItalicStyleAndEquality() {
        ConsoleStyle s = ConsoleStyle.rgb(10, 20, 30);
        assertEquals("\033[4;38;2;10;20;30m", s.underlined().toString());
        assertEquals("\033[3;38;2;10;20;30m", s.italic().toString());
        assertEquals("\033[1;3;4;38;2;10;20;30m", s.bold().italic().underlined().toString());
        assertEquals(ConsoleStyle.rgb(10, 20, 30).bold(), ConsoleStyle.rgb(10, 20, 30).bold());
        assertEquals(ConsoleStyle.rgb(10, 20, 30).bold().hashCode(), ConsoleStyle.rgb(10, 20, 30).bold().hashCode());
        assertNotEquals(ConsoleStyle.rgb(10, 20, 30), ConsoleStyle.rgb(10, 20, 30).italic());
    }

    @Test
    void backgroundColorAppliedAndChainable() {
        ConsoleStyle base = ConsoleStyle.rgb(10, 20, 30);

        // raw rgb background
        assertEquals("\033[38;2;10;20;30m\033[48;2;5;6;7m", base.background(5, 6, 7).toString());

        // background from another style
        ConsoleStyle bgStyle = ConsoleStyle.rgb(5, 6, 7);
        assertEquals(base.background(5, 6, 7), base.background(bgStyle));

        // background from a ConsoleColor (foreground entry)
        assertEquals(
                base.background(ConsoleStyle.of(ConsoleColor.DODGER_BLUE)),
                base.background(ConsoleColor.DODGER_BLUE));

        // non-foreground ConsoleColor rejected
        assertThrows(IllegalArgumentException.class, () -> base.background(ConsoleColor.BLACK_BACKGROUND));

        // chains with bold/italic/underlined and survives gradient
        String chained = base.bold().italic().underlined().background(5, 6, 7).toString();
        assertEquals("\033[1;3;4;38;2;10;20;30m\033[48;2;5;6;7m", chained);

        // withoutBackground clears it
        assertEquals(base, base.background(5, 6, 7).withoutBackground());

        // equals/hashCode account for background
        assertEquals(base.background(5, 6, 7), base.background(5, 6, 7));
        assertEquals(base.background(5, 6, 7).hashCode(), base.background(5, 6, 7).hashCode());
        assertNotEquals(base, base.background(5, 6, 7));

        // validation
        assertThrows(IllegalArgumentException.class, () -> base.background(-1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> base.background(0, 256, 0));
        assertThrows(NullPointerException.class, () -> base.background((ConsoleStyle) null));
    }

    @Test
    void gradientPreservesBackground() {
        ConsoleStyle start = ConsoleStyle.rgb(0, 0, 0).background(100, 100, 100);
        ConsoleStyle end = ConsoleStyle.rgb(255, 0, 0);
        String g = start.gradient("AB", end);
        assertEquals("\033[38;2;0;0;0m\033[48;2;100;100;100mA\033[38;2;255;0;0m\033[48;2;100;100;100mB\033[0m", g);
    }

    @Test
    void themeHasGetApplyOrDefaultAndEquality() {
        ConsoleStyle accent = ConsoleStyle.hex("#abc");
        ConsoleStyle fallback = ConsoleStyle.rgb(1, 2, 3);
        ConsoleTheme theme = ConsoleTheme.of(Map.of("accent", accent));

        assertTrue(theme.has("accent"));
        assertFalse(theme.has("missing"));
        assertEquals(accent, theme.get("accent").orElseThrow());
        assertTrue(theme.get("missing").isEmpty());
        assertEquals(accent.apply("hi"), theme.applyOrDefault("accent", "hi", fallback));
        assertEquals(fallback.apply("hi"), theme.applyOrDefault("missing", "hi", fallback));
        assertEquals(ConsoleTheme.of(Map.of("accent", accent)), theme);
        assertEquals(ConsoleTheme.of(Map.of("accent", accent)).hashCode(), theme.hashCode());
    }

    @Test
    void themePresetsPopulateExpectedKeys() {
        ConsoleTheme severity = ConsoleTheme.defaultSeverity();
        for (String key : new String[]{
                "severity.info", "severity.success", "severity.warn",
                "severity.error", "severity.severe", "severity.debug"}) {
            assertTrue(severity.has(key), "defaultSeverity missing " + key);
        }
        // Matches the console's built-in fallbacks exactly.
        assertEquals(ConsoleStyle.of(ConsoleColor.CYAN_BOLD_BRIGHT), severity.get("severity.info").orElseThrow());
        assertEquals(ConsoleStyle.of(ConsoleColor.RED_BOLD_BRIGHT), severity.get("severity.severe").orElseThrow());
        assertEquals(ConsoleStyle.of(ConsoleColor.MAGENTA_BOLD_BRIGHT), severity.get("severity.debug").orElseThrow());

        // dark() and light() extend the severity keys with named palette entries.
        for (ConsoleTheme preset : new ConsoleTheme[]{ConsoleTheme.dark(), ConsoleTheme.light()}) {
            assertTrue(preset.has("severity.warn"));
            for (String key : new String[]{"headline", "accent", "muted", "success", "warn", "error", "danger"}) {
                assertTrue(preset.has(key), "preset missing " + key);
            }
        }

        // Presets are independent snapshots.
        assertNotSame(ConsoleTheme.defaultSeverity(), ConsoleTheme.defaultSeverity());
        assertEquals(ConsoleTheme.defaultSeverity(), ConsoleTheme.defaultSeverity());
        assertNotEquals(ConsoleTheme.dark(), ConsoleTheme.light());
    }

    @Test
    void themesAreReusableAndImmutable() {
        Map<String, ConsoleStyle> colors = new HashMap<>();
        colors.put("accent", ConsoleStyle.hex("#abc"));
        ConsoleTheme theme = ConsoleTheme.of(colors);
        colors.clear();
        ConsoleTheme changed = theme.with("accent", ConsoleStyle.rgb(1, 2, 3));
        assertEquals(ConsoleStyle.hex("#abc").apply("hi"), theme.apply("accent", "hi"));
        assertEquals(ConsoleStyle.rgb(1, 2, 3).apply("hi"), changed.apply("accent", "hi"));
        assertThrows(IllegalArgumentException.class, () -> theme.apply("missing", "hi"));
    }
}