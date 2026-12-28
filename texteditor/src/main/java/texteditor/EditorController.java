package texteditor;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import javax.json.Json;
import javax.json.JsonArray;
import javax.json.JsonObject;
import javax.json.JsonReader;
import java.io.StringReader;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.JFileChooser;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.file.Files;


import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public class EditorController {
    private static EditorController instance;
    private HTTPClient aiClient = new HTTPClient();
    private Process pythonServerProcess;
    private Process ollamaServerProcess;

    private HistoryCaretaker history = new HistoryCaretaker();
    private boolean isRestoring = false;

    private ViewEditor window;
    private TextModel model;
    private SaveTextCommand saveCommand;
    private OpenTextCommand openCommand;
    private ClipboardCommand clipBoardCommand;

    private List<List<Integer>> foundTextStartEndIndexes = new ArrayList<>();
    private List<Object> foundTextHighlight = new ArrayList<>();
    private List<Object> grammarErrors = new ArrayList<>();
    private int currentFoundIndex;
    private List<String> chatRAGHistory = new ArrayList<>();

    private final DefaultHighlighter.DefaultHighlightPainter findLightPainter =
        new DefaultHighlighter.DefaultHighlightPainter(Color.getHSBColor((float)0.8, (float)0.5, (float)0.5));
    private final DefaultHighlighter.DefaultHighlightPainter findSaturatedPainter =
        new DefaultHighlighter.DefaultHighlightPainter(Color.getHSBColor((float)0.8, (float)1.0, (float)0.5));
    private final DefaultHighlighter.DefaultHighlightPainter grammarErrorPainter =
        new DefaultHighlighter.DefaultHighlightPainter(new Color(255, 100, 100));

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
            if (!window.getTextArea().getText().isEmpty()) askAIToResume();
        });

        window.setGrammarListener(event -> {
            if (!window.getTextArea().getText().isEmpty()) askAIGrammarFix();
        });

        window.setDelEmbeddingsListener(event -> {
            removeEmbeddings();
        });

        window.setLoadEmbeddingsListener(event -> {
            createEmbeddings();
        });

        window.setRAGBarListener(event -> {
            window.toggleSidebar();
        });

        window.setSendChatListener(event -> {
            if (!window.getChatInput().isEmpty()) askRAG();
        });
        
        ensurePythonServerRunning();
        //ensureOllamaServerRunning();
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
        Highlighter highlighter = window.getTextArea().getHighlighter();
        for (Object tag : foundTextHighlight) {
            window.getTextArea().getHighlighter().removeHighlight(tag);
        }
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
            
                    Object tag = highlighter.addHighlight(start, end, currentFind == currentFoundIndex ? findSaturatedPainter : findLightPainter);
                    foundTextHighlight.add(tag);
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

    /* Verify that the python server hosting the HTTP requests is running. Otherwise starts it. 
       This method runs in background when program starts. All AI commands are disabled during server startup */
    public void ensurePythonServerRunning() {
        if (pythonServerProcess != null && pythonServerProcess.isAlive()) {
            return;
        }

        javax.swing.SwingUtilities.invokeLater(() -> window.setAIToolsState(false));

        CompletableFuture.runAsync(() -> {
            try {
                System.out.println("Loading python server...");
                String venvPythonPath = ".venv/Scripts/python.exe";
                String scriptPath = "texteditor/ai_service/main.py";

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
                        javax.swing.SwingUtilities.invokeLater(() -> window.setAIToolsState(true));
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
                    javax.swing.SwingUtilities.invokeLater(() -> {
                    javax.swing.JOptionPane.showMessageDialog(null, 
                        "Failed to start local AI Engine.", "Startup Error", 
                        javax.swing.JOptionPane.ERROR_MESSAGE);
                });
            }
        });
    }

    public void ensureOllamaServerRunning() {
        CompletableFuture.runAsync(() -> {
            try {
                System.out.println("Loading ollama server...");

                String ollamaPath = System.getenv("OLLAMA_PATH");

                ProcessBuilder pbOllama = new ProcessBuilder(ollamaPath);
                pbOllama.redirectErrorStream(true);
                pbOllama.redirectOutput(ProcessBuilder.Redirect.INHERIT);

                ollamaServerProcess = pbOllama.start();

                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    try {
                        if (ollamaServerProcess != null && ollamaServerProcess.isAlive()) {
                            System.out.println("Stopping Ollama Service...");
                            
                            ollamaServerProcess.descendants().forEach(ProcessHandle::destroyForcibly);
                            ollamaServerProcess.destroyForcibly();
                        }

                        new ProcessBuilder("taskkill", "/F", "/T", "/IM", "ollama.exe")
                            .start()
                            .waitFor();

                        new ProcessBuilder("taskkill", "/F", "/T", "/IM", "ollama app.exe")
                            .start()
                            .waitFor();

                    } catch (Exception e) {
                        System.err.println("Ollama can't be stopped: " + e.getMessage());
                    }
                }));

                while (true) {
                    try {
                        Socket socket = new Socket();
                        socket.connect(new InetSocketAddress("127.0.0.1", 11434));
                        javax.swing.SwingUtilities.invokeLater(() -> window.setAIToolsState(true));
                        System.out.println("Ollama server running on " + socket.getPort());
                        socket.close();
                        break;
                    } catch (IOException e) {
                        System.out.println("Ollama connection failed. New try...");
                        try {
                            Thread.sleep(200);
                        } catch (InterruptedException i) {
                            System.out.println("Sleeping interrupted");
                        }
                    }
                }
            } catch (IOException e) {
                    javax.swing.SwingUtilities.invokeLater(() -> {
                    javax.swing.JOptionPane.showMessageDialog(null, 
                        "Failed to start local Ollama server.", "Startup Error", 
                        javax.swing.JOptionPane.ERROR_MESSAGE);
                });
            }
        });
    }

    /* Request to AI API throught python server to resume the text contained into the main text area.
    *  The text area is then being splitted showing both original text and ai generated text. */
    public void askAIToResume() {
        String textToResume = "Summarize the following text focusing on key points. "
                    + "Return ONLY a valid JSON array of objects, without markdown formatting or comments. "
                    + "Do not use introductions or greetings. Each object must have exactly two keys: 'summary' which is the summary of the text in the same language." 
                    + "'status' a confirmation of correctness of the request (200 if ok, 500 otherwise).\n\n" 
                    + "Text:\n" 
                    + window.getText();
        
        // Loading UI to be implemented //
        window.showSplitView("Summarizing...");

        aiClient.sendPrompt(
            textToResume, 
            
            // Success callback action performed when the AI service responded as expected.
            (reply) -> {
                javax.swing.SwingUtilities.invokeLater(() -> {
                    System.out.println(reply);
                    JsonArray summaries = stringToJson(reply);
                    String summary = summaries.getValuesAs(JsonObject.class).get(0).getString("summary");

                    window.showSplitView(summary);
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

    /*  Request to AI API throught python server to check for grammar errors in the text contained into the main text area.
    *   Hightlights the wrong words (saved on a specific data structure)
    *   Suggests the correct solution as a popup */
    public void askAIGrammarFix() {
        String textToFix = "Analyze the text for grammar or syntax errors in the language used. "
            + "Return ONLY a valid JSON array of objects, without markdown formatting or comments. "
            + "Each object must have exactly two keys: 'wrong' (the whole and exact original substring containing the error, from any punctuation point to another) "
            + "and 'fixed' (the corrected substring). "
            + "The 'wrong' string MUST perfectly match a substring in the original text. "
            + "Keep the original language.\n\n" 
            + "Text:\n" 
            + window.getText();

        aiClient.sendPrompt(
            textToFix, 
            
            // Success callback action performed when the AI service responded as expected.
            (reply) -> {
                javax.swing.SwingUtilities.invokeLater(() -> {
                    JsonArray error_correction = stringToJson(reply);
                    if (error_correction != null) { 
                        highlightErrors(error_correction);
                        System.out.println("Success callback!");
                    }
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

    // Adds highlighters to the found wrong text. Then triggers the viewer popup that suggests the correction.
    private void highlightErrors(JsonArray error_correction) {
        Highlighter highlighter = window.getTextArea().getHighlighter();
        for (Object tag : grammarErrors) {
            highlighter.removeHighlight(tag);
        }
        String fullText = window.getTextArea().getText();

        for (JsonObject ai_correction : error_correction.getValuesAs(JsonObject.class)) {
            String wrong = ai_correction.getString("wrong");
            String fixed = ai_correction.getString("fixed");

            int lastIndex = 0;
            while ((lastIndex = fullText.indexOf(wrong, lastIndex)) != -1) {
                try {
                    Object tag = highlighter.addHighlight(lastIndex, lastIndex + wrong.length(), grammarErrorPainter);
                    grammarErrors.add(tag);

                } catch (BadLocationException e) {
                    System.out.println("Error highlighting from this index: " + lastIndex);
                }
                lastIndex += wrong.length();
            }
        }
    }

    // Parse the Json response to a readable JsonArray
    private JsonArray stringToJson(String s) {
        String cleanJson = s.replace("```json", "")
                                    .replace("```", "")
                                    .trim();
        try {
            JsonReader jsonReader = Json.createReader(new StringReader(cleanJson));
            JsonArray jsonArray = jsonReader.readArray();
            return jsonArray;
        } catch (Exception e) {
            System.err.println("Error parsing AI grammar fix reply: " + e.getMessage());
            javax.swing.SwingUtilities.invokeLater(() -> {
                javax.swing.JOptionPane.showMessageDialog(null,
                    "Failed to parse AI grammar fix response: " + e.getMessage(),
                    "Json parsing engine error",
                    javax.swing.JOptionPane.ERROR_MESSAGE);
            });
        }
        return null;
    }

    private void createEmbeddings() {
        if (model.getModFlag()) {
            int choice = JOptionPane.showConfirmDialog(null, 
                "Do you want to save before loading the embeddings?", 
                "Unsaved work", 
                JOptionPane.YES_NO_CANCEL_OPTION);
            if (choice == JOptionPane.YES_OPTION) {if (!saveCommand.execute("save")) return;}
            else if (choice == JOptionPane.CANCEL_OPTION) return;
        }
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select file to embed");
        
        int userSelection = fileChooser.showOpenDialog(window.getTextArea());
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToLoad = fileChooser.getSelectedFile();
            String filename = fileToLoad.getName();
            String content = "";
            try {
                String extension = "";
                int i = filename.lastIndexOf('.');
                if (i > 0) {
                    extension = filename.substring(i + 1).toLowerCase();
                }
                switch (extension) {
                    case "pdf":
                        try (PDDocument document = PDDocument.load(fileToLoad)) {
                            PDFTextStripper stripper = new PDFTextStripper();
                            content = stripper.getText(document);
                        } catch (Exception e) {JOptionPane.showMessageDialog(null, 
                            "An error occurred while reading the pdf's text: " + e.getMessage());}
                        break;
                    case "txt":
                    case "java":
                    case "py":
                    case "md":
                    case "c":
                        content = new String(Files.readAllBytes(fileToLoad.toPath()));
                        break;
                    default:
                        javax.swing.JOptionPane.showMessageDialog(null, 
                        "Format non supported. The extension must be .txt, .pdf or source code.", 
                        "Format error", 
                        javax.swing.JOptionPane.WARNING_MESSAGE);
                        return;
                }
                
                System.out.println("Sending " + filename + " to server for vectorization...");
                
                aiClient.uploadDocument(filename, content, 
                    (reply) -> { System.out.println("Vectorization successfull!"); },
                    (error) -> { System.out.println("An error occurred: " + error); }
                );
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "An error occurred while reading the file: " + e.getMessage());
            }
        }
    }

    public void removeEmbeddings() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select file associated to metadata");

        int userSelection = fileChooser.showOpenDialog(window.getTextArea());
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            try {
                String filename = fileChooser.getSelectedFile().getName();
                System.out.println("Removing " + filename + " metadata...");
                
                aiClient.deleteEmbeddings(filename, 
                    (reply) -> {System.out.println(reply);},
                    (error) -> { System.out.println("An error occurred: " + error); }
                );
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "An error occurred while removing the file's metadata: " + e.getMessage());
            }
        }
    }

    public void askRAG() {
        String question = window.getChatInput();
        if (question.trim().isEmpty()) return;

        chatRAGHistory.add("You: " + question);
        updateChatUI("Analyzing documents...");
        window.clearChatInput();

        aiClient.askDocuments(question,
            (reply) -> {
                javax.swing.SwingUtilities.invokeLater(() -> {                
                    chatRAGHistory.add("Assistant: \n" + reply);
                    updateChatUI("");
                });
            },
            (error) -> {
                javax.swing.SwingUtilities.invokeLater(() -> {
                    chatRAGHistory.add("A connection error occurred: " + error.getMessage());
                    updateChatUI("");
                });
            }
        );
    }

    private void updateChatUI(String loadingMessage) {
        StringBuilder sb = new StringBuilder();
        for (String chat : chatRAGHistory) {
            sb.append(chat).append("\n\n---\n\n");
        }
        if (!loadingMessage.isEmpty()) {
            sb.append(loadingMessage);
        }
        window.setChatResponse(sb.toString());
    }
}