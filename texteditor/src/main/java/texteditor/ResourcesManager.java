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
        icons.put(ResourcesKeywords.replace_all, new ImageIcon(ResourcesManager.class.getResource("/icons/replace_all_occurrences_2.png")));
        icons.put(ResourcesKeywords.replace, new ImageIcon(ResourcesManager.class.getResource("/icons/replace_current_occurrence_2.png")));
        icons.put(ResourcesKeywords.open_assistant, new ImageIcon(ResourcesManager.class.getResource("/icons/icon-ai-assistant-32px.png")));
        icons.put(ResourcesKeywords.load_embeddings, new ImageIcon(ResourcesManager.class.getResource("/icons/icon-upload-vectorize-32px.png")));
        icons.put(ResourcesKeywords.del_metadata, new ImageIcon(ResourcesManager.class.getResource("/icons/icon-remove-metadata-32px.png")));
    }

    /* Called by the viewer on app's startup */
    public static Map<ResourcesKeywords, ImageIcon> getResources() {
        return icons;
    }
}
