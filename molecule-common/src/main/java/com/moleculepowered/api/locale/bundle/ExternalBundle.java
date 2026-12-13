package com.moleculepowered.api.locale.bundle;

import com.moleculepowered.api.MoleculeAPI;
import com.moleculepowered.api.locale.registry.ParserRegistry;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

/**
 * A {@link AbstractBundle} implementation that discovers translation files
 * on the external (host) file system.
 *
 * <p>Unlike {@link InternalBundle}, this bundle does not require ClassGraph;
 * it walks the file system directly using {@link Files#walk(Path, java.nio.file.FileVisitOption...)}.
 * A folder (typically a plugin's data folder) is supplied as the starting
 * point of the recursive search — subfolders are scanned as well.</p>
 *
 * <p>The folder may be supplied as a {@link String}, {@link File}, or
 * {@link Path}; all three overloads normalize the input to an absolute
 * {@link Path} that {@link #load()} will scan on demand.</p>
 */
public class ExternalBundle extends AbstractBundle
{
    private static final Logger LOGGER = Logger.getLogger(ExternalBundle.class.getName());
    private final Path folder;

    /* ------------------------------------------------------------------
     * CONSTRUCTOR(S)
     * ------------------------------------------------------------------ */

    /**
     * Creates a new external bundle scoped to the supplied folder path.
     *
     * @param bundleName the shared file-name prefix used to identify member files
     * @param folder     the folder to scan for translation files
     */
    public ExternalBundle(@NotNull String bundleName, @NotNull String folder) {
        this(bundleName, Paths.get(Objects.requireNonNull(folder, () -> MoleculeAPI.translateOrDefault("molecule.bundle.error.null_folder", "Bundle folder cannot be null."))));
    }

    /**
     * Creates a new external bundle scoped to the supplied folder.
     *
     * @param bundleName the shared file-name prefix used to identify member files
     * @param folder     the folder to scan for translation files
     */
    public ExternalBundle(@NotNull String bundleName, @NotNull File folder) {
        this(bundleName, Objects.requireNonNull(folder, () -> MoleculeAPI.translateOrDefault("molecule.bundle.error.null_folder", "Bundle folder cannot be null.")).toPath());
    }

    /**
     * Creates a new external bundle scoped to the supplied folder.
     *
     * @param bundleName the shared file-name prefix used to identify member files
     * @param folder     the folder to scan for translation files
     */
    public ExternalBundle(@NotNull String bundleName, @NotNull Path folder) {
        super(bundleName);
        this.folder = normalizeFolder(folder);
    }

    /**
     * Creates a new external bundle bound to an explicit {@link ParserRegistry},
     * bypassing the {@link MoleculeAPI} service lookup.
     *
     * @param bundleName     the shared file-name prefix used to identify member files
     * @param folder         the folder to scan for translation files
     * @param parserRegistry the parser registry to consult when resolving parsers
     */
    protected ExternalBundle(@NotNull String bundleName, @NotNull Path folder, @NotNull ParserRegistry parserRegistry) {
        super(bundleName, parserRegistry);
        this.folder = normalizeFolder(folder);
    }

    /* ------------------------------------------------------------------
     * FUNCTIONAL METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Loads (or reloads) this bundle from its underlying folder.
     *
     * <p>Recursively walks {@link #getBundleFolder()} and delegates every regular
     * file to {@link #processFile(String, InputStreamSupplier)}; the base
     * class handles bundle-name filtering, extension matching, and locale
     * extraction.</p>
     */
    @Override
    public void load() {
        reset();

        if (!Files.isDirectory(folder)) {
            LOGGER.log(Level.WARNING, MoleculeAPI.translateOrDefault("molecule.bundle.log.folder_missing", "External bundle folder does not exist: {0}", folder));
            return;
        }

        try (Stream<Path> stream = Files.walk(folder)) {
            stream.filter(Files::isRegularFile).forEach(path -> processFile(path.toString(), () -> Files.newInputStream(path)));
        } catch (IOException ex) {
            LOGGER.log(Level.WARNING, MoleculeAPI.translate("molecule.bundle.log.load_failed", folder.toString()), ex);
        }
    }

    /* ------------------------------------------------------------------
     * GETTER METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * This method returns the folder where all files for this bundle are located.
     *
     * @return the bundles folder path
     */
    public @NotNull Path getBundleFolder() {
        return folder;
    }

    /* ------------------------------------------------------------------
     * UTILITY METHOD(S)
     * ------------------------------------------------------------------ */

    /**
     * Normalizes the specified folder path by resolving it to its absolute form
     * and removing redundant elements such as "." or "..".
     *
     * @param folder the folder path to be normalized; must not be null
     * @return the normalized folder path as an absolute and canonical {@link Path}
     * @throws NullPointerException if the provided folder path is null
     */
    private static @NotNull Path normalizeFolder(@NotNull Path folder) {
        Objects.requireNonNull(folder, () -> MoleculeAPI.translateOrDefault("molecule.bundle.error.null_folder", "Bundle folder cannot be null."));
        return folder.toAbsolutePath().normalize();
    }
}
