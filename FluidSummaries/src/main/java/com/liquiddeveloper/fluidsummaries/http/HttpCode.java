package com.liquiddeveloper.fluidsummaries.http;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;

public class HttpCode
{
    public String GetVerb(URL url)
    {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(url.openStream()));

            return reader.readAllAsString();
        }
        catch (IOException e) {
            String errMsg = "Error with GET request: " + e.getMessage();
            //TODO: log error message here once logging is configured

            return null;
        }
    }
}
