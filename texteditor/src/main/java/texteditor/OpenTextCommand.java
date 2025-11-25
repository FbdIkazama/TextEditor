package main.java.texteditor;

import texteditor.TextCommand;
import texteditor.TextModel;
import texteditor.ViewEditor;

public class OpenTextCommand implements TextCommand {
    private TextModel model;
    private ViewEditor editor;

    OpenTextCommand(TextModel model, ViewEditor editor) {
        this.editor = editor;
        this.model = model;
    }

    public void execute() {
        String fileToOpen = editor.chooseFile();

        if (fileToOpen != null) {
            model.setFile(File(fileToOpen));
            model.setText();
        }
    }
}
