package texteditor;

import java.io.File;

public class SaveTextCommand implements TextCommand {
    private TextModel textModel;
    private ViewEditor viewEditor;

    public SaveTextCommand(TextModel textModel, ViewEditor editor) {
        this.textModel = textModel;
        this.viewEditor = editor;
    }

    /* Calls dir choosing method from view editor class if the file has never been saved */
    public void execute(String action) {
        File fileToSave = textModel.getFile();

        if (fileToSave == null) {
            String choosedFile = viewEditor.chooseFile(action);
            if (choosedFile != null) {
                fileToSave = new File((choosedFile.endsWith(".txt")) ? choosedFile : choosedFile + ".txt");
                textModel.setFile(fileToSave);
            }
        }

        if (fileToSave != null) textModel.writeFile(fileToSave);
    }
}
