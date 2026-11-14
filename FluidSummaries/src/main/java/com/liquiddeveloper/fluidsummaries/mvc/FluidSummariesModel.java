package com.liquiddeveloper.fluidsummaries.mvc;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FluidSummariesModel {
    private int port = 1234;
    private String aiModelName;
    private List<File> filesDroppedList = new ArrayList<File>();

    public List<File> getFilesDroppedList() {
        System.out.println("Retrieving 'files dropped' list");
        return filesDroppedList;
    }
    public void clearFilesDroppedList() {
        System.out.println("Clearing 'files dropped' list");
        filesDroppedList.clear();
    }

    public void addFileDroppedList(File newFile) {
        System.out.println("Adding file to 'files dropped' list");
        filesDroppedList.add(newFile);
    }
    public void removeFileDroppedList(File newFile) {
        System.out.println("Removing file from 'files dropped' list");
        filesDroppedList.remove(newFile);
    }

    //getters/setters for port
    public int getPort() {
        if(port < 1 || port > 65535) {
            throw new RuntimeException("Invalid port");
        }
        else {
            return port;
        }
    }
    public void setPort(int port) {
        if(port < 1 || port > 65535) {
            throw new RuntimeException("Invalid port");
        }

        this.port = port;
    }

    //getter/setter for AI model name
    public String getAiModelName() {
        return aiModelName;
    }
    public void setAiModelName(String aiModelName) {
        this.aiModelName = aiModelName;
    }
}
