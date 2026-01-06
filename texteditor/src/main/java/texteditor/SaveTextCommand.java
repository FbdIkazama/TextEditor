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
    public boolean execute(String action) {
        File fileToSave = textModel.getFile();

        if (fileToSave == null || action.equals("save as")) {
            String choosedFile = viewEditor.chooseFile(action);
            if (choosedFile != null) {
                fileToSave = new File((choosedFile.endsWith(".txt")) ? choosedFile : choosedFile + ".txt");
                textModel.setFile(fileToSave);
            } else {
                return false;
            }
        }
        
        textModel.writeFile(fileToSave);
        textModel.changeModFlag(false);
        viewEditor.setTitle(textModel.getFile().getName() + " - JTextEditor");
        return true;
    }
}
