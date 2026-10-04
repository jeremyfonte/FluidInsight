package com.liquiddeveloper.fluidsummaries;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FluidSummariesController {
    private FluidSummariesModel model;
    private FluidSummariesView view;
    private HttpCode http;

    FluidSummariesController(FluidSummariesModel model, FluidSummariesView view) {
        this.model = model;
        this.view = view;
        this.http = new HttpCode();

        this.view.addClickListenerModelButton(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //make HTTP GET call to see available AI models
                int port = model.getPort();


            }
        });
    }
}
