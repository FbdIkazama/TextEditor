

import javax.swing.*;
import javax.swing.event.CaretListener;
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
    private JMenu modifyMenu;

    /* File Menu options */
    private JMenuItem newFileOption;
    private JMenuItem saveOption;
    private JMenuItem openOption;
    private JMenuItem saveAsOption;
    private JMenuItem copyOption;
    private JMenuItem pasteOption;
    private JMenuItem cutOption;

    /* Undo e Redo key items */
    private JMenuItem redoItem;
    private JMenuItem undoItem;

    public SwingTextEditorView() {
        super("Unnamed");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        textArea = new JTextArea();
        menuBar = new JMenuBar();
        menu = new JMenu("File");
        modifyMenu = new JMenu("Edit");

        newFileOption = new JMenuItem("New");
        openOption = new JMenuItem("Open...");
        saveOption = new JMenuItem("Save");
        saveAsOption = new JMenuItem("Save as...");

        copyOption = new JMenuItem("Copy");
        pasteOption = new JMenuItem("Paste");
        cutOption = new JMenuItem("Cut"); 

        redoItem = new JMenuItem("Redo");
        undoItem = new JMenuItem("Undo");

        JScrollPane scrollPane = new JScrollPane(textArea);
        add(scrollPane, BorderLayout.CENTER);

        menuBar.add(menu);
        
        menu.add(newFileOption);
        menu.add(openOption);
        menu.add(saveOption);
        menu.add(saveAsOption);
        menu.add(redoItem);
        menu.add(undoItem);

        menuBar.add(modifyMenu);
        modifyMenu.add(copyOption);
        modifyMenu.add(pasteOption);
        modifyMenu.add(cutOption);

        setJMenuBar(menuBar);

        undoItem.setEnabled(false);
        redoItem.setEnabled(false);
        setVisible(true);
    }

    /* Get the current text area object */
    public JTextArea getTextArea() {
        return this.textArea;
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

        int returnVal = (action.equals("save") || 
            action.equals("save as")) ? chooser.showSaveDialog(this) : chooser.showOpenDialog(this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            System.out.println("You choosed this file: " +
            chooser.getSelectedFile().getName());
            return chooser.getSelectedFile().getAbsolutePath();
        }
        return null;
    }

    /* Add a new listener that reacts on new file creation */
    public void setNewFileListener(ActionListener newFileListener) {
        this.newFileOption.addActionListener(newFileListener);
    }

    /* Add a new listener that reacts on save as menu item */
    public void setSaveAsListener(ActionListener saveListener) {
        this.saveAsOption.addActionListener(saveListener);
    }

    /* Add a new listener that reacts on save menu item */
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

    /* Add a listener that reacts on Ctrl + c keys to copy the current selected text to the clipboard */
    public void setCopyListener(ActionListener copyListener) {
        this.copyOption.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, ActionEvent.CTRL_MASK));
        this.copyOption.addActionListener(copyListener);
    }

    /* Add a listener that reacts on Ctrl + v keys to paste the current text in the clipboard */
    public void setPasteListener(ActionListener pasteListener) {
        this.pasteOption.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, ActionEvent.CTRL_MASK));
        this.pasteOption.addActionListener(pasteListener);
    }

    /* Add a listener that reacts on Ctrl + x keys to cut the current selected text and copy it in the clipboard */
    public void setCutListener(ActionListener cutListener) {
        this.cutOption.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, ActionEvent.CTRL_MASK));
        this.cutOption.addActionListener(cutListener);
    }

    /* Called on undo. Changes the state accordingly to history currIndex */
    public void changeUndoState(boolean currState) {
        undoItem.setEnabled(currState);
    }

    /* Called on redo. Changes the state accordingly to history currIndex */
    public void changeRedoState(boolean currState) {
        redoItem.setEnabled(currState);
    }

    @Override
    public void setTitle(String newTitle) {
        super.setTitle(newTitle);
    }

    /* Methods to enable/disable the copy/paste/cut items */
    public void setCopyEnabled(boolean isEnabled) {
        this.copyOption.setEnabled(isEnabled);
    }

    public void setCutEnabled(boolean isEnabled) {
        this.cutOption.setEnabled(isEnabled);
    }

    public void setPasteEnabled(boolean isEnabled) {
        this.pasteOption.setEnabled(isEnabled);
    }

    /* Add a listener that reacts on mouse movement or text selection */
    public void setCaretListener(CaretListener caretListener) {
        this.textArea.addCaretListener(caretListener);
    }
}
