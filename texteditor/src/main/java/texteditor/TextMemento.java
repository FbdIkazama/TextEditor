package main.java.texteditor;

public class TextMemento {
    private final String textState;

    public TextMemento(String text) {
        this.textState = text;
    }

    public String getTextState() {
        return textState;
    }
}
