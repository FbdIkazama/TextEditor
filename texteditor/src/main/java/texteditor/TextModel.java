package texteditor;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class TextModel {
    private String currentText = "";
    private File currentFile;

    private boolean isModified = false;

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

    public String readFile(File fileToRead) {
        int c;
        StringBuilder fileString = new StringBuilder();

        try {
            FileReader reader = new FileReader(fileToRead);
            while ((c = reader.read()) != -1) {
                fileString.append((char)c);
            }

            reader.close();
        } catch (FileNotFoundException e) {
            System.out.println("File not found");
        } catch (IOException ioException) {
            System.out.println("Failed to read the file");
        }

        return fileString.toString();
    }

    public TextMemento takeSnapshot() {
        return new TextMemento(currentText);
    }

    public void restoreFromSnapshot(TextMemento memento) {
        setText(memento.getTextState());
    }

    public void changeModFlag(boolean status) {
        this.isModified = status;
    }

    public boolean getModFlag() {
        return this.isModified;
    }
}
