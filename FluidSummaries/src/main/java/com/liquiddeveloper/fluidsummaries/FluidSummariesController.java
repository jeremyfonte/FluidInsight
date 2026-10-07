package com.liquiddeveloper.fluidsummaries;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import com.google.gson.Gson;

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
                ProcessModelButtonClick();
            }
        });
    }

    private void ProcessModelButtonClick() {
        //make HTTP GET call to see available AI models
        int port = -1;
        try {
            port = model.getPort();
        }
        catch(Exception ex) {
            //default LM Studio port
            port = 1234;
        }

        //LM Studio URL for retrieving model list
        URL urlGetModels;
        try {
            urlGetModels = URI.create("http://localhost:" + port + "/api/v1/models").toURL();
        }
        catch(MalformedURLException e) {
            return;
        }


        String getResponse = http.GetVerb(urlGetModels); //HTTP GET to retrieve a list of models

        if(getResponse == null) {
            System.out.println("Error with GET request");
        }
        else {
            System.out.print(getResponse); //print the JSON or an error message

            
        }

    }
}
