package texteditor;

import java.util.*;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;

import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;

public class EditorController {
    private static EditorController instance;
    private HTTPClient aiClient = new HTTPClient();
    private Process pythonServerProcess;

    private HistoryCaretaker history = new HistoryCaretaker();
    private boolean isRestoring = false;

    private ViewEditor window;
    private TextModel model;
    private SaveTextCommand saveCommand;
    private OpenTextCommand openCommand;
    private ClipboardCommand clipBoardCommand;

    private List<List<Integer>> foundTextStartEndIndexes = new ArrayList<>();
    private int currentFoundIndex;

    private final DefaultHighlighter.DefaultHighlightPainter findLightPainter =
        new DefaultHighlighter.DefaultHighlightPainter(Color.getHSBColor((float)0.8, (float)0.5, (float)0.5));
    private final DefaultHighlighter.DefaultHighlightPainter findSaturatedPainter =
        new DefaultHighlighter.DefaultHighlightPainter(Color.getHSBColor((float)0.8, (float)1.0, (float)0.5));

    private EditorController() {}

    /* Returns a single instance of the controller */
    public static final EditorController getInstance() {
        if (EditorController.instance == null) {
            EditorController.instance = new EditorController();
            return EditorController.instance;
        }
        return EditorController.instance;
    }

    /******************************* Initializing Controller and Listeners *******************************/

    public void init(ViewEditor editor, TextModel model) {
        this.window = editor;
        this.model = model;
        this.saveCommand = new SaveTextCommand(model, editor);
        this.openCommand = new OpenTextCommand(model, this, editor);
        this.clipBoardCommand = new ClipboardCommand(model, editor);

        /* To memorize the initial state on startup. It guarantees the undo/redo functionalities */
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

        window.setFindTextFocusListener(createPlaceholderListener(window.getFindTextWidget(), "Find"));
        window.setReplaceTextFocusListener(createPlaceholderListener(window.getReplaceTextWidget(), "Replace"));

        window.setFindTextChangeListener(new DocumentListener() {
            @Override public void changedUpdate(DocumentEvent event) {updateHighlightOnAreaChange();}
            @Override public void insertUpdate(DocumentEvent event) {updateHighlightOnAreaChange();}
            @Override public void removeUpdate(DocumentEvent event) {updateHighlightOnAreaChange();}
        });

        window.setNextFindAction(new AbstractAction("Next") {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!foundTextStartEndIndexes.isEmpty()) {
                    currentFoundIndex = (currentFoundIndex + 1) % foundTextStartEndIndexes.size();
                    updateHighlightOnAreaChange();
                    window.getTextArea().setCaretPosition(foundTextStartEndIndexes.get(currentFoundIndex).get(0));
                }
            }
        });

        window.setPrevFindAction(new AbstractAction("Prev") {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!foundTextStartEndIndexes.isEmpty()) {
                    currentFoundIndex = (currentFoundIndex > 0) ? (currentFoundIndex - 1) : foundTextStartEndIndexes.size()-1;
                    updateHighlightOnAreaChange();
                    window.getTextArea().setCaretPosition(foundTextStartEndIndexes.get(currentFoundIndex).get(0));
                }
            }
        });

        window.setReplaceAllActionListener(event -> {                
            if (!foundTextStartEndIndexes.isEmpty()) {
                String targetText = window.getFindTextWidget().getText();
                String replaceText = window.getReplaceTextWidget().getText();
                if (!replaceText.equals("Replace") || !replaceText.equals("")) {
                    changeText(model.getText().replace(targetText, replaceText));
                }
            }
        });

        // problem with replacing the current selected occurrence
        window.setReplaceActionListener(event -> {
            if (!foundTextStartEndIndexes.isEmpty()) {
                String targetText = window.getFindTextWidget().getText();
                String replaceText = window.getReplaceTextWidget().getText();
                List<Integer> currPosOccurrence = foundTextStartEndIndexes.get(currentFoundIndex);
                if (!replaceText.equals("Replace") || !replaceText.equals("")) {           
                    changeText(model.getText().substring(0, currPosOccurrence.get(0)) + model.getText()
                        .substring(currPosOccurrence.get(0))
                        .replaceFirst(targetText, replaceText));
                }
                updateHighlightOnAreaChange();
            }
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
                    updateHighlightOnAreaChange();
                }
                model.changeModFlag(true);
            }
        
            @Override public void changedUpdate(DocumentEvent event) {update();}
            @Override public void insertUpdate(DocumentEvent event) {update();}
            @Override public void removeUpdate(DocumentEvent event) {update();}
        });
        window.setUndoListener(event -> onUndoRedo("undo"));
        window.setRedoListener(event -> onUndoRedo("redo"));  

        window.setResumeListener(event -> {
            ensurePythonServerRunning();
            askGeminiToResume();
        });

        updateState();
    }

    /******************************* Utility / Helper Methods *******************************/

    /* Set new text on TextModel and SwingTextEditorView */
    public void changeText(String text) {
        try {
            isRestoring = true;
            window.setText(text);
        } finally {
            isRestoring = false;
        }
        model.setText(text);
        history.addState(model.takeSnapshot());
        model.changeModFlag(true);
        updateState();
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
        updateHighlightOnAreaChange();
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

    /* Helper method to avoid code duplication. Its called when FindText field changes, 
       but also when the main document area changes */
    public void updateHighlightOnAreaChange() {
        window.getTextArea().getHighlighter().removeAllHighlights();
        String textToFind = window.getFindTextWidget().getText().toLowerCase();
        String currentText = model.getText().toLowerCase();

        int occurrences = 0;
        foundTextStartEndIndexes.clear();
        int currentFind = 0;
        
        if (!textToFind.isEmpty() && 
            !textToFind.equals("Find") &&
            currentText.contains(textToFind)) {

            try {
                int start = 0, end = -1;
                while (currentText.indexOf(textToFind, end) != -1) {
                    start = currentText.indexOf(textToFind, end);
                    end = start + textToFind.length();
                    foundTextStartEndIndexes.add(List.of(start, end));
                
                    window.getTextArea().getHighlighter()
                        .addHighlight(start, end, currentFind == currentFoundIndex ? findSaturatedPainter : findLightPainter);
                    occurrences++;
                    currentFind++;
                }
                window.getFindCounter().setText(currentFoundIndex+1 + " of " + occurrences);
                
            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        } 
        window.getFindCounter().setVisible(occurrences > 0 ? true : false);
    }

    /* Helper method to create a FocusListener for placeholder logic in JTextFields */
    private FocusListener createPlaceholderListener(javax.swing.JTextField field, String placeholder) {
        return new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setFont(new Font("Arial", Font.PLAIN, 12));
                    field.setForeground(Color.WHITE);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setFont(new Font("Arial", Font.ITALIC, 12));
                    field.setForeground(Color.GRAY);
                }
            }
        };
    }

    /******************************* AI utility methods *******************************/

    /* Verify that the python server hosting the HTTP requests is running. If not starts it. */
    public void ensurePythonServerRunning() {
        if (pythonServerProcess != null && pythonServerProcess.isAlive()) {
            return;
        }

        try {
            String venvPythonPath = "c:\\Users\\alber\\Desktop\\Coding\\TextEditor\\.venv\\Scripts\\python.exe";
            String scriptPath = "c:\\Users\\alber\\Desktop\\Coding\\TextEditor\\texteditor\\ai_service\\main.py";

            ProcessBuilder pb = new ProcessBuilder(venvPythonPath, scriptPath);
            pb.redirectErrorStream(true);
            pb.redirectOutput(ProcessBuilder.Redirect.INHERIT);

            pythonServerProcess = pb.start();

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                if (pythonServerProcess != null && pythonServerProcess.isAlive()) {
                    System.out.println("Stopping Python AI Service...");
                    pythonServerProcess.destroy();
                }
            }));

            while (true) {
                try {
                    Socket socket = new Socket();
                    socket.connect(new InetSocketAddress("127.0.0.1", 8000));
                    socket.close();
                    break;
                } catch (IOException e) {
                    System.out.println("Connection failed. New try...");
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException i) {
                        System.out.println("Sleeping interrupted");
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /* Request to Gemini throught python server to resume the text contained into the main text area.
    *  The text area is then being splitted showing both original text and ai generated text. */
    public void askGeminiToResume() {
        String textToResume = "Summarize the following text focusing on key points. "
                    + "Do not use introductions or greetings. Return ONLY the summary. Return the summary in the same language.\n\n" 
                    + "Text:\n" 
                    + window.getText();
        
        // Loading UI to be implemented
        
        aiClient.sendPrompt(
            textToResume, 
            
            // Success callback action performed when the AI service responded as expected.
            (reply) -> {
                javax.swing.SwingUtilities.invokeLater(() -> {
                    window.showSplitView(reply);
                    System.out.println("Success callback!");
                });
            },
            
            (error) -> {
                javax.swing.SwingUtilities.invokeLater(() -> {
                    javax.swing.JOptionPane.showMessageDialog(null, 
                        "Connection error: " + error.getMessage(), 
                        "AI network error", 
                        javax.swing.JOptionPane.ERROR_MESSAGE);
                });
            }
        );
    }
}
