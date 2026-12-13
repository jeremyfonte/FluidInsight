package com.liquiddeveloper.fluidinsight.http;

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
            System.err.println(errMsg);

            return null;
        }
    }
}
