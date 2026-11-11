package com.liquiddeveloper.fluidsummaries.mvc;

public class FluidSummariesModel {
    private int port = 1234;
    private String aiModelName;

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
