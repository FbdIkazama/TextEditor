package texteditor;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TestFileMenu {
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
    void testSaveFile(@TempDir Path tempDir) {
        String content = "Hello World";
        controller.changeText(content);
        textModel.changeModFlag(true);
        
        File tempFile = tempDir.resolve("testSave.txt").toFile();
        mockView.setFileToChoose(tempFile.getAbsolutePath());
        mockView.triggerSave();

        assertFalse(textModel.getModFlag());
        assertEquals(tempFile.getName() + " - JTextEditor", mockView.getTitle());
        assertEquals(tempFile, textModel.getFile());
        
        try {
            assertEquals(content, Files.readString(tempFile.toPath()));
        } catch (IOException e) {
            fail("Could not read saved file");
        }
    }

    @Test
    void testOpenFile(@TempDir Path tempDir) throws IOException {
        String content = "File Content";
        File tempFile = tempDir.resolve("testOpen.txt").toFile();
        Files.writeString(tempFile.toPath(), content);
        
        mockView.setFileToChoose(tempFile.getAbsolutePath());
        mockView.triggerOpen();

        assertEquals(content, textModel.getText());
        assertEquals(content, mockView.getText());
        assertEquals(tempFile.getName() + " - JTextEditor", mockView.getTitle());
        assertFalse(textModel.getModFlag());
    }

    @Test
    void testUndoRedo() {
        controller.init(mockView, textModel);

        mockView.setText("Hello");
        mockView.triggerTextChange();

        mockView.setText("Hello World");
        mockView.triggerTextChange();

        mockView.triggerUndo();
        assertEquals("Hello", mockView.getText());

        mockView.triggerRedo();
        assertEquals("Hello World", mockView.getText());
    }
}
