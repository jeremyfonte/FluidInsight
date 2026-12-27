# Fluid Insight
*Copyright (c) 2026 Jeremy Fonte*

## Overview

This app uses LangChain4j and LM Studio to provide a local AI system.  You can drag and drop multiple files, they're processed using RAG, and then you can run inference on them.

![screenshot](screenshot.jpg)

## Details

This is a Java Swing application using the MVC pattern to separate concerns.  I'm using LangChain4j's EasyRAG feature to process virtually any file with text in it and running an in-memory vector store.  Apache Tika does the actual text-processing behind the scenes, in LangChain4j.

Future improvements would include a more custom-tailored RAG system and possibly a more permanent vector store.