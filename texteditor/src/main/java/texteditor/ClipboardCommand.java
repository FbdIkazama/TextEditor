import javax.swing.JTextArea;
import javax.swing.text.DefaultEditorKit;

public class ClipboardCommand implements TextCommand {
    private TextModel textModel;
    private ViewEditor viewEditor;

    public ClipboardCommand(TextModel textModel, ViewEditor editor) {
        this.textModel = textModel;
        this.viewEditor = editor;
    }

    public boolean execute(String action) {
        JTextArea textArea = viewEditor.getTextArea();
        if (action.equals("copy")) {
            textArea.copy();
        }
        else if (action.equals("paste")) {
            textArea.paste();
        }
        else if (action.equals("cut")) {
            textArea.cut();
        }
        return true;
    }
}
