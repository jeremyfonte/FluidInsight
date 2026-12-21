package com.liquiddeveloper.fluidinsight.logic;

import dev.langchain4j.service.SystemMessage;

public interface Assistant {
    @SystemMessage("You are a clear, direct speaking expert on summarizing documents and conveying knowledge in a professional and informative way.")
    String chat(String userMessage);
}
