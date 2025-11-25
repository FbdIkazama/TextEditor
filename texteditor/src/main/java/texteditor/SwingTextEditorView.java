package texteditor;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.*;
import java.awt.event.ActionListener;

/* This class handles the UI of the text editor */
public class SwingTextEditorView extends JFrame implements ViewEditor {
    private JTextArea textArea;
    private JMenuBar menuBar;
    private JMenu menu;

    /* File Menu options */
    private JMenuItem saveOption;
    private JMenuItem openOption;

    public SwingTextEditorView() {
        super("Java Editor");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        textArea = new JTextArea();
        menuBar = new JMenuBar();
        menu = new JMenu("File");

        openOption = new JMenuItem("Open file");
        saveOption = new JMenuItem("Save");

        JScrollPane scrollPane = new JScrollPane(textArea);
        add(scrollPane, BorderLayout.CENTER);

        menuBar.add(menu);
        menu.add(saveOption);
        menu.add(openOption);

        setJMenuBar(menuBar);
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
}
