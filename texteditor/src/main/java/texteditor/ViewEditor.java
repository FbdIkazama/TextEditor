package texteditor;

import java.awt.Graphics;
import java.awt.event.ActionListener;
import java.awt.event.FocusListener;

import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.CaretListener;
import javax.swing.event.DocumentListener;

public interface ViewEditor {
    void setText(String text);
    String getText();
    String chooseFile(String action);
    void setTitle(String title);
    JTextArea getTextArea();
    void setAreaChangeListener(DocumentListener changeListener);
    void addWindowFocusListener(java.awt.event.WindowFocusListener listener);

    void setFindReplaceListener(ActionListener findListener);
    void setFindVisibility(boolean isVisible);
    boolean getFindVisibility();
    String getFindText();
    void setFindTextFocusListener(FocusListener findTextFocusListener);
    void setFindTextChangeListener(DocumentListener findTextChangeListener);
    JTextField getFindTextWidget();

    Graphics getGraphics();
    void update(Graphics g);

    void setNewFileListener(ActionListener newFileListener);
    void setSaveAsListener(ActionListener saveListener);
    void setSaveListener(ActionListener saveListener);
    void setOpenListener(ActionListener openListener);
    
    void setUndoListener(ActionListener undoListener);
    void setRedoListener(ActionListener redoListener);
    void changeUndoState(boolean currState);
    void changeRedoState(boolean currState);

    void setCopyEnabled(boolean isEnabled);
    void setCutEnabled(boolean isEnabled);
    void setPasteEnabled(boolean isEnabled);
    void setCopyListener(ActionListener copyListener);
    void setPasteListener(ActionListener pasteListener);
    void setCutListener(ActionListener cutListener);
    void setCaretListener(CaretListener caretListener);
}
