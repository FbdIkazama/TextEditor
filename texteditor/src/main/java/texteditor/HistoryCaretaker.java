package main.java.texteditor;

import java.util.List;

public class HistoryCaretaker {
    private List<TextMemento> history = new ArrayList<>();
    private int currIndex = -1;

    /* Adds new state in list. If undo has been previously executed, clear all the elements afterwards */
    public void addState(TextMemento memento) {
        history.subList(currIndex + 1, history.size()).clear();
        history.add(memento);
        currIndex++;
    }

    /* Returns the previous state in the list based on current index */
    public TextMemento undo() {
        if (currIndex > 0) {
            currIndex--;
            return history.get(currIndex);
        } else {
            System.out.println("Undo can't be performed: void history");
            return null;
        }
    }

    /* Returns the next state in the list based on current index */
    public TextMemento redo() {
        if (currIndex < history.size() - 1) {
            currIndex++;
            return history.get(currIndex);
        } else {
            System.out.println("Redo can't be performed: next state not found");
            return null;
        }
    }
}
