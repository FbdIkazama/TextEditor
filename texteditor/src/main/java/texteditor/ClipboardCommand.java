

public class ClipboardCommand implements TextCommand {
    private TextModel textModel;
    private ViewEditor viewEditor;

    public ClipboardCommand(TextModel textModel, ViewEditor editor) {
        this.textModel = textModel;
        this.viewEditor = editor;
    }

    public boolean execute(String action) {
        if (action.equals("copy")) {
            viewEditor.getText();
        }
        else if (action.equals("paste")) {

        }
        else if (action.equals("cut")) {

        }
        return true;
    }
}
