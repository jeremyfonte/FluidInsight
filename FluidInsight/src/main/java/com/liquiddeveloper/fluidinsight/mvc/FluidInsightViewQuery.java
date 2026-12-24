package com.liquiddeveloper.fluidinsight.mvc;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 Window for running inference (or queries) on the previously selected documents
 */
public class FluidInsightViewQuery
{
    //key components
    private final JFrame frame; //main window
    private final JPanel panel;

    //elements of the query window
    private JLabel queryLabel;
    private JTextArea query;
    private JScrollPane queryScroll;
    private JButton queryButton;
    private JButton clearButton;

    private JLabel responseLabel;
    private JScrollPane responseScroll;
    private JTextArea response;

    private JTextArea generalInstructions;
    private JPanel generalPanel;

    public FluidInsightViewQuery() {
        //set up the document query window
        frame = new JFrame("Fluid Insight - Query Documents");
        panel = new JPanel();

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        frame.setSize(720, 400);
        frame.setLocationRelativeTo(null);

        JPanel outerPanel = new JPanel(new BorderLayout());

        //layout of the query window, essentially
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        //Some instructions
        String instructionsText = "Enter questions about your documents below, and the model response will appear at the bottom once it's available.";
        generalInstructions = new JTextArea(instructionsText);
        styleTextArea();
        
        generalPanel = new JPanel(new BorderLayout());
        generalPanel.add(generalInstructions,  BorderLayout.CENTER);
        Border generalBorder = BorderFactory.createEmptyBorder(20, 20, 20, 20);

        generalPanel.setBorder(generalBorder);
        outerPanel.add(generalPanel, BorderLayout.NORTH);

        //the question side of things
        buildQueryInterface();

        //the answer side of things
        buildResponseInterface();

        outerPanel.add(panel, BorderLayout.CENTER);

        frame.add(outerPanel);
    }

    public void show() {
        frame.setVisible(true);
    }

    //let controller handle "submit" button click for user queries
    public void addClickListenerQueryButton(ActionListener listener) {
        queryButton.addActionListener(listener);
    }

    //let controller handle "clear" button click to erase contents on the query textarea
    public void addClickListenerClearButton(ActionListener listener) {
        clearButton.addActionListener(listener);
    }


    public String getQuery() {
        return query.getText();
    }

    public void setResponse(String text) {
        response.setText(text);
    }

    public void clearQuery() {
        query.setText("");
    }

    public void focus() {
        SwingUtilities.invokeLater(() -> {
            frame.setVisible(true);
            frame.setExtendedState(JFrame.NORMAL); // Restores if minimized
            frame.toFront();                       // Brings window to the top
            frame.requestFocus();                  // Requests OS window focus
        });
    }

    private void buildQueryInterface() {
        //panel for the question to ask LLM
        JPanel queryPanel = new JPanel();
        queryPanel.setLayout(new BorderLayout());

        //create a titled border with margins around it
        Border queryBorder = BorderFactory.createEmptyBorder(20, 20, 20, 20);

        queryPanel.setBorder(queryBorder);

        queryLabel = new JLabel("Question: ");
        query = new JTextArea(5, 25);
        queryScroll = new JScrollPane(query);
        queryPanel.add(queryLabel,  BorderLayout.WEST);
        queryPanel.add(queryScroll, BorderLayout.CENTER);

        queryButton = new JButton("Submit");
        JPanel queryButtonPanel = new JPanel();
        queryButtonPanel.setLayout(new BoxLayout(queryButtonPanel, BoxLayout.Y_AXIS));
        queryButtonPanel.add(queryButton);
        clearButton = new JButton("Clear");
        queryButtonPanel.add(clearButton);
        queryPanel.add(queryButtonPanel, BorderLayout.EAST);




        panel.add(queryPanel);
    }

    private void buildResponseInterface() {
        JPanel responsePanel = new JPanel();
        responsePanel.setLayout(new BorderLayout());
        Border responseTitledMargin = BorderFactory.createEmptyBorder(20, 20, 20, 20);
        responsePanel.setBorder(responseTitledMargin);

        responseLabel = new JLabel("Response: ");
        response = new JTextArea(10, 33);
        responseScroll = new JScrollPane(response);
        responsePanel.add(responseLabel, BorderLayout.WEST);
        responsePanel.add(responseScroll, BorderLayout.CENTER);

        panel.add(responsePanel);
    }

    private void styleTextArea() {
        //enable automatic line and word wrapping
        generalInstructions.setLineWrap(true);
        generalInstructions.setWrapStyleWord(true);

        //make it look and behave like a standard JLabel
        generalInstructions.setEditable(false);
        generalInstructions.setFocusable(false);
        generalInstructions.setOpaque(false); // Transparent background
        generalInstructions.setBorder(null); // Remove default text area borders
    }
}
