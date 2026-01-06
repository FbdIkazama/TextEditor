package texteditor;

import com.formdev.flatlaf.themes.FlatMacDarkLaf;

public class Main {
    public static void main(String[] args) {
        EditorController controller = EditorController.getInstance();

        FlatMacDarkLaf.setup();
        
        SwingTextEditorView swingEditor = new SwingTextEditorView();
        TextModel textModel = new TextModel();

        controller.init(swingEditor, textModel);
    }
}