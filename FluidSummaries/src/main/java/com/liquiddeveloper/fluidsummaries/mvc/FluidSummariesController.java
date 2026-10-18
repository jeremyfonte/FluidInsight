package com.liquiddeveloper.fluidsummaries.mvc;

import com.liquiddeveloper.fluidsummaries.http.HttpCode;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;

public class FluidSummariesController {
    private FluidSummariesModel model;
    private FluidSummariesView view;
    private HttpCode http;

    public FluidSummariesController(FluidSummariesModel model, FluidSummariesView view) {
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
        int port;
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

        //something went wrong with HTTP request
        if(getResponse == null) {
            System.out.println("Error with GET request");
        }
        //Successful HTTP request
        else {
            System.out.print(getResponse); //print the JSON

            
        }

    }
}
