package com.moleculepowered.test;

import com.moleculepowered.api.MoleculeAPI;
import com.moleculepowered.api.exception.MoleculeException;
import com.moleculepowered.api.locale.bundle.AbstractBundle;
import com.moleculepowered.api.locale.parser.AbstractParser;
import com.moleculepowered.internal.locale.DefaultLocaleManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static com.moleculepowered.api.MoleculeAPI.translate;
import static com.moleculepowered.api.MoleculeAPI.translateOrDefault;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestLocaleManager
{
    private DefaultLocaleManager localeManager;

    @BeforeEach
    public void setUp() {
        localeManager = new DefaultLocaleManager();
    }

    @Test
    public void testEnglishTranslations() {
        localeManager.setLocale(Locale.ENGLISH);

        assertEquals("Utility class: Test", localeManager.translate("molecule.exception.utility_class", "Test"));
        assertEquals("Translation bundle cannot be null.", localeManager.translate("molecule.bundle.error.null_bundle"));
        assertEquals("Translation parser cannot be null.", localeManager.translate("molecule.parser.error.null_parser"));
        assertEquals("Locale cannot be null.", localeManager.translate("molecule.locale.error.null_locale"));
        assertEquals("Version components must be non-negative.", localeManager.translate("molecule.version.error.negative_components"));
        assertEquals("Invalid SemVer string: 1.0", localeManager.translate("molecule.version.error.invalid_semver", "1.0"));
    }

    @Test
    public void testSpanishTranslations() {
        localeManager.setLocale(new Locale("es"));

        assertEquals("Clase de utilidad: Test", localeManager.translate("molecule.exception.utility_class", "Test"));
        assertEquals("El paquete de traducción no puede ser nulo.", localeManager.translate("molecule.bundle.error.null_bundle"));
        assertEquals("El analizador de traducción no puede ser nulo.", localeManager.translate("molecule.parser.error.null_parser"));
        assertEquals("La configuración regional no puede ser nula.", localeManager.translate("molecule.locale.error.null_locale"));
        assertEquals("Los componentes de versión deben ser no negativos.", localeManager.translate("molecule.version.error.negative_components"));
        assertEquals("Cadena SemVer no válida: 1.0", localeManager.translate("molecule.version.error.invalid_semver", "1.0"));
    }

    @Test
    public void testObjectValidationChecksHaveTranslatedMessages() {
        localeManager.setLocale(new Locale("es"));

        NullPointerException ex1 = assertThrows(NullPointerException.class, () -> localeManager.addParser(null));
        assertEquals("El analizador de traducción no puede ser nulo.", ex1.getMessage());

        NullPointerException ex2 = assertThrows(NullPointerException.class, () -> localeManager.addBundle(null));
        assertEquals("El paquete de traducción no puede ser nulo.", ex2.getMessage());

        NullPointerException ex3 = assertThrows(NullPointerException.class, () -> localeManager.addParsers((AbstractParser[]) null));
        assertEquals("El analizador de traducción no puede ser nulo.", ex3.getMessage());

        NullPointerException ex4 = assertThrows(NullPointerException.class, () -> localeManager.addBundles((AbstractBundle[]) null));
        assertEquals("El paquete de traducción no puede ser nulo.", ex4.getMessage());
    }

    @Test
    public void testClosestLanguageMatch() {
        // en_UK should match English translations
        assertEquals("Version components must be non-negative.", localeManager.translate(new Locale("en", "GB"), "molecule.version.error.negative_components"));

        // es_MX (Spanish Mexico) should match Spanish translations (es)
        assertEquals("Los componentes de versión deben ser no negativos.", localeManager.translate(new Locale("es", "MX"), "molecule.version.error.negative_components"));
    }

    @Test
    public void testExplicitLocaleTranslationDoesNotChangeConfiguredLocale() {
        localeManager.setLocale(Locale.ENGLISH);
        Locale spanish = new Locale("es");

        assertEquals("Los componentes de versión deben ser no negativos.", localeManager.translate(spanish, "molecule.version.error.negative_components"));
        assertEquals("Cadena SemVer no válida: 1.0", localeManager.translate(spanish, "molecule.version.error.invalid_semver", "1.0"));
        assertEquals("Los componentes de versión deben ser no negativos.", localeManager.translate(spanish, "molecule.version.error.negative_components", (Object[]) null));
        assertEquals("missing.translation.key", localeManager.translate(spanish, "missing.translation.key"));
        assertNull(localeManager.translateOrNull(Locale.ENGLISH, "missing.translation.key"));
        assertEquals(Locale.ENGLISH, localeManager.getLocale());
    }

    @Test
    public void testMoleculeAPIReturnsKeyForMissingExplicitLocaleTranslation() {
        MoleculeAPI.getLocaleManager().setLocale(Locale.ENGLISH);

        assertEquals("Los componentes de versión deben ser no negativos.", translate(new Locale("es"), "molecule.version.error.negative_components"));
        assertEquals("Cadena SemVer no válida: 1.0", translate(new Locale("es"), "molecule.version.error.invalid_semver", "1.0"));
        assertEquals("Version components must be non-negative.", translate((Locale) null, "molecule.version.error.negative_components"));
        assertEquals("missing.translation.key", translate(new Locale("es"), "missing.translation.key"));
        assertEquals("Default fallback", translateOrDefault("missing.translation.key", "Default fallback"));
        assertEquals(Locale.ENGLISH, MoleculeAPI.getLocaleManager().getLocale());
    }

    @Test
    public void testUnsupportedLocaleFallbackToEnglish() {
        // Russian (ru) is unsupported; should cleanly fall back to English
        assertEquals("Version components must be non-negative.", localeManager.translate(new Locale("ru", "RU"), "molecule.version.error.negative_components"));

        // Setting unsupported locale should not throw and should fall back to English
        localeManager.setLocale(new Locale("ru"));
        assertEquals("Version components must be non-negative.", localeManager.translate("molecule.version.error.negative_components"));
    }

    @Test
    public void testIsSupported() {
        assertTrue(localeManager.isSupported(Locale.ENGLISH));
        assertTrue(localeManager.isSupported(new Locale("es")));
        assertTrue(localeManager.isSupported(new Locale("es", "AR")));
        assertTrue(localeManager.isSupported(new Locale("en", "GB")));
        assertFalse(localeManager.isSupported(new Locale("ru")));
        assertFalse(localeManager.isSupported(new Locale("ja")));
    }

    @Test
    public void testMoleculeAPITranslationFacade() {
        MoleculeAPI.getLocaleManager().setLocale(Locale.ENGLISH);
        assertEquals("Version components must be non-negative.", MoleculeAPI.translate("molecule.version.error.negative_components"));
        assertEquals("Utility class: MyClass", translate("molecule.exception.utility_class", "MyClass"));
        assertEquals("Utility class: MyClass", translateOrDefault("molecule.exception.utility_class", "Fallback", "MyClass"));
        assertEquals("plain console message", translate("plain console message"));
        assertEquals("non.existent.key", translate("non.existent.key"));
        assertEquals("Default fallback", translateOrDefault("non.existent.key", "Default fallback"));
        assertNull(translateOrDefault("non.existent.key", null));
    }

    @Test
    public void testMoleculeExceptionKeepsAndFormatsUntranslatedMessages() {
        assertEquals("This is an exception message", new MoleculeException("This is an exception message").getMessage());
        assertEquals("Message for Test", new MoleculeException("Message for {0}", "Test").getMessage());
        assertNull(new MoleculeException(null).getMessage());
    }

    @Test
    public void testMethod() {
        localeManager.setLocale(new Locale("es"));
        System.out.println(MoleculeAPI.translate("molecule.version.error.negative_components"));
    }
}
