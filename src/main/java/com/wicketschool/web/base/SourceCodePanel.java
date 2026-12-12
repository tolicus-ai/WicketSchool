package com.wicketschool.web.base;

import org.apache.wicket.AttributeModifier;
import org.apache.wicket.markup.html.WebMarkupContainer;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.LoadableDetachableModel;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Displays the real Java, HTML and properties files of the given classes in collapsible sections,
 * so every lesson can show exactly the code that produced it.
 * <p>
 * The source files are copied onto the classpath by the Maven build (see {@code pom.xml}). Wicket
 * never serves {@code .java} or {@code .properties} files to browsers: its package resource guard
 * only allows web resource types such as CSS, JavaScript and images.
 */
public class SourceCodePanel extends Panel {

    private static final String[] EXTENSIONS = {".java", ".html", ".properties"};

    private final Class<?>[] classes;

    public SourceCodePanel(String id, Class<?>... classes) {
        super(id);
        this.classes = classes.clone();
    }

    @Override
    protected void onInitialize() {
        super.onInitialize();
        // Reloaded on every request instead of being stored in the session with the page.
        LoadableDetachableModel<List<SourceFile>> files = LoadableDetachableModel.of(() -> SourceFile.load(classes));

        add(new ListView<>("files", files) {
            @Override
            protected void populateItem(ListItem<SourceFile> item) {
                // map(...) derives models from the item model, so the file content itself is never
                // stored in a component - it always comes from the detachable list model above.
                WebMarkupContainer body = new WebMarkupContainer("body");
                body.setOutputMarkupId(true);
                body.add(new Label("code", item.getModel().map(SourceFile::content)));
                item.add(body);

                WebMarkupContainer toggle = new WebMarkupContainer("toggle");
                toggle.add(AttributeModifier.replace("data-bs-target", () -> "#" + body.getMarkupId()));
                toggle.add(AttributeModifier.replace("aria-controls", body::getMarkupId));
                toggle.add(new Label("fileName", item.getModel().map(SourceFile::name)));
                toggle.add(new Label("lineCount", item.getModel().map(file -> file.lineCount() + " lines")));
                item.add(toggle);
            }
        });
    }

    /** One source file of a class, e.g. {@code FormsPage.html}. */
    public record SourceFile(String name, String content) implements Serializable {

        public long lineCount() {
            return content.lines().count();
        }

        static List<SourceFile> load(Class<?>... classes) {
            List<SourceFile> files = new ArrayList<>();
            for (Class<?> type : classes) {
                for (String extension : EXTENSIONS) {
                    String name = type.getSimpleName() + extension;
                    String content = read(type, name);
                    if (content != null) {
                        files.add(new SourceFile(name, content));
                    }
                }
            }
            return files;
        }

        private static String read(Class<?> type, String name) {
            try (InputStream in = type.getResourceAsStream(name)) {
                return in == null ? null : new String(in.readAllBytes(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }
}
