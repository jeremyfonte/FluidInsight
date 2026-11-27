package com.liquiddeveloper.fluidinsight.mvc;

import javax.swing.*;

public class FluidInsightViewQuery
{
    //key components
    private final JFrame frame; //main window
    private final JPanel panel;

    public FluidInsightViewQuery() {
        //set up the document query window
        frame = new JFrame("Fluid Insight - Query Documents");
        panel = new JPanel();

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        frame.setSize(600, 400);
        frame.add(panel);
        frame.setLocationRelativeTo(null);
    }

    public void show() {
        frame.setVisible(true);
    }
}
