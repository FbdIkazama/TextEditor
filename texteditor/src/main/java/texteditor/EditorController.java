package texteditor;

import java.awt.Color;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;

import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;

public class EditorController {
    private static EditorController instance;

    private HistoryCaretaker history = new HistoryCaretaker();
    private boolean isRestoring = false;

    private ViewEditor window;
    private TextModel model;
    private SaveTextCommand saveCommand;
    private OpenTextCommand openCommand;
    private ClipboardCommand clipBoardCommand;

    private EditorController() {}

    /* Returns a single instance of the controller */
    public static final EditorController getInstance() {
        if (EditorController.instance == null) {
            EditorController.instance = new EditorController();
            return EditorController.instance;
        }
        return EditorController.instance;
    }

    public void init(ViewEditor editor, TextModel model) {
        this.window = editor;
        this.model = model;
        this.saveCommand = new SaveTextCommand(model, editor);
        this.openCommand = new OpenTextCommand(model, this, editor);
        this.clipBoardCommand = new ClipboardCommand(model, editor);

        history.clear();
        history.addState(new TextMemento(""));

        window.setFindReplaceListener(event -> {
            window.setFindVisibility(!window.getFindVisibility());
            if (!window.getFindVisibility()) {
                window.getTextArea().getHighlighter().removeAllHighlights();
                window.getFindTextWidget().setText("");
            }
            window.update(window.getGraphics());
        }); 

        window.setFindTextFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (window.getFindTextWidget().getText().equals("Find")) {
                            window.getFindTextWidget().setText("");
                            window.getFindTextWidget().setFont(new Font("Arial", Font.PLAIN, 12));
                            window.getFindTextWidget().setForeground(Color.BLACK);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (window.getFindTextWidget().getText().isEmpty()) {
                            window.getFindTextWidget().setText("Find");
                            window.getFindTextWidget().setFont(new Font("Arial", Font.ITALIC, 12));
                            window.getFindTextWidget().setForeground(Color.GRAY);
                }
            }
        });

        window.setFindTextChangeListener(new DocumentListener() {
            final DefaultHighlighter.DefaultHighlightPainter painter = 
                new DefaultHighlighter.DefaultHighlightPainter(Color.GREEN);

            public void update() {
                window.getTextArea().getHighlighter().removeAllHighlights();
                String textToFind = window.getFindText();
                String currentText = model.getText();
                
                if (!textToFind.isEmpty() && 
                    !textToFind.equals("Find") &&
                    currentText.contains(textToFind)) {

                    try {
                        int start = currentText.indexOf(textToFind);
                        int end = start + textToFind.length();
                        
                        window.getTextArea().getHighlighter().addHighlight(start, end, painter);
                        window.getTextArea().setCaretPosition(start); 
                        
                    } catch (BadLocationException e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override public void changedUpdate(DocumentEvent event) { update(); }
            @Override public void insertUpdate(DocumentEvent event) { update(); }
            @Override public void removeUpdate(DocumentEvent event) { update(); }
        });
        
        window.setNewFileListener(event -> {
            if (model.getModFlag()) {
                int choice = JOptionPane.showConfirmDialog(null, 
                    "Do you want to save before opening a new file?", 
                    "Unsaved work", 
                    JOptionPane.YES_NO_CANCEL_OPTION);
                if (choice == JOptionPane.YES_OPTION) {if (!saveCommand.execute("save")) return;}
                else if (choice == JOptionPane.CANCEL_OPTION) return;
            }

            history.clear();
            changeText("");
            history.addState(model.takeSnapshot());
            updateState();
        });

        window.setCaretListener(event -> {
            JTextArea text = window.getTextArea();
            boolean hasSelection = text.getSelectionStart() != text.getSelectionEnd();

            window.setCopyEnabled(hasSelection);
            window.setCutEnabled(hasSelection);
            updatePasteStatus();
        });

        window.setCopyListener(event -> clipBoardCommand.execute("copy"));
        window.setPasteListener(event -> clipBoardCommand.execute("paste"));
        window.setCutListener(event -> clipBoardCommand.execute("cut"));
        window.setSaveListener(event -> saveCommand.execute("save"));
        window.setSaveAsListener(event -> saveCommand.execute("save as"));
        window.setOpenListener(event -> {
            if (model.getModFlag()) {
                int choice = JOptionPane.showConfirmDialog(null, 
                    "Do you want to save before opening a new file?", 
                    "Unsaved work", 
                    JOptionPane.YES_NO_CANCEL_OPTION);
                if (choice == JOptionPane.YES_OPTION) {if (!saveCommand.execute("save")) return;}
                else if (choice == JOptionPane.CANCEL_OPTION) return;
            }
            if (openCommand.execute("open")) {
                history.clear();
                history.addState(model.takeSnapshot());
                updateState();
            }});
        window.setAreaChangeListener(new DocumentListener() {
            public void update() {
                if (!isRestoring) {
                    model.setText(window.getText());
                    history.addState(model.takeSnapshot());
                    updateState();
                }
                model.changeModFlag(true);
            }
        
            @Override public void changedUpdate(DocumentEvent event) {update();}
            @Override public void insertUpdate(DocumentEvent event) {update();}
            @Override public void removeUpdate(DocumentEvent event) {update();}
        });
        window.setUndoListener(event -> onUndoRedo("undo"));
        window.setRedoListener(event -> onUndoRedo("redo"));  

        updateState();
    }



    /* Set new text on TextModel and SwingTextEditorView */
    public void changeText(String text) {
        window.setText(text);
        model.setText(text);
    }

    /* The buttons' state must always be updated. No matter the exceptions being raised, the restoring state must be set to false at the end */
    public void onUndoRedo(String type) {
        TextMemento memento = null;
        if (type.equals("undo")) memento = history.undo();
        else if (type.equals("redo")) memento = history.redo();

        if (memento != null) {
            try {
                isRestoring = true;
                model.restoreFromSnapshot(memento);
                window.setText(memento.getTextState());
                model.changeModFlag(true);
            } finally {
                isRestoring = false;
                updateState(); 
            }
        }
    }

    /* Updates the undo/redo state each time a change occurs */
    public void updateState() {
        window.changeUndoState(history.hasPrev());
        window.changeRedoState(history.hasNext());
    }

    /* Change the paste button status (enabled/disabled) */
    public void updatePasteStatus() {
        try {
            boolean hasText = Toolkit.getDefaultToolkit().
                getSystemClipboard().
                isDataFlavorAvailable(DataFlavor.stringFlavor);
            window.setPasteEnabled(hasText);
        } catch (Exception e) {
            window.setPasteEnabled(false);
        }
    }
}
