package com.liquiddeveloper.fluidsummaries;

import com.liquiddeveloper.fluidsummaries.mvc.*;

import javax.swing.*;

public class Main {
    /**
     * Executable method
     * @param args Not used at this time
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FluidSummariesModel model = new FluidSummariesModel();
            FluidSummariesView view = new FluidSummariesView();

            new FluidSummariesController(model, view);

            view.show();
        });
    }
}
