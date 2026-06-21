package texteditor;

import java.awt.Graphics;
import java.awt.event.ActionListener;
import java.awt.event.FocusListener;
import java.awt.event.WindowFocusListener;
import javax.swing.Action;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.CaretListener;
import javax.swing.event.DocumentListener;


// Mock implementation of ViewEditor to capture listeners and avoid GUI
public class MockViewEditor implements ViewEditor {
        private String text = "";
        private String title = "Unnamed";
        private JTextArea textArea = new JTextArea();
        private JLabel findCounterLabel;

        private ActionListener saveListener;
        private ActionListener openListener;
        private ActionListener undoListener;
        private ActionListener redoListener;
        private DocumentListener areaChangeListener;
        private String fileToChoose;

        private ActionListener copyListener;
        private ActionListener pasteListener;
        private ActionListener cutListener;

        private ActionListener findListener;
        private DocumentListener findAreaChangeListener;
        private JTextField findTextArea = new JTextField();
        private ActionListener replaceListener;
        private ActionListener replaceAllListener;
        private JTextField replaceTextArea = new JTextField();
        private Action nextFindAction;
        private Action prevFindAction;

        private JPanel sidebarPanel;
        private JTextField chatInputField;

        /* Used to test File Menu features */
        public void setFileToChoose(String path) { this.fileToChoose = path; }
        public void triggerSave() {if(saveListener != null) saveListener.actionPerformed(null);}
        public void triggerOpen() {if(openListener != null) openListener.actionPerformed(null);}
        public void triggerUndo() {if (undoListener != null) undoListener.actionPerformed(null);}
        public void triggerRedo() {if (redoListener != null) redoListener.actionPerformed(null);}
        public void triggerTextChange() {if (areaChangeListener != null) areaChangeListener.insertUpdate(null);}
        public String getTitle() {return title; }

        /* Used to test Edit Menu features */
        public void triggerCopy() {if (copyListener != null) copyListener.actionPerformed(null);}
        public void triggerPaste() {if (pasteListener != null) pasteListener.actionPerformed(null);}
        public void triggerCut() {if (cutListener != null) cutListener.actionPerformed(null);}

        /* Used to test Tools Menu features */
        public void triggerFindReplace() {if (findListener != null) findAreaChangeListener.changedUpdate(null);}
        public void triggerReplaceAll() {if (replaceAllListener != null) replaceAllListener.actionPerformed(null);}
        public void triggerReplace() {if (replaceListener != null) replaceListener.actionPerformed(null);}
        public void triggerNextFind() {if (nextFindAction != null) nextFindAction.actionPerformed(null);}
        public void triggerPrevFind() {if (prevFindAction != null) prevFindAction.actionPerformed(null);}

        @Override public JLabel getFindCounter() {return this.findCounterLabel = new JLabel();}
        @Override public void setText(String text) {this.text = text; textArea.setText(text);}
        @Override public String getText() {return text;}
        @Override public String chooseFile(String action) {return fileToChoose;}
        @Override public void setTitle(String title) {this.title = title;}
        @Override public JTextArea getTextArea() {return textArea;}
        @Override public void setSaveListener(ActionListener l) {this.saveListener = l;}
        @Override public void setOpenListener(ActionListener l) {this.openListener = l;}
        @Override public void setUndoListener(ActionListener l) {this.undoListener = l;}
        @Override public void setRedoListener(ActionListener l) {this.redoListener = l;}
        @Override public void setAreaChangeListener(DocumentListener l) {this.areaChangeListener = l;}
        @Override public void setCopyListener(ActionListener l) {this.copyListener = l;}
        @Override public void setPasteListener(ActionListener l) {this.pasteListener = l;}
        @Override public void setCutListener(ActionListener l) {this.cutListener = l;}
        @Override public void setFindReplaceListener(ActionListener l) {this.findListener = l;}
        @Override public void setFindTextChangeListener(DocumentListener l) {this.findAreaChangeListener = l;}
        @Override public JTextField getFindTextWidget() {return this.findTextArea;}
        @Override public JTextField getReplaceTextWidget() {return this.replaceTextArea;}
        @Override public void setNextFindAction(Action nextFindAction) {this.nextFindAction = nextFindAction;}
        @Override public void setPrevFindAction(Action prevFindAction) {this.prevFindAction = prevFindAction;}
        @Override public void setReplaceActionListener(ActionListener l) {this.replaceListener = l;}
        @Override public void setReplaceAllActionListener(ActionListener l) {this.replaceAllListener = l;}
        
        // Forced to override, unused methods
        @Override public void addWindowFocusListener(WindowFocusListener l) {}
        @Override public void setFindVisibility(boolean isVisible) {}
        @Override public boolean getFindVisibility() { return false; }
        @Override public void setFindTextFocusListener(FocusListener l) {}
        @Override public void setReplaceTextFocusListener(FocusListener l) {}

        @Override public void showSplitView(String aiText) {}
        @Override public Graphics getGraphics() { return null; }
        @Override public void update(Graphics g) {}
        @Override public void setNewFileListener(ActionListener l) {}
        @Override public void setSaveAsListener(ActionListener l) {}
        @Override public void changeUndoState(boolean currState) {}
        @Override public void changeRedoState(boolean currState) {}
        @Override public void setCopyEnabled(boolean isEnabled) {}
        @Override public void setCutEnabled(boolean isEnabled) {}
        @Override public void setPasteEnabled(boolean isEnabled) {}
        @Override public void setCaretListener(CaretListener l) {}
        @Override public void setAIToolsState(boolean b) {}
        @Override public void setResumeListener(ActionListener l) {}
        @Override public void setGrammarListener(ActionListener l) {}
        @Override public void setAutocompleteListener(ActionListener l) {}
        @Override public void setDelEmbeddingsListener(ActionListener l) {}
        @Override public void setLoadEmbeddingsListener(ActionListener l) {}
        @Override public void setSendChatListener(ActionListener l) {}
        @Override public void setRAGBarListener(ActionListener l) {}
        @Override public JPanel getSidebarPanel() {return sidebarPanel;}
        @Override public String getChatInput() {return chatInputField.getText();}
        @Override public void setChatResponse(String text) {}
        @Override public void addChatResponse(String text) {}
        @Override public void clearChatInput() {}
        @Override public void toggleSidebar() {}
}
