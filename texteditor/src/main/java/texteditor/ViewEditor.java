package texteditor;

import java.awt.event.ActionListener;

import javax.swing.event.DocumentListener;

public interface ViewEditor {
    void setText(String text);
    String getText();
    String chooseFile(String action);
    void setSaveListener(ActionListener saveListener);
    void setOpenListener(ActionListener openListener);
    void setAreaChangeListener(DocumentListener changeListener);
    void setUndoListener(ActionListener undoListener);
    void setRedoListener(ActionListener redoListener);
    void changeUndoState(boolean currState);
    void changeRedoState(boolean currState);
}
