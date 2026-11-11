package com.liquiddeveloper.fluidsummaries.mvc;

import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.io.File;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.util.List;

/**
 * This app summarizes various text/Office documents dropped onto it using a local LLM
 */
public class FluidSummariesView {
    //key components
    private final JFrame frame; //main window
    private final JPanel panel;

    private JMenuBar menuBar; //app menu

    //drag and drop pane
    private JPanel dropPanel;

    //information panel
    private JPanel infoPanel;
    private JTextArea instructions;

    //model selection
    private JComboBox<String> modelList;
    private JButton modelSearchButton;

    //Summarize documents button
    private JButton summarizeButton;
    //clear document list button
    private JButton clearButton;

    //the port to connect to with HTTP
    private JTextField portInput;

    private JTextArea filesDropped;
    private String filesDroppedText = "Files you drop will be listed here:\n\n";

    /**
     * Constructor; ultimately creates a GUI
     */
    public FluidSummariesView() {
        //Create the window
        frame = new JFrame("Fluid Summaries");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        panel = new JPanel();

        frame.setSize(600, 600);

        //Make a border layout
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        //Build the UI in the window
        buildInterface();

        frame.add(panel);

        //Show the window
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /**
     * Display the main GUI
     */
    public void show() {
        frame.setVisible(true);
    }

    //*** methods to let controller handle UI events

    //let controller handle "load model list" button click
    public void addClickListenerModelButton(ActionListener listener) {
        modelSearchButton.addActionListener(listener);
    }

    //let controller handle "switch model" combobox action
    public void addChangeListenerModelCombobox(ActionListener listener) {
        modelList.addActionListener(listener);
    }

    //let controller handle "clear document list" button click
    public void addClickListenerClearButton(ActionListener listener) {
        clearButton.addActionListener(listener);
    }

    public void addClickListenerSummarizeButton(ActionListener listener) {
        summarizeButton.addActionListener(listener);
    }

    /**
     * Build the entire UI inside the main window
     */
    private void buildInterface() {
        //create a menu
        createMenu();
        frame.setJMenuBar(menuBar);

        buildInfoPanel();
        panel.add(infoPanel); //add infoPanel to form

        //set up the instructions text
        String instructionsText = "Drag and drop files below, press summarize, and your local AI model (Open AI API) will summarize all the PDFs, Word docs, and Excel and PowerPoint files.";
        instructions = new JTextArea(instructionsText);
        styleTextArea();

        panel.add(instructions);

        //this text area and scroll panel will hold a list of files dropped
        //listing of files dragged onto window
        filesDropped = new JTextArea(filesDroppedText, 8, 10);

        //create the component that will receive the files
        //comes with drag and drop functionality
        buildDragAndDrop(filesDropped);

        //add the drag and drop panel to the frame
        panel.add(dropPanel);

        JScrollPane scrollFilesDropped = new JScrollPane(filesDropped);

        JPanel scrollPanel = new JPanel(new FlowLayout());
        scrollPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        scrollPanel.add(scrollFilesDropped);

        scrollFilesDropped.setPreferredSize(new Dimension(560, 250));

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));

        bottomPanel.add(scrollPanel);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));

        clearButton = new JButton("Clear Dropped Files / Unload Model");
        buttonPanel.add(clearButton);

        //Add the "Summarize" button, which triggers the actual work of this app
        summarizeButton = new JButton("Summarize");
        summarizeButton.setMargin(new Insets(10, 20, 10, 20));
        summarizeButton.setFont(new Font("Sans-serif", Font.BOLD, 18));

        buttonPanel.add(summarizeButton);

        bottomPanel.add(buttonPanel);

        panel.add(bottomPanel);
    }

    private void createMenu() {
        // 1. Create the JMenuBar
        menuBar = new JMenuBar();

        // 2. Create the "File" Menu
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F); // Alt + F opens File

        // Create menu items
        JMenuItem addMenuItem = new JMenuItem("Add File", KeyEvent.VK_A);
        JMenuItem exitMenuItem = new JMenuItem("Exit");

        // Add action listener to Exit
        exitMenuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        // Add items to the File menu
        fileMenu.add(addMenuItem);
        fileMenu.addSeparator(); // Adds a visual dividing line
        fileMenu.add(exitMenuItem);

        // 3. Create the "Edit" Menu
        JMenu settingsMenu = new JMenu("Settings");
        JMenuItem modelItem = new JMenuItem("Model and Other Settings");
        JMenuItem promptItem = new JMenuItem("Custom Prompt");

        settingsMenu.add(modelItem);
        settingsMenu.add(promptItem);

        // 4. Add Menus to the Menu Bar
        menuBar.add(fileMenu);
        menuBar.add(settingsMenu);
    }

    /**
     * Create the functionality and integration to drag and drop files onto part of the window
     * @param filesDropped
     */
    private void buildDragAndDrop(JTextArea filesDropped) {
        dropPanel = new JPanel(new BorderLayout());

        JLabel dropLabel = new JLabel("Drag & Drop Files Here", SwingConstants.CENTER);
        dropPanel.add(dropLabel, BorderLayout.CENTER);

        //create a border around drag and drop area
        Border lineBorder = BorderFactory.createLineBorder(Color.BLACK, 2);

        //create your inner padding
        Border dragPadding = new EmptyBorder(5, 20, 5, 20);
        dropPanel.setBorder(new CompoundBorder(dragPadding, lineBorder));

        dropPanel.setPreferredSize(new Dimension(400, 250));

        //
        //Code to make the dropPanel drag and drop files
        //
        //assign the custom TransferHandler to the panel
        dropPanel.setTransferHandler(new TransferHandler() {
            @Override
            public boolean canImport(TransferHandler.TransferSupport info) {
                //check if the drop contains file data
                return info.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }

            @Override
            @SuppressWarnings("unchecked")
            public boolean importData(TransferHandler.TransferSupport info) {
                if (!canImport(info)) {
                    return false;
                }

                try {
                    //fetch the transferable data payload
                    Transferable transferable = info.getTransferable();

                    //extract the files as a Java List
                    List<File> files = (List<File>) transferable.getTransferData(DataFlavor.javaFileListFlavor);

                    StringBuilder dropMessage = new StringBuilder(filesDropped.getText());

                    //process the files
                    for (File file : files) {
                        dropMessage.append(file.getAbsolutePath() + "\n\n");
                    }

                    //label.setText("Successfully imported " + files.size() + " file(s)!");
                    filesDropped.setText(dropMessage.toString());
                    return true;

                } catch (Exception e) {
                    e.printStackTrace();
                }
                return false;
            }
        });
    }

    /**
     * Style the informational/instructional text area
     */
    private void styleTextArea() {
        //enable automatic line and word wrapping
        instructions.setLineWrap(true);
        instructions.setWrapStyleWord(true);

        //make it look and behave like a standard JLabel
        instructions.setEditable(false);
        instructions.setFocusable(false);
        instructions.setOpaque(false); // Transparent background
        instructions.setBorder(null); // Remove default text area borders

        //move the instructions text down a bit
        instructions.setBorder(new EmptyBorder(0, 20, 20, 20));
    }

    /**
     * Build the main informational part of the UI
     */
    private void buildInfoPanel() {
        //information/config panel
        infoPanel = new JPanel(new FlowLayout());
        infoPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        //label for port number input
        JLabel portLabel = new JLabel("Local Port: ", SwingConstants.LEFT);
        portLabel.setFont(new Font("Sans-Serif", Font.PLAIN, 12));

        //port number for LM Studio etc. on localhost
        portInput = new JTextField("1234", 6);

        JPanel portPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.add(portPanel);

        portPanel.add(portLabel);
        portPanel.add(portInput);

        //label for model name input
        JLabel modelLabel = new JLabel("Model: ", SwingConstants.LEFT);
        modelLabel.setFont(new Font("Sans-Serif", Font.PLAIN, 12));

        //model name for LM Studio etc. on localhost
        modelList = new JComboBox<>();
        modelList.setPreferredSize(new Dimension(150, modelList.getPreferredSize().height));

        modelSearchButton = new JButton("Get Model List");

        JPanel modelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.add(modelPanel);

        modelPanel.add(modelLabel);
        modelPanel.add(modelList);
        modelPanel.add(modelSearchButton);
    }

    public void setModelList(List<String> modelKeys) {
        for (String modelKey : modelKeys) {
            modelList.addItem(modelKey);
        }
    }

    //read the port, if there's an issue return default of 1234
    public int getPort() {
        String portString = portInput.getText();
        int port = 1234;
        try {
            port = Integer.parseInt(portString);
            return port;
        }
        catch(Exception ex) {
            return port;
        }
    }

    //retrieve the selected model name from the dropdown
    public String getModelSelected() {
        return modelList.getSelectedItem().toString();
    }



    public void resetFilesDroppedText() {
        filesDropped.setText(filesDroppedText);
    }

}
