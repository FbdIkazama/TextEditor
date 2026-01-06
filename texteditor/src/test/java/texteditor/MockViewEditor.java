package texteditor;

import java.awt.Graphics;
import java.awt.event.ActionListener;
import java.awt.event.FocusListener;
import java.awt.event.WindowFocusListener;

import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.CaretListener;
import javax.swing.event.DocumentListener;


// Mock implementation of ViewEditor to capture listeners and avoid GUI
public class MockViewEditor implements ViewEditor {
        private String text = "";
        private String title = "Unnamed";
        private JTextArea textArea = new JTextArea();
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
        private JTextField findTextArea;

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
        public void setFindAreaText() {this.findTextArea = new JTextField();}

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
        
        // Forced to override, unused methods
        @Override public void addWindowFocusListener(WindowFocusListener l) {}
        @Override public void setFindVisibility(boolean isVisible) {}
        @Override public boolean getFindVisibility() { return false; }
        @Override public String getFindText() { 
            if (findTextArea != null) return findTextArea.getText();
            return ""; 
        }
        @Override public void setFindTextFocusListener(FocusListener l) {}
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
}
