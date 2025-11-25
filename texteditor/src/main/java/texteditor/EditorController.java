package texteditor;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class EditorController {
    private static EditorController instance;

    private ViewEditor window;
    private TextModel model;
    private SaveTextCommand saveCommand;
    private OpenTextCommand openCommand;

    private EditorController() {}

    /* Returns a single instance of the controller */
    public static final EditorController getInstance() {
        if (EditorController.instance == null) {
            EditorController.instance = new EditorController();
            return EditorController.instance;
        }
        return EditorController.instance;
    }

    public void init(ViewEditor editor, TextModel model) {
        this.window = editor;
        this.model = model;
        this.saveCommand = new SaveTextCommand(model, editor);
        this.openCommand = new OpenTextCommand(model, this, editor);

        window.setSaveListener(event -> saveCommand.execute("save"));
        window.setOpenListener(event -> openCommand.execute("open"));
        window.setAreaChangeListener(new DocumentListener() {
            @Override
            public void changedUpdate(DocumentEvent event){
                String text = editor.getText();
                model.setText(text);
            }

            @Override
            public void insertUpdate(DocumentEvent event) {
                String text = editor.getText();
                model.setText(text); 
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                String text = editor.getText();
                model.setText(text);
            }
        }); 
    }

    public void changeText(String text) {
        window.setText(text);
        model.setText(text);
    }
}
