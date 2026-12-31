package com.liquiddeveloper.fluidinsight.mvc;

import javax.swing.*;
import java.awt.*;

public class FluidInsightViewAbout {
    private final JFrame frame;
    private final JPanel panel;
    private final JLabel message;

    public FluidInsightViewAbout() {
        frame = new JFrame("About Fluid Insight");
        panel = new JPanel(new BorderLayout());

        String messageText = "<html><div style='padding: 10px;'>Fluid Insight uses LangChain4j and local LLMs to perform "
                            + "RAG AI on documents dropped onto the window, and allowing "
                            + "for inference to be run on those documents thereafter.<br><br>"
                            + "Source code released online under the MIT License.<br><br>"
                            + "Copyright (c) 2026 Jeremy Fonte.  All rights reserved.</div></html>";
        message = new JLabel(messageText);

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        frame.setSize(415, 180);
        frame.setLocationRelativeTo(null);

        panel.add(message, BorderLayout.CENTER);
        frame.add(panel);
    }

    public void show() {
        frame.setVisible(true);
    }
}
