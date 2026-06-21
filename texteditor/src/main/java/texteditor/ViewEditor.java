package texteditor;

import java.awt.Graphics;
import java.awt.event.ActionListener;
import java.awt.event.FocusListener;
import javax.swing.Action;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.CaretListener;
import javax.swing.event.DocumentListener;

public interface ViewEditor {
    void showSplitView(String aiText);
    void setText(String text);
    String getText();
    JLabel getFindCounter();
    String chooseFile(String action);
    void setTitle(String title);
    JTextArea getTextArea();
    void setAreaChangeListener(DocumentListener changeListener);
    void addWindowFocusListener(java.awt.event.WindowFocusListener listener);
    
    void setFindReplaceListener(ActionListener findListener);
    void setFindVisibility(boolean isVisible);
    boolean getFindVisibility();
    void setFindTextFocusListener(FocusListener findTextFocusListener);
    void setReplaceTextFocusListener(FocusListener replaceTextFocusListener);
    void setFindTextChangeListener(DocumentListener findTextChangeListener);
    JTextField getFindTextWidget();
    JTextField getReplaceTextWidget();
    void setNextFindAction(Action nextFindAction);
    void setPrevFindAction(Action prevFindListener);
    void setReplaceAllActionListener(ActionListener replaceAllListener);
    void setReplaceActionListener(ActionListener replaceListener);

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

    void setAIToolsState(boolean state);
    void setResumeListener(ActionListener resumeListener);
    void setGrammarListener(ActionListener grammarListener);
    void setAutocompleteListener(ActionListener autocompletListener);
    void setDelEmbeddingsListener(ActionListener delEmbeddingListener);
    void setLoadEmbeddingsListener(ActionListener textToEmbeddingListener);
    void setSendChatListener(ActionListener sendRAGListener);
    void setRAGBarListener(ActionListener openRAGbActionListener);
    JPanel getSidebarPanel();
    String getChatInput();
    void setChatResponse(String text);
    void addChatResponse(String text);
    void clearChatInput();
    void toggleSidebar();
}
