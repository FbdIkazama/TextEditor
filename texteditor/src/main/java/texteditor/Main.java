package texteditor;

public class Main {
    public static void main(String[] args) {
        EditorController controller = new EditorController();
        SwingTextEditorView swingEditor = new SwingTextEditorView();
        TextModel textModel = new TextModel();
        SaveTextCommand saveCommand = new SaveTextCommand(textModel, swingEditor);

        controller.init(swingEditor, textModel);
        controller.changeText("Primo editor");
        //saveCommand.execute();

    }
}