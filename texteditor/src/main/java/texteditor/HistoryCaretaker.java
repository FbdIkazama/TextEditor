package texteditor;

import java.util.ArrayList;
import java.util.List;

/* Handles the history of changes over the text area */
public class HistoryCaretaker {
    private List<TextMemento> history = new ArrayList<>();
    private int currIndex = -1;

    /* Adds new state in list. If undo has been previously executed, clear all the elements afterwards */
    public void addState(TextMemento memento) {
        if (currIndex >= 0 && currIndex < history.size()) {
            String lastText = history.get(currIndex).getTextState();
            if (lastText != null && lastText.equals(memento.getTextState())) return;
        }

        if (currIndex < history.size() - 1) {
            history.subList(currIndex + 1, history.size()).clear();
        }
        history.add(memento);
        currIndex++;
    }

    /* Returns the previous state in the list based on current index */
    public TextMemento undo() {
        if (hasPrev()) {
            return history.get(--currIndex);
        }
        return null;
    }

    /* Returns the next state in the list based on current index */
    public TextMemento redo() {
        if (hasNext()) {
            return history.get(++currIndex);
        }
        return null;
    }

    /* Verifies the presence of a previous history state */
    public boolean hasPrev() {
        return currIndex > 0;
    }

    /* Verifies the presence of a next history state */
    public boolean hasNext() {
        return currIndex < history.size() - 1;
    }

    /* Clear the history and reset the currIndex */
    public void clear() {
        history.clear();
        currIndex = -1;
    }
}
