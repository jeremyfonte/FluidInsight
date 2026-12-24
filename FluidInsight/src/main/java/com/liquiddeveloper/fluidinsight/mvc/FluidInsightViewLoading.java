package com.liquiddeveloper.fluidinsight.mvc;

import javax.swing.*;
import java.awt.*;

public class FluidInsightViewLoading
{
    private final JFrame frame;
    private final JPanel panel;
    private final JLabel message;

    public FluidInsightViewLoading() {
        frame = new JFrame("Loading...");
        panel = new JPanel(new BorderLayout());
        message = new JLabel("Loading...");

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        frame.setSize(250, 200);
        frame.setLocationRelativeTo(null);

        panel.add(message, BorderLayout.CENTER);
        frame.add(panel);
    }


    public void show() {
        frame.setVisible(true);
    }
    public void hide() {frame.dispose();}
}

