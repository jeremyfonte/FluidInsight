package com.liquiddeveloper.fluidinsight.mvc;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.util.List;

/**
 * This app runs inference on various text/Office documents dropped onto it using a local LLM
 */
public class FluidInsightView {
    //key components
    private final JFrame frame; //main window
    private final JPanel panel;

    private JMenuBar menuBar; //app menu

    //drag and drop pane
    private JPanel dropPanel;
    //getter
    public JPanel getDropPanel() {
        return dropPanel;
    }

    //information panel
    private JPanel infoPanel;
    private JTextArea instructions;

    //model selection
    private JComboBox<String> modelList;
    private JButton modelSearchButton;

    //Summarize documents button
    private JButton proceedButton;
    //clear document list button
    private JButton clearButton;

    //the port to connect to with HTTP
    private JTextField portInput;

    //text list of filenames dropped on form
    private JTextArea filesDropped;
    //getter
    public JTextArea getFilesDropped() {
        return filesDropped;
    }

    //placeholder text for list of filenames dropped
    private final String filesDroppedText = "Files you drop will be listed here:\n\n";

    //
    //The window where the user can run inference on their documents - opens separately
    //
    private final FluidInsightViewQuery fluidInsightViewQuery = new FluidInsightViewQuery();

    public FluidInsightViewQuery getFluidInsightViewQuery() {
        return fluidInsightViewQuery;
    }

    public void showFluidInsightViewQuery() {
        System.out.println("Showing Fluid Insight Query Documents");
        fluidInsightViewQuery.show();
    }

    public void queryWindowFocus() {
        fluidInsightViewQuery.focus();
    }

    //
    //loading window
    //
    private final FluidInsightViewLoading fluidInsightViewLoading = new FluidInsightViewLoading();

    public FluidInsightViewLoading getFluidInsightViewLoading() {
        return fluidInsightViewLoading;
    }

    public void showFluidInsightViewLoading() {
        fluidInsightViewLoading.show();
    }

    public void hideFluidInsightViewLoading() {
        fluidInsightViewLoading.hide();
    }

    //
    //about window
    //
    private final FluidInsightViewAbout fluidInsightViewAbout = new FluidInsightViewAbout();

    public FluidInsightViewAbout getFluidInsightViewAbout() {
        return fluidInsightViewAbout;
    }

    public void showFluidInsightViewAbout() {
        fluidInsightViewAbout.show();
    }



    /**
     * Constructor; ultimately creates a GUI
     */
    public FluidInsightView() {
        //Create the window
        frame = new JFrame("Fluid Insight");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        panel = new JPanel();

        frame.setSize(600, 600);

        //Make a box layout
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        //Build the UI in the window
        buildInterface();

        frame.add(panel);

        //Show the window
        frame.setLocationRelativeTo(null);
        //frame.setVisible(true);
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

    //let controller handle "process files" button click
    public void addClickListenerProceedButton(ActionListener listener) {
        proceedButton.addActionListener(listener);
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
        String instructionsText = "Drag and drop files below, press proceed, and run inference on most files containing text, including PDFs, Word docs, text files and Excel files, using your local LLM (with an OpenAI API).";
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

        clearButton = new JButton("Clear Dropped Files");
        buttonPanel.add(clearButton);

        //Add the "Process Files" button, which triggers the actual work of this app
        proceedButton = new JButton("Proceed");
        proceedButton.setMargin(new Insets(10, 20, 10, 20));
        proceedButton.setFont(new Font("Sans-serif", Font.BOLD, 18));

        buttonPanel.add(proceedButton);

        bottomPanel.add(buttonPanel);

        panel.add(bottomPanel);
    }

    /**
     * Create a drop-down menu on the main window
     */
    private void createMenu() {
        // create the JMenuBar
        menuBar = new JMenuBar();

        // create the "File" Menu
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F); // Alt + F opens File

        // create menu items
        JMenuItem exitMenuItem = new JMenuItem("Exit");

        // add action listener to Exit
        exitMenuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        // add items to the File menu
        fileMenu.add(exitMenuItem);

        // create the "Help" Menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");

        // add action listener to Exit
        aboutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showFluidInsightViewAbout();
            }
        });


        helpMenu.add(aboutItem);

        // Add Menus to the Menu Bar
        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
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

    /**
     * Load the LLM model keys (or short names) into the model list combobox
     * @param modelKeys - a list of model keys from the OpenAI API used (locally)
     */
    public void setModelList(List<String> modelKeys) {
        modelList.removeAllItems();

        //add the loaded values
        for (String modelKey : modelKeys) {
            modelList.addItem(modelKey);
        }
    }

    /**
     * Read the port number from the form, if there's an issue return -1 to signal error state
     */

    public int getPort() {
        String portString = portInput.getText();
        int port;
        try {
            port = Integer.parseInt(portString);
            return port;
        }
        catch(Exception ex) {
            System.err.println("Invalid port");
            return -1;
        }
    }

    /**
     * Retrieve the selected model name from the dropdown
     */
    public String getModelSelected() {
        if(modelList.getSelectedIndex() == -1) {
            return null;
        }
        return modelList.getSelectedItem().toString();
    }

    /**
     * Reset the list of dropped filenames to it's initial default value
     */
    public void resetFilesDroppedText() {
        filesDropped.setText(filesDroppedText);
    }

}
