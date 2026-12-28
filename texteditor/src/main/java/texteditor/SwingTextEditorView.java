package texteditor;

import javax.swing.*;
import javax.swing.event.CaretListener;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

import texteditor.ResourcesManager.ResourcesKeywords;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusListener;
import java.awt.event.KeyEvent;
import java.io.File;
import java.util.Map;

/* This class handles the UI of the text editor */
public class SwingTextEditorView extends JFrame implements ViewEditor {
    /* Maps that stores the resources needed <name of the widget target (like replace button), related icon>*/
    private Map<ResourcesKeywords, ImageIcon> resourcesByUsage;

    /* Main UI components */
    private JTextArea textArea;
    private JMenuBar menuBar;
    private JToolBar toolBar;
    private JMenu fileMenu;
    private JMenu editMenu;
    private JMenu toolsMenu;
    private JMenu AIMenu;
    private JPanel topContainerPanel;

    /* File Menu options */
    private JMenuItem newFileOption;
    private JMenuItem saveOption;
    private JMenuItem openOption;
    private JMenuItem saveAsOption;
    private JMenuItem redoItem;
    private JMenuItem undoItem;

    /* Edit menu key items */
    private JMenuItem copyOption;
    private JMenuItem pasteOption;
    private JMenuItem cutOption;

    /* Find and replace widgets */
    private JPanel findPanel;
    private JButton prevFind;
    private JButton nextFind;
    private JTextField findText;
    private JLabel findCounter;
    private JTextField replaceText;
    private JMenuItem findOption;
    private JButton replaceAllButton;
    private JButton replaceCurrentButton;

    /* AI tools */
    private JMenuItem resumeAI;
    private JMenuItem grammarFixAI;
    private JMenuItem autocompleteAI;
    private JButton textToEmbedding;
    private JButton openRAGSidebar;
    private JButton delMetadata;

    /* AI Sidebar */
    private JPanel sidebarPanel;
    private JTextArea chatResponseArea;
    private JTextField chatInputField;
    private JButton sendChatButton;
    private JTextArea sliptViewAiArea;

    private static final int WIDTH = 1000;
    private static final int HEIGHT = 700;

    public SwingTextEditorView() {
        super("Untitled");
        setSize(WIDTH, HEIGHT);
        setMinimumSize(new Dimension((int)Math.round(WIDTH*0.7), (int)Math.round(HEIGHT*0.7)));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        resourcesByUsage = ResourcesManager.getResources();
        
        textArea = new JTextArea();
        menuBar = new JMenuBar();
        toolBar = new JToolBar();
        fileMenu = new JMenu("File");
        editMenu = new JMenu("Edit");
        toolsMenu = new JMenu("Tools"); 
        AIMenu = new JMenu("AI Tools");

        findOption = new JMenuItem("Find...");

        newFileOption = new JMenuItem("New");
        openOption = new JMenuItem("Open...");
        saveOption = new JMenuItem("Save");
        saveAsOption = new JMenuItem("Save as...");

        copyOption = new JMenuItem("Copy");
        pasteOption = new JMenuItem("Paste");
        cutOption = new JMenuItem("Cut"); 

        redoItem = new JMenuItem("Redo");
        undoItem = new JMenuItem("Undo");

        topContainerPanel = new JPanel();
        findPanel = new JPanel();
        prevFind = new JButton("Prev");
        nextFind = new JButton("Next");
        findText = new JTextField((int)(getBounds().width*0.015));
        findText.setText("Find");
        findText.setFont(new Font("Arial", Font.ITALIC, 12));
        findText.setForeground(Color.GRAY);
        findCounter = new JLabel();
        replaceText = new JTextField((int)(getBounds().width*0.015));
        replaceText.setText("Replace");
        replaceText.setFont(new Font("Arial", Font.ITALIC, 12));
        replaceText.setForeground(Color.GRAY);

        replaceAllButton = new JButton();
        replaceAllButton.setIcon(resourcesByUsage.get(ResourcesKeywords.replace_all));
        replaceAllButton.setPreferredSize(new Dimension(20,20));
        replaceAllButton.setBackground(getForeground());
        replaceAllButton.setToolTipText("Replace All");
        replaceAllButton.setBorderPainted(false);

        replaceCurrentButton = new JButton();
        replaceCurrentButton.setIcon(resourcesByUsage.get(ResourcesKeywords.replace));
        replaceCurrentButton.setPreferredSize(new Dimension(20,20));
        replaceCurrentButton.setBackground(getForeground());
        replaceCurrentButton.setToolTipText("Replace");
        replaceCurrentButton.setBorderPainted(false);

        resumeAI = new JMenuItem("Summarize");
        resumeAI.setToolTipText("Ask AI to create a summary of the text focusing on key points");
        grammarFixAI = new JMenuItem("Fix Grammar");
        grammarFixAI.setToolTipText("Ask AI to highlight any grammar issue");
        autocompleteAI = new JMenuItem("Autocomplete");
        autocompleteAI.setToolTipText("Ask AI for a hint based on the context");
        delMetadata = new JButton();
        delMetadata.setToolTipText("Remove metadata related to a file");
        delMetadata.setIcon(resourcesByUsage.get(ResourcesKeywords.del_metadata)); 
        textToEmbedding = new JButton();
        textToEmbedding.setToolTipText("Load a file and creates its embedding");
        textToEmbedding.setIcon(resourcesByUsage.get(ResourcesKeywords.load_embeddings));
        openRAGSidebar = new JButton();
        openRAGSidebar.setToolTipText("Open/Close the sidebar used to ask RAG questions");
        openRAGSidebar.setIcon(resourcesByUsage.get(ResourcesKeywords.open_assistant));
        sliptViewAiArea = new JTextArea();
        sliptViewAiArea.setEditable(false);
        sliptViewAiArea.setLineWrap(true);
        sliptViewAiArea.setWrapStyleWord(true);

        sidebarPanel = new JPanel(new BorderLayout());
        sidebarPanel.setPreferredSize(new Dimension(300, 0));
        sidebarPanel.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Color.LIGHT_GRAY));

        chatResponseArea = new JTextArea();
        chatResponseArea.setEditable(false);
        chatResponseArea.setLineWrap(true);
        chatResponseArea.setWrapStyleWord(true);
        chatResponseArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chatResponseArea.setText("Ask anything you need!");

        JScrollPane scrollResponse = new JScrollPane(chatResponseArea);
        scrollResponse.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel inputPanel = new JPanel(new BorderLayout(5, 0));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        chatInputField = new JTextField();
        chatInputField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        sendChatButton = new JButton("Ask");
        
        inputPanel.add(chatInputField, BorderLayout.CENTER);
        inputPanel.add(sendChatButton, BorderLayout.EAST);

        sidebarPanel.add(scrollResponse, BorderLayout.CENTER);
        sidebarPanel.add(inputPanel, BorderLayout.SOUTH);

        toolBar.setPreferredSize(new Dimension(this.getWidth(),32));
        toolBar.setFloatable(false);

        toolBar.add(Box.createHorizontalGlue());
        toolBar.add(delMetadata);
        toolBar.add(Box.createRigidArea(new Dimension(5, 0)));
        toolBar.add(textToEmbedding);
        toolBar.add(Box.createRigidArea(new Dimension(5, 0)));
        toolBar.add(openRAGSidebar);
        toolBar.add(Box.createRigidArea(new Dimension(5, 0)));

        topContainerPanel.setLayout(new BoxLayout(topContainerPanel, BoxLayout.Y_AXIS));
        topContainerPanel.add(toolBar);

        findPanel.add(prevFind);
        findPanel.add(nextFind);
        findPanel.add(findText);
        findPanel.add(findCounter);
        findPanel.add(replaceText);
        findPanel.add(replaceCurrentButton);
        findPanel.add(replaceAllButton);
        findCounter.setVisible(false);
        findPanel.setVisible(false);
        topContainerPanel.add(findPanel);

        add(topContainerPanel, BorderLayout.NORTH);
        JScrollPane scrollPane = new JScrollPane(textArea);
        textArea.getCaret().setSelectionVisible(true);
        textArea.setFont(new Font("Comic Sans", 0, 20));
        add(scrollPane, BorderLayout.CENTER);

        menuBar.add(fileMenu);
        
        fileMenu.add(newFileOption);
        fileMenu.add(openOption);
        fileMenu.add(saveOption);
        fileMenu.add(saveAsOption);
        fileMenu.add(redoItem);
        fileMenu.add(undoItem);

        menuBar.add(editMenu);
        editMenu.add(copyOption);
        editMenu.add(pasteOption);
        editMenu.add(cutOption);

        menuBar.add(toolsMenu);
        toolsMenu.add(findOption);

        menuBar.add(AIMenu);
        AIMenu.add(resumeAI);
        AIMenu.add(grammarFixAI);
        AIMenu.add(autocompleteAI);

        setJMenuBar(menuBar);

        undoItem.setEnabled(false);
        redoItem.setEnabled(false);
        copyOption.setEnabled(false);
        cutOption.setEnabled(false);
        setVisible(true);
    }

    /* Get the current text area object */
    public JTextArea getTextArea() {
        return this.textArea;
    }

    /* Get the text panel widget */
    public JPanel getFindReplacePanel() {
        return this.findPanel;
    }

    /* Shows the current text saved in TextModel */
    public void setText(String text) {
        textArea.setText(text);
    }

    /* Get the current text in JTextArea */
    public String getText() {
        return this.textArea.getText();
    }

    /* Change the find counter text of Find feature */
    public JLabel getFindCounter() {
        return this.findCounter;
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

    public void showSplitView(String text) {
        sliptViewAiArea.setText(text);

        LayoutManager layout = getContentPane().getLayout();
        Component centerComponent = ((BorderLayout) layout).getLayoutComponent(this, BorderLayout.CENTER);

        if (!(centerComponent instanceof JSplitPane)) {
            JScrollPane scrollOriginal = new JScrollPane(textArea);
            JScrollPane scrollAi = new JScrollPane(sliptViewAiArea);

            JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollOriginal, scrollAi);
            splitPane.setResizeWeight(0.5);
            add(splitPane, BorderLayout.CENTER);
        }

        revalidate();
        repaint();
    }

    /* Toggle trigger to show/hide RAG sidebar */
    public void toggleSidebar() {
        if (sidebarPanel.getParent() == null) {
            this.add(sidebarPanel, BorderLayout.EAST);
        } else {
            this.remove(sidebarPanel);
        }
        this.revalidate();
        this.repaint();
    }

    /* Method to enable/disable AI tools */
    public void setAIToolsState(boolean state) {
        resumeAI.setEnabled(state);
        grammarFixAI.setEnabled(state);
        autocompleteAI.setEnabled(state);
        delMetadata.setEnabled(state);
        textToEmbedding.setEnabled(state);
        openRAGSidebar.setEnabled(state);

        if (!state) {
            resumeAI.setToolTipText("Starting AI Engine...");
            grammarFixAI.setToolTipText("Starting AI Engine...");
            autocompleteAI.setToolTipText("Starting AI Engine...");
            delMetadata.setToolTipText("Starting AI Engine...");
            textToEmbedding.setToolTipText("Starting AI Engine...");
            openRAGSidebar.setToolTipText("Starting AI Engine...");
            AIMenu.setToolTipText("Starting AI Engine...");
        } else {
            resumeAI.setToolTipText("Ask AI to create a summary of the text focusing on key points");
            grammarFixAI.setToolTipText("Ask AI to highlight any grammar issue");
            autocompleteAI.setToolTipText("Ask AI for a hint based on the context");
            delMetadata.setToolTipText("Remove metadata related to a file");
            textToEmbedding.setToolTipText("Load a file and creates its embedding");
            openRAGSidebar.setToolTipText("Open/Close the sidebar used to ask RAG questions");
            AIMenu.setToolTipText("AI Tools Ready");
        }
    }

    /* Useful getter methods to handle RAG sidebar */
    public JPanel getSidebarPanel() {return sidebarPanel;}
    public String getChatInput() {return chatInputField.getText();}
    public void setChatResponse(String text) {
        chatResponseArea.setText(text);
    }
    public void addChatResponse(String text) {chatResponseArea.append(text);}
    public void clearChatInput() {chatInputField.setText("");}

    /* Add listeners to send RAG questions to AI */
    public void setSendChatListener(ActionListener listener) {
        sendChatButton.addActionListener(listener);
        chatInputField.addActionListener(listener);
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

    /* Listeners that react on Next/Prev/Replace finding inside Find and Replace widget */
    public void setNextFindAction(Action nextFindAction) {
        this.nextFind.setAction(nextFindAction);
    }

    public void setPrevFindAction(Action prevPrevListener) {
        this.prevFind.setAction(prevPrevListener);
    }

    public void setReplaceAllActionListener(ActionListener replaceAllListener) {
        this.replaceAllButton.addActionListener(replaceAllListener);
    }

    public void setReplaceActionListener(ActionListener replaceListener) {
        this.replaceCurrentButton.addActionListener(replaceListener);
    }

    /* Getter and setter methods for find-replace boolean visibility */
    public boolean getFindVisibility() {
        return this.findPanel.isVisible();
    }

    public void setFindVisibility(boolean isVisible) {
        this.findPanel.setVisible(isVisible);
    }

    /* Getter function for the find and replace text fields */
    public JTextField getFindTextWidget() {
        return this.findText;
    }

    public JTextField getReplaceTextWidget() {
        return this.replaceText;
    }

    /* Add a change text field listener to automatically search for input text */
    public void setFindTextChangeListener(DocumentListener findTextChangeListener) {
        this.findText.getDocument().addDocumentListener(findTextChangeListener);
    }

    /* Add a focus listener on find text widget */
    public void setFindTextFocusListener(FocusListener findTextFocusListener) {
        this.findText.addFocusListener(findTextFocusListener);
    }

    /* Add a focus listener on replace text widget */
    public void setReplaceTextFocusListener(FocusListener replaceTextFocusListener) {
        this.replaceText.addFocusListener(replaceTextFocusListener);
    }

    /* Add a listener that reacts on mouse movement or text selection */
    public void setCaretListener(CaretListener caretListener) {
        this.textArea.addCaretListener(caretListener);
    }

    /* Add a listener that reacts on Ctrl + F (find text) */
    public void setFindReplaceListener(ActionListener findListener) {
        this.findOption.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, ActionEvent.CTRL_MASK));
        this.findOption.addActionListener(findListener);
    }

    /* Adds AI resume listener */
    public void setResumeListener(ActionListener resumeListener) {
        this.resumeAI.addActionListener(resumeListener);
    }

    public void setGrammarListener(ActionListener grammarListener) {
        this.grammarFixAI.addActionListener(grammarListener);
    }

    public void setAutocompleteListener(ActionListener autocompleteListener) {
        this.autocompleteAI.addActionListener(autocompleteListener);
    }

    public void setDelEmbeddingsListener(ActionListener delEmbeddingListener) {
        this.delMetadata.addActionListener(delEmbeddingListener);
    }

    public void setLoadEmbeddingsListener(ActionListener embeddingListener) {
        this.textToEmbedding.addActionListener(embeddingListener);
    }

    public void setRAGBarListener(ActionListener sidebarRAGListener) {
        this.openRAGSidebar.addActionListener(sidebarRAGListener);
    }
}
