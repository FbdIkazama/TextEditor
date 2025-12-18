

import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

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

        history.addState(new TextMemento(""));

        window.setNewFileListener(event -> {
            if (model.getModFlag()) {
                int choice = JOptionPane.showConfirmDialog(null, "Do you want to save before opening a new file?", "Unsaved work", 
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
        });

        window.setCopyListener(event -> clipBoardCommand.execute("copy"));
        window.setPasteListener(event -> clipBoardCommand.execute("paste"));
        window.setCutListener(event -> clipBoardCommand.execute("cut"));
        window.setSaveListener(event -> saveCommand.execute("save"));
        window.setSaveAsListener(event -> saveCommand.execute("save as"));
        window.setOpenListener(event -> {
            if (model.getModFlag()) {
                int choice = JOptionPane.showConfirmDialog(null, "Do you want to save before opening a new file?", "Unsaved work", 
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
}
