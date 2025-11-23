package texteditor;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class TextModel {
    private String currentText;
    private File currentFile;

    public String getText() { return currentText; }
    public void setText(String text) { this.currentText = text; }

    public File getFile() { return currentFile; }
    public void setFile(File file) { this.currentFile = file; }

    public void writeFile(File fileToSave) {
        try {
            FileWriter writer = new FileWriter(fileToSave);
            writer.write(this.getText());
            writer.close();

            /* Save as... case */ 
            this.setFile(fileToSave);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
