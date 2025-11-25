package texteditor;

public class EditorController {
    private ViewEditor window;
    private TextModel model;
    private SaveTextCommand saveCommand;


    public void init(ViewEditor editor, TextModel model) {
        this.window = editor;
        this.model = model;
        this.saveCommand = new SaveTextCommand(model, editor);
        this.openCommand = new OpenTextCommand(model, editor);

        window.setSaveListener(event -> saveCommand.execute());
        window.setOpenListener(event -> openCommand.execute());
    }

    public void changeText(String text) {
        window.setText(text);
        model.setText(text);
    }
}
