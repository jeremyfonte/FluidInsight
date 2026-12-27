package com.liquiddeveloper.fluidinsight.mvc;

import com.liquiddeveloper.fluidinsight.http.HttpCode;
import com.liquiddeveloper.fluidinsight.logic.AI;
import com.liquiddeveloper.fluidinsight.logic.Assistant;

import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import javax.swing.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FluidInsightController {
    private final FluidInsightModel model;
    private final FluidInsightView view;
    private final HttpCode http;

    public FluidInsightController(FluidInsightModel model, FluidInsightView view) {
        this.model = model;
        this.view = view;
        this.http = new HttpCode();

        //click listener for list models button
        this.view.addClickListenerModelButton(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ProcessModelButtonClick();
            }
        });

        //click listener for clear document list button
        this.view.addClickListenerClearButton(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ProcessClearButtonClick();
            }
        });

        this.view.addChangeListenerModelCombobox(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ProcessModelComboboxChange();
            }
        });

        this.view.addClickListenerProceedButton(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ProcessProceedButtonClick();
            }
        });

        this.view.getFluidInsightViewQuery().addClickListenerQueryButton(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ProcessQueryButtonClick();
            }
        });

        this.view.getFluidInsightViewQuery().addClickListenerClearButton(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ProcessClearQueryButtonClick();
            }
        });

        //
        //Code to make the dropPanel drag and drop files
        //
        //assign the custom TransferHandler to the panel

        JPanel dropPanel = this.view.getDropPanel();
        JTextArea filesDropped = this.view.getFilesDropped();

        dropPanel.setTransferHandler(new TransferHandler() {
            @Override
            public boolean canImport(TransferHandler.TransferSupport info) {
                //check if the drop contains file data
                return info.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }

            @Override
            @SuppressWarnings("unchecked")
            public boolean importData(TransferHandler.TransferSupport info) {
                if (!canImport(info)) {
                    return false;
                }

                try {
                    //fetch the transferable data payload
                    Transferable transferable = info.getTransferable();

                    //extract the files as a Java List
                    List<File> files = (List<File>) transferable.getTransferData(DataFlavor.javaFileListFlavor);

                    StringBuilder dropMessage = new StringBuilder(filesDropped.getText());

                    //process the files
                    for (File file : files) {
                        dropMessage.append(file.getAbsolutePath() + "\n\n");
                        model.addFileDroppedList(file);
                    }

                    //label.setText("Successfully imported " + files.size() + " file(s)!");
                    filesDropped.setText(dropMessage.toString());
                    return true;

                } catch (Exception e) {
                    e.printStackTrace();
                }
                return false;
            }
        });
    }

    private void ProcessClearButtonClick() {
        view.resetFilesDroppedText();
        model.clearFilesDroppedList();
    }

    private void ProcessModelButtonClick() {
        //make HTTP GET call to see available AI models

        //retrieve the HTTP port number from the view
        int retrievedPort = view.getPort();

        //if it wasn't an integer and the port is -1, throw an error and show a popup
        if(retrievedPort < 1 || retrievedPort > 65535) {
            JOptionPane.showMessageDialog(null, "Invalid port!");
            throw new RuntimeException("Invalid port");
        }

        //set the model port number
        model.setPort(retrievedPort);

        //LM Studio URL for retrieving model list
        URL urlGetModels;
        try {
            urlGetModels = URI.create("http://localhost:" + model.getPort() + "/v1/models").toURL();
        }
        catch(MalformedURLException e) {
            return;
        }

        //HTTP GET to retrieve a list of models
        String getResponse = http.GetVerb(urlGetModels);

        //something went wrong with HTTP request
        if(getResponse == null) {
            JOptionPane.showMessageDialog(null, "Unable to connect to AI server!");
        }
        //Successful HTTP request
        else {
            System.out.print(getResponse); //print the JSON

            // Instantiate Gson
            Gson gson = new Gson();

            // Define the destination type as Map<String, Object>
            Type mapType = new TypeToken<Map<String, Object>>() {}.getType();

            // Perform the conversion
            Map<String, Object> availableModels = gson.fromJson(getResponse, mapType);

            //populate the list of available AI models
            PopulateModels(availableModels);

            //store the current AI model name in the MVC model
            String selectedModelName = view.getModelSelected();
            model.setAiModelName(selectedModelName);
        }

    }
    private void PopulateModels(Map<String, Object> availableModels) {
        ArrayList<Object> models = (ArrayList<Object>) availableModels.get("data");
        ArrayList<String> modelKeys = new ArrayList<>();

        for(Object model : models) {
            Map<String, Object> modelMap = (Map<String, Object>) model;
            String modelKey = (String) modelMap.get("id");
            //String modelDisplayName = (String) modelMap.get("display_name");

            modelKeys.add(modelKey);
            System.out.println(modelKey);
        }

        view.setModelList(modelKeys);
    }

    //handle a change in the model selection dropdown
    public void ProcessModelComboboxChange() {
        if(view.getModelSelected() == null) {
            return;
        }

        String newModelName = view.getModelSelected();
        model.setAiModelName(newModelName);
    }

    //handle click on summarize button
    public void ProcessProceedButtonClick() {

        int port = model.getPort();
        String modelName = model.getAiModelName();
        List<File> filesDroppedList = model.getFilesDroppedList();

        view.showFluidInsightViewLoading();

        try {
            //call the method that kicks off the indexing of the documents
            model.setAi(new AI(port, modelName, filesDroppedList));
        }
        catch (Exception e) {
            view.hideFluidInsightViewLoading();
            throw e;
        }

        view.hideFluidInsightViewLoading();

        view.showFluidInsightViewQuery();
    }

    //Process the user's query about their documents (part of sub-view)
    public void ProcessQueryButtonClick() {
        view.showFluidInsightViewLoading();

        AI ai = model.getAi();

        Assistant assistant = ai.getAssistant();

        String query = view.getFluidInsightViewQuery().getQuery();

        try {
            String chatResponse = assistant.chat(query);

            view.hideFluidInsightViewLoading();

            view.getFluidInsightViewQuery().setResponse(chatResponse);

            view.queryWindowFocus();
        }
        catch(Exception e) {
            e.printStackTrace();
        }
    }

    public void ProcessClearQueryButtonClick() {
        view.getFluidInsightViewQuery().clearQuery();
    }
}
