package com.wicketschool.web.base;

import org.apache.wicket.markup.head.CssHeaderItem;
import org.apache.wicket.markup.head.HeaderItem;
import org.apache.wicket.markup.head.JavaScriptHeaderItem;
import org.apache.wicket.request.resource.CssResourceReference;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * CSS and JavaScript every page needs.
 * <p>
 * Bootstrap and Bootstrap Icons come from WebJars: jars that contain the files under
 * {@code META-INF/resources/webjars/...}. Servlet containers serve that folder of every jar in
 * {@code WEB-INF/lib} as static content, so the files are available at {@code /webjars/...}.
 * <p>
 * Contributing them as {@link HeaderItem}s (instead of writing &lt;link&gt; tags by hand) lets
 * Wicket de-duplicate them and add the Content-Security-Policy nonce.
 */
public final class FrontendResources {

    private static final Properties VERSIONS = loadVersions();

    private static final CssResourceReference SCHOOL_CSS = new CssResourceReference(FrontendResources.class, "school.css");

    private FrontendResources() {
    }

    public static HeaderItem bootstrapCss() {
        return CssHeaderItem.forUrl(webjar("bootstrap", "css/bootstrap.min.css"));
    }

    public static HeaderItem bootstrapIconsCss() {
        return CssHeaderItem.forUrl(webjar("bootstrap-icons", "font/bootstrap-icons.min.css"));
    }

    public static HeaderItem bootstrapJs() {
        return JavaScriptHeaderItem.forUrl(webjar("bootstrap", "js/bootstrap.bundle.min.js")).setDefer(true);
    }

    /** Our own styles, packaged next to this class and served by Wicket. */
    public static HeaderItem schoolCss() {
        return CssHeaderItem.forReference(SCHOOL_CSS);
    }

    public static String version(String library) {
        String version = VERSIONS.getProperty(library + ".version");
        if (version == null || version.startsWith("${")) {
            throw new IllegalStateException("No version for WebJar '" + library + "' in webjars.properties");
        }
        return version;
    }

    static String webjar(String library, String file) {
        return "webjars/" + library + "/" + version(library) + "/" + file;
    }

    private static Properties loadVersions() {
        Properties properties = new Properties();
        try (InputStream in = FrontendResources.class.getResourceAsStream("/webjars.properties")) {
            if (in == null) {
                throw new IllegalStateException("webjars.properties is missing from the classpath");
            }
            properties.load(in);
            return properties;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
