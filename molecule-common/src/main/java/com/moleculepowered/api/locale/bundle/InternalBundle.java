package com.moleculepowered.api.locale.bundle;

import com.moleculepowered.api.locale.registry.ParserRegistry;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.Resource;
import io.github.classgraph.ResourceList;
import io.github.classgraph.ScanResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A {@link AbstractBundle} implementation that discovers translation files
 * inside the application's internal resources (i.e. the classpath).
 *
 * <p>Discovery is performed by <a href="https://github.com/classgraph/classgraph">ClassGraph</a>,
 * which recursively scans the classpath starting from an optional
 * {@link #InternalBundle(String, String) root path}. When a root path is
 * supplied, the scan is constrained to that package/folder and all of its
 * descendants; otherwise the entire classpath is scanned. In both cases any
 * resource whose simple file name begins with the configured bundle name is
 * a candidate for loading.</p>
 */
public class InternalBundle extends AbstractBundle
{
    private final String rootPath;

    /*
    CONSTRUCTOR(S)
     */

    /**
     * Creates a new internal bundle without a root path. ClassGraph will scan
     * the entire classpath for matching resources.
     *
     * @param bundleName the file-name prefix that identifies bundle members
     */
    public InternalBundle(@NotNull String bundleName) {
        this(bundleName, null);
    }

    /**
     * Creates a new internal bundle scoped to the supplied {@code rootPath}.
     *
     * @param bundleName the file-name prefix that identifies bundle members
     * @param rootPath   an optional classpath folder (e.g. {@code "i18n"} or
     *                   {@code "com/example/lang"}) that ClassGraph will use
     *                   as the starting point for its recursive scan; when
     *                   {@code null} or blank the entire classpath is scanned
     */
    public InternalBundle(@NotNull String bundleName, @Nullable String rootPath) {
        super(bundleName);
        this.rootPath = normalizeRootPath(rootPath);
    }

    /**
     * Creates a new internal bundle bound to an explicit {@link ParserRegistry},
     * bypassing the {@link com.moleculepowered.api.MoleculeAPI} service lookup.
     *
     * <p>Intended for internal bootstrap scenarios — chiefly the locale
     * manager seeding its built-in default bundle before it has been
     * published to {@code MoleculeAPI}. External callers should prefer
     * {@link #InternalBundle(String, String)}.</p>
     *
     * @param bundleName     the file-name prefix that identifies bundle members
     * @param rootPath       an optional classpath folder used as the recursive
     *                       scan starting point; {@code null} or blank scans
     *                       the entire classpath
     * @param parserRegistry the parser registry to consult when resolving
     *                       parsers for discovered files; must not be {@code null}
     */
    protected InternalBundle(@NotNull String bundleName, @Nullable String rootPath, @NotNull ParserRegistry parserRegistry) {
        super(bundleName, parserRegistry);
        this.rootPath = normalizeRootPath(rootPath);
    }

    /*
    FUNCTIONAL METHOD(S)
     */

    /**
     * Loads (or reloads) this bundle from its underlying source.
     *
     * <p>Implementations must discover every candidate file that begins with
     * {@link #getBundleName()} and pass each one to
     * {@link #processFile(String, InputStreamSupplier)}.</p>
     */
    @Override
    public void load() {
        reset();

        ClassGraph graph = new ClassGraph()
                .overrideClassLoaders(getClass().getClassLoader())
                .disableNestedJarScanning()
                .disableModuleScanning();
        if (!rootPath.isEmpty()) {
            graph = graph.acceptPaths(rootPath);
        }

        try (ScanResult scan = graph.scan()) {
            ResourceList resources = scan.getAllResources();
            for (Resource resource : resources) {
                processFile(resource.getPath(), resource::open);
            }
        }
    }

    /*
    GETTER METHOD(S)
     */

    /** @return the configured root path, or an empty string when none was provided */
    public @NotNull String getRootPath() {
        return rootPath;
    }

    /*
    UTILITY METHOD(S)
     */

    /**
     * Normalizes the provided root path by trimming whitespace, replacing backslashes with
     * forward slashes, and removing leading and trailing slashes.
     *
     * @param rootPath the root path to normalize
     * @return the normalized root path
     */
    private static @NotNull String normalizeRootPath(@Nullable String rootPath) {
        if (rootPath == null || rootPath.isBlank()) return "";
        return rootPath.trim().replace('\\', '/').replaceAll("^/+", "").replaceAll("/+$", "");
    }
}
