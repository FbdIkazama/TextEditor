package texteditor;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TestToolsMenu {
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
    void testFind() {
        mockView.setText("Hello World");
        mockView.triggerTextChange();
        mockView.getFindTextWidget().setText("Hello");
        mockView.triggerFindReplace();
        
        try {
            int start = mockView.getTextArea().getHighlighter().getHighlights()[0].getStartOffset();
            int end = mockView.getTextArea().getHighlighter().getHighlights()[0].getEndOffset();
            assertEquals("Hello", mockView.getTextArea().getText(start, end - start));
            assertEquals(start, mockView.getTextArea().getCaretPosition());
        } catch (Exception e) {
            fail("Error verifying highlights: " + e.getMessage());
        }
    }

    @Test
    void testFindHistory() {
        mockView.setText("Hello Hello Hello");
        mockView.triggerTextChange();
        mockView.getFindTextWidget().setText("Hello");
        mockView.triggerFindReplace();

        mockView.triggerNextFind();
        mockView.triggerNextFind();
        assertEquals(12, mockView.getTextArea().getCaretPosition());

        mockView.triggerPrevFind();
        mockView.triggerPrevFind();
        assertEquals(0, mockView.getTextArea().getCaretPosition());

        mockView.triggerPrevFind();
        assertEquals(12, mockView.getTextArea().getCaretPosition());
    }

    @Test
    void testReplace() {
        mockView.setText("Hello World");
        mockView.triggerTextChange();
        mockView.getFindTextWidget().setText("Hello");
        mockView.triggerFindReplace();
        mockView.getReplaceTextWidget().setText("Hello,");
        mockView.triggerReplace();
        
        assertEquals("Hello, World", mockView.getTextArea().getText());
    }

    @Test
    void testReplaceAll() {
        mockView.setText("test test other test test");
        mockView.triggerTextChange();
        mockView.getFindTextWidget().setText("test");
        mockView.triggerFindReplace();
        mockView.getReplaceTextWidget().setText("hello");
        mockView.triggerReplaceAll();
        
        assertEquals("hello hello other hello hello", mockView.getTextArea().getText());
    }
}
