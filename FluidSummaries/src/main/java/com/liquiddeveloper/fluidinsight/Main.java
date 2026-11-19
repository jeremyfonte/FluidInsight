package com.liquiddeveloper.fluidinsight;

import com.liquiddeveloper.fluidinsight.mvc.*;

import javax.swing.*;

public class Main {
    /**
     * Executable method
     * @param args Not used at this time
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FluidInsightModel model = new FluidInsightModel();
            FluidInsightView view = new FluidInsightView();

            new FluidInsightController(model, view);

            view.show();
        });
    }
}
