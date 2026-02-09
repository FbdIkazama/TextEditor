package texteditor;

import java.util.EnumMap;
import java.util.Map;

import javax.swing.ImageIcon;

public class ResourcesManager {
    private static Map<ResourcesKeywords, ImageIcon> icons;

    public enum ResourcesKeywords {
        replace_all,
        replace,
    }

    static {
        icons = new EnumMap<>(ResourcesKeywords.class);
        icons.put(ResourcesKeywords.replace_all, new ImageIcon(ResourcesManager.class.getResource("/replace_all_occurrences_2.png")));
        icons.put(ResourcesKeywords.replace, new ImageIcon(ResourcesManager.class.getResource("/replace_current_occurrence_2.png")));
    }

    /* Called by the viewer on app's startup */
    public static Map<ResourcesKeywords, ImageIcon> getResources() {
        return icons;
    }
}
