package texteditor;

public class EditorController {
    private ViewEditor window;
    private TextModel model;
    private SaveTextCommand saveCommand;


    public void init(ViewEditor editor, TextModel model) {
        this.window = editor;
        this.model = model;
        this.saveCommand = new SaveTextCommand(model, editor);

        window.setSaveListener(event -> saveCommand.execute());
    }

    public void changeText(String text) {
        window.setText(text);
        model.setText(text);
    }
}
