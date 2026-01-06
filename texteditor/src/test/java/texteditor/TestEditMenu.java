package texteditor;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TestEditMenu {
    EditorController controller;
    TextModel textModel;
    MockViewEditor mockView;
    HistoryCaretaker historyManager;

    @BeforeAll
    void construct() {
        controller = EditorController.getInstance();
        historyManager = new HistoryCaretaker();
    }

    @BeforeEach
    void init() {
        textModel = new TextModel();
        mockView = new MockViewEditor();
        controller.init(mockView, textModel);
        historyManager.clear();
    }

    @Test
    void testCopy() {
        mockView.setText("Hello World");
        mockView.getTextArea().select(0, 5);
        mockView.triggerCopy();
        assertEquals("Hello", mockView.getTextArea().getSelectedText());
    }

    @Test
    void testPaste() {
        mockView.setText("Hello World");
        mockView.getTextArea().select(0, 5);
        mockView.triggerCopy();
        mockView.setText("");
        mockView.triggerPaste();
        assertEquals("Hello", mockView.getTextArea().getText());
    }

    @Test
    void testCut() {
        mockView.setText("Hello World");
        mockView.getTextArea().select(0, 5);
        mockView.triggerCut();
        assertEquals(" World", mockView.getTextArea().getText());
        mockView.getTextArea().setCaretPosition(mockView.getTextArea().getText().length());
        mockView.triggerPaste();
        assertEquals(" WorldHello", mockView.getTextArea().getText());
    }
}
