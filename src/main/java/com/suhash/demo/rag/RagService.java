package com.suhash.demo.rag;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Service;

/**
 * Demo RAG service. Documents are kept in memory and answers are stubbed:
 * wire a Spring AI ChatClient and a real vector store (e.g. pgvector)
 * to turn this into a working retrieval pipeline.
 */
@Service
public class RagService {

    private final List<String> documents = new CopyOnWriteArrayList<>();

    public void index(String document) {
        if (document != null && !document.isBlank()) {
            documents.add(document.strip());
        }
    }

    public int documentCount() {
        return documents.size();
    }

    public String ask(String question) {
        if (question == null || question.isBlank()) {
            return "Please provide a question.";
        }
        // TODO: retrieve relevant chunks from a vector store and call an LLM.
        return "Demo stub: indexed " + documents.size()
                + " document(s); LLM answering is not wired up in this demo.";
    }
}
