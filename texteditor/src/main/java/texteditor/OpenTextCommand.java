package texteditor;

import java.io.File;

public class OpenTextCommand implements TextCommand {
    private TextModel model;
    private EditorController controller;
    private ViewEditor editor;

    OpenTextCommand(TextModel model, EditorController controller, ViewEditor editor) {
        this.controller = controller;
        this.model = model;
        this.editor = editor;
    }

    /* Chooses the file to open and overwrites the previous text model state */
    public boolean execute(String action) {
        String fileToOpenString = editor.chooseFile(action);
        
        if (fileToOpenString != null) {
            File fileToOpen = new File(fileToOpenString);
            model.setFile(fileToOpen);
            model.setText(model.readFile(fileToOpen));
            controller.changeText(model.getText());
            model.changeModFlag(false);
            editor.setTitle(model.getFile().getName() + " - JTextEditor");
            return true;
        }
        return false;
    }
}
