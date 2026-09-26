package com.liquiddeveloper.fluidsummaries;

import javax.swing.*;

public class Main {
    /**
     * Executable method
     * @param args Not used at this time
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FluidSummariesView view = new FluidSummariesView();


            view.show();
        });
    }
}
