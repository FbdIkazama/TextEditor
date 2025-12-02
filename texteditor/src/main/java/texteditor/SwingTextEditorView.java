package texteditor;

import javax.swing.*;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.io.File;

/* This class handles the UI of the text editor */
public class SwingTextEditorView extends JFrame implements ViewEditor {
    private JTextArea textArea;
    private JMenuBar menuBar;
    private JMenu menu;

    /* File Menu options */
    private JMenuItem saveOption;
    private JMenuItem openOption;

    /* Undo e Redo key items */
    private JMenuItem redoItem;
    private JMenuItem undoItem;

    public SwingTextEditorView() {
        super("Java Editor");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        textArea = new JTextArea();
        menuBar = new JMenuBar();
        menu = new JMenu("File");

        openOption = new JMenuItem("Open file");
        saveOption = new JMenuItem("Save");

        redoItem = new JMenuItem("Redo");
        undoItem = new JMenuItem("Undo");

        JScrollPane scrollPane = new JScrollPane(textArea);
        add(scrollPane, BorderLayout.CENTER);

        menuBar.add(menu);
        menu.add(saveOption);
        menu.add(openOption);
        menu.add(redoItem);
        menu.add(undoItem);

        setJMenuBar(menuBar);

        undoItem.setEnabled(false);
        redoItem.setEnabled(false);
        setVisible(true);
    }

    /* Shows the current text saved in TextModel */
    public void setText(String text) {
        textArea.setText(text);
    }

    /* Get the current text in JTextArea */
    public String getText() {
        return this.textArea.getText();
    }

    /* Handles the file choosing window, returns null pointer if Cancel is pressed */
    public String chooseFile(String action) {
        JFileChooser chooser = new JFileChooser();

        FileNameExtensionFilter filter = new FileNameExtensionFilter(
        "TXT file", "txt");
        chooser.setFileFilter(filter);
        chooser.setCurrentDirectory(new File(System.getProperty("user.home")));

        int returnVal = (action.equals("save")) ? chooser.showSaveDialog(this) : chooser.showOpenDialog(this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            System.out.println("You choosed this file: " +
            chooser.getSelectedFile().getName());
            return chooser.getSelectedFile().getAbsolutePath();
        }
        return null;
    }

    /* Add a new listener that reacts on file saving */
    public void setSaveListener(ActionListener saveListener) {
        this.saveOption.addActionListener(saveListener);
    }

    /* Add a new listener that reacts on file opening */
    public void setOpenListener(ActionListener openListener) {
        this.openOption.addActionListener(openListener);
    }

    /* Add a listener that reacts on text area changes */
    public void setAreaChangeListener(DocumentListener changeListener) {
        this.textArea.getDocument().addDocumentListener(changeListener);
    }

    /* Add a listener that reacts on Ctrl + z keys to perform undo */
    public void setUndoListener(ActionListener undoListener) {
        this.undoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, ActionEvent.CTRL_MASK));
        this.undoItem.addActionListener(undoListener);
    }

    /* Add a listener that reacts on Ctrl + y keys to perform redo */
    public void setRedoListener(ActionListener redoListener) {
        this.redoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, ActionEvent.CTRL_MASK));
        this.redoItem.addActionListener(redoListener);
    }

    /* Called on undo. Changes the state accordingly to history currIndex */
    public void changeUndoState(boolean currState) {
        undoItem.setEnabled(currState);
    }

    /* Called on redo. Changes the state accordingly to history currIndex */
    public void changeRedoState(boolean currState) {
        redoItem.setEnabled(currState);
    }
}
