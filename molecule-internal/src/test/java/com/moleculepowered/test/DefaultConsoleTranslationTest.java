package com.moleculepowered.test;

import com.moleculepowered.api.MoleculeAPI;
import com.moleculepowered.api.console.ConsoleColor;
import com.moleculepowered.api.console.ConsoleStyle;
import com.moleculepowered.api.console.ConsoleTheme;
import com.moleculepowered.internal.console.DefaultConsole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DefaultConsoleTranslationTest
{
    private final List<LogRecord> records = new ArrayList<>();
    private Logger logger;
    private Handler handler;
    private DefaultConsole console;

    @BeforeEach
    public void setUp() {
        MoleculeAPI.getLocaleManager().setLocale(Locale.ENGLISH);
        records.clear();
        logger = Logger.getLogger("DefaultConsoleTranslationTest-" + UUID.randomUUID());
        logger.setUseParentHandlers(false);
        logger.setLevel(Level.ALL);
        handler = new Handler() {
            @Override
            public void publish(LogRecord record) {
                records.add(record);
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        };
        handler.setLevel(Level.ALL);
        logger.addHandler(handler);
        console = new DefaultConsole(logger.getName());
        // Default now depends on TTY/NO_COLOR; force color on for deterministic assertions.
        console.setColorEnabled(true);
    }

    @AfterEach
    public void tearDown() {
        logger.removeHandler(handler);
    }

    @Test
    public void colorsSeverityMessagesAndResetsStyles() {
        console.info("info");
        console.success("success");
        console.warn("warning");
        console.error("error");
        console.severe("severe");

        assertEquals(5, records.size());
        assertEquals("[" + logger.getName() + "] " + ConsoleColor.CYAN_BOLD_BRIGHT + "info" + ConsoleColor.RESET, records.get(0).getMessage());
        assertEquals("[" + logger.getName() + "] " + ConsoleColor.GREEN_BOLD_BRIGHT + "success" + ConsoleColor.RESET, records.get(1).getMessage());
        assertEquals("[" + logger.getName() + "] " + ConsoleColor.YELLOW_BOLD_BRIGHT + "warning" + ConsoleColor.RESET, records.get(2).getMessage());
        assertEquals("[" + logger.getName() + "] " + ConsoleColor.RED_BRIGHT + "error" + ConsoleColor.RESET, records.get(3).getMessage());
        assertEquals("[" + logger.getName() + "] " + ConsoleColor.RED_BOLD_BRIGHT + "severe" + ConsoleColor.RESET, records.get(4).getMessage());
        assertEquals(Level.INFO, records.get(0).getLevel());
        assertEquals(Level.WARNING, records.get(2).getLevel());
        assertEquals(Level.WARNING, records.get(3).getLevel());
        assertEquals(Level.SEVERE, records.get(4).getLevel());
    }

    @Test
    public void disablesAnsiStylesInMessagesAndParameters() {
        console.setColorEnabled(false);
        console.success(ConsoleColor.RED.apply("colored"));
        console.warn("molecule.exception.utility_class", ConsoleColor.BLUE.apply("Example"));
        console.message(List.of(ConsoleColor.GREEN.apply("entry")));

        assertEquals(3, records.size());
        assertEquals("[" + logger.getName() + "] colored", records.get(0).getMessage());
        assertEquals("[" + logger.getName() + "] Utility class: Example", records.get(1).getMessage());
        assertEquals("[" + logger.getName() + "] entry", records.get(2).getMessage());
    }

    @Test
    public void supportsCustomColorsAndRestoresSeverityStyle() {
        console.message("before " + ConsoleColor.BLUE.apply("custom") + " after");
        console.success("before " + ConsoleColor.BLUE.apply("custom") + " after");
        console.setColorEnabled(false);
        console.message("rgb \u001B[38;2;1;2;3mcolor\u001B[0m");
        console.setColorEnabled(true);
        console.info("again");

        assertEquals("[" + logger.getName() + "] before " + ConsoleColor.BLUE + "custom" + ConsoleColor.RESET + " after", records.get(0).getMessage());
        assertEquals("[" + logger.getName() + "] " + ConsoleColor.GREEN_BOLD_BRIGHT + "before " + ConsoleColor.BLUE + "custom" + ConsoleColor.GREEN_BOLD_BRIGHT + " after" + ConsoleColor.RESET, records.get(1).getMessage());
        assertEquals("[" + logger.getName() + "] rgb color", records.get(2).getMessage());
        assertEquals("[" + logger.getName() + "] " + ConsoleColor.CYAN_BOLD_BRIGHT + "again" + ConsoleColor.RESET, records.get(3).getMessage());
    }

    @Test
    public void customTrueColorWorksWithSeverityAndPlainText() {
        String styled = ConsoleStyle.hex("#f80").gradient("Hi", ConsoleStyle.rgb(0, 0, 255));
        console.success("before " + styled + " after");
        console.setColorEnabled(false);
        console.success("before " + styled + " after");

        assertEquals("[" + logger.getName() + "] " + ConsoleColor.GREEN_BOLD_BRIGHT + "before "
                + styled.replace(ConsoleColor.RESET.toString(), ConsoleColor.GREEN_BOLD_BRIGHT.toString())
                + " after" + ConsoleColor.RESET, records.get(0).getMessage());
        assertEquals("[" + logger.getName() + "] before Hi after", records.get(1).getMessage());
    }

    @Test
    public void formatsObjectMessagesWithoutRecursing() {
        console.setColorEnabled(false);
        Object value = new StringBuilder("ordinary object message");
        console.message(Level.WARNING, value);
        console.message(List.of("first", "second"));

        assertEquals(3, records.size());
        assertEquals("[" + logger.getName() + "] ordinary object message", records.get(0).getMessage());
        assertEquals(Level.WARNING, records.get(0).getLevel());
        assertEquals("[" + logger.getName() + "] first", records.get(1).getMessage());
        assertEquals("[" + logger.getName() + "] second", records.get(2).getMessage());
    }

    @Test
    public void translatesMessagesAndKeepsUntranslatedText() {
        console.message(Level.WARNING, "molecule.exception.utility_class", "ConsoleTest");
        console.message(Level.INFO, "This is a console message");

        assertEquals(2, records.size());
        assertEquals("[" + logger.getName() + "] Utility class: ConsoleTest", records.get(0).getMessage());
        assertEquals(Level.WARNING, records.get(0).getLevel());
        assertEquals("[" + logger.getName() + "] This is a console message", records.get(1).getMessage());
        assertEquals(Level.INFO, records.get(1).getLevel());
    }

    @Test
    public void themeOverridesSeverityColorsAndFallsBackForMissingKeys() {
        ConsoleStyle warnStyle = ConsoleStyle.hex("#ff8800");
        ConsoleTheme theme = ConsoleTheme.of(java.util.Map.of(
                DefaultConsole.THEME_WARN, warnStyle));
        console.setTheme(theme);
        console.setColorEnabled(true);

        console.warn("warn-themed");
        // success has no theme entry — should fall back to the default severity color
        console.success("success-default");

        assertEquals("[" + logger.getName() + "] " + warnStyle + "warn-themed" + ConsoleColor.RESET,
                records.get(0).getMessage());
        assertEquals("[" + logger.getName() + "] " + ConsoleColor.GREEN_BOLD_BRIGHT + "success-default" + ConsoleColor.RESET,
                records.get(1).getMessage());

        // Clearing the theme restores defaults for all helpers.
        console.setTheme(null);
        console.warn("warn-default");
        assertEquals("[" + logger.getName() + "] " + ConsoleColor.YELLOW_BOLD_BRIGHT + "warn-default" + ConsoleColor.RESET,
                records.get(2).getMessage());
    }

    @Test
    public void debugIsSilentWhenDisabledAndPrintsWhenEnabled() {
        console.setColorEnabled(false);
        console.setDebug(false);
        console.debug("hidden");
        assertEquals(0, records.size());

        console.setDebug(true);
        console.debug("shown");
        assertEquals(1, records.size());
        assertEquals("[" + logger.getName() + "] [DEBUG] shown", records.get(0).getMessage());
    }

    @Test
    public void translatesObjectsAndEachCollectionEntry() {
        console.message(Level.SEVERE, (Object) "molecule.exception.utility_class", "ObjectTest");
        console.message(Level.INFO, (Object) "ordinary object message");
        console.message(Level.WARNING, List.of("molecule.version.error.negative_components", "Scheduled announcement"));

        assertEquals(4, records.size());
        assertEquals("[" + logger.getName() + "] Utility class: ObjectTest", records.get(0).getMessage());
        assertEquals(Level.SEVERE, records.get(0).getLevel());
        assertEquals("[" + logger.getName() + "] ordinary object message", records.get(1).getMessage());
        assertEquals("[" + logger.getName() + "] Version components must be non-negative.", records.get(2).getMessage());
        assertEquals("[" + logger.getName() + "] Scheduled announcement", records.get(3).getMessage());
        assertEquals(Level.WARNING, records.get(2).getLevel());
        assertEquals(Level.WARNING, records.get(3).getLevel());
    }
}
