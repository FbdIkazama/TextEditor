package texteditor;

import java.awt.event.ActionListener;

public interface ViewEditor {
    void setText(String text);
    String chooseFile();
    void setSaveListener(ActionListener saveListener);
}
