package com.liquiddeveloper.fluidsummaries;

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
            return null;
        }
    }
}
