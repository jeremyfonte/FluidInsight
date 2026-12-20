package com.liquiddeveloper.fluidinsight.logic;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import javax.swing.*;

public class AI {
    private int port;
    private String aiModelName;
    private List<File> filesDroppedList;

    private ChatModel chatModel;
    private Assistant assistant;
    private InMemoryEmbeddingStore<TextSegment> embeddingStore;

    public AI(int port, String aiModelName, List<File> filesDroppedList) {
        this.port = port;
        this.aiModelName = aiModelName;
        this.filesDroppedList = filesDroppedList;

        if(filesDroppedList.isEmpty())
        {
            JOptionPane.showMessageDialog(null, "No files provided for AI to analyze!");
            throw new RuntimeException("No files provided");
        }

        List<Document> documents = new ArrayList<Document>();

        for (File file : filesDroppedList) {
            try {
                documents.add(FileSystemDocumentLoader.loadDocument(file.getPath()));
            }
            catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null, "Invalid document detected");

                System.err.println(e.getMessage());
            }
        }

        embeddingStore = new InMemoryEmbeddingStore<>();
        EmbeddingStoreIngestor.ingest(documents, embeddingStore);

        ContentRetriever contentRetriever = EmbeddingStoreContentRetriever.from(embeddingStore);

        chatModel = OpenAiChatModel.builder()
                .baseUrl("http://localhost:" + port + "/v1")
                .apiKey("lm-studio")
                .modelName(this.aiModelName)
                .temperature(0.1)
                .build();

        assistant = AiServices.builder(Assistant.class)
                .chatModel(chatModel)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .contentRetriever(contentRetriever)
                .build();
    }

    public Assistant getAssistant() {
        return assistant;
    }
}

