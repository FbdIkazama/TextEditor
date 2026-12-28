package texteditor;

import java.util.EnumMap;
import java.util.Map;

import javax.swing.ImageIcon;

public class ResourcesManager {
    private static Map<ResourcesKeywords, ImageIcon> icons;

    public enum ResourcesKeywords {
        replace_all,
        replace,
        open_assistant,
        load_embeddings,
        del_metadata
    }

    static {
        icons = new EnumMap<>(ResourcesKeywords.class);
        icons.put(ResourcesKeywords.replace_all, loadIcon("/icons/replace_all_occurrences_2.png"));
        icons.put(ResourcesKeywords.replace, loadIcon("/icons/replace_current_occurrence_2.png"));
        icons.put(ResourcesKeywords.open_assistant, loadIcon("/icons/icon-ai-assistant-32px.png"));
        icons.put(ResourcesKeywords.load_embeddings, loadIcon("/icons/icon-upload-vectorize-32px.png"));
        icons.put(ResourcesKeywords.del_metadata, loadIcon("/icons/icon-remove-metadata-32px.png"));
    }

    private static ImageIcon loadIcon(String path) {
        java.net.URL url = ResourcesManager.class.getResource(path);
        if (url == null) {
            throw new IllegalStateException("Icon not found on classpath: " + path);
        }
        return new ImageIcon(url);
    }

    /* Called by the viewer on app's startup */
    public static Map<ResourcesKeywords, ImageIcon> getResources() {
        return icons;
    }
}
