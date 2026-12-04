package org.example.supportassistantspringai.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KnowledgeBaseService {

    private final VectorStore vectorStore;

    public KnowledgeBaseService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void ingest() {
        TextReader reader1 = new TextReader(new ClassPathResource("knowledge/refund-policy.txt"));

        vectorStore.add(reader1.read());

        TextReader reader2 = new TextReader(new ClassPathResource("knowledge/refund-policy.txt"));

        vectorStore.add(reader2.read());

        TextReader reader3 = new TextReader(new ClassPathResource("knowledge/refund-policy.txt"));

        vectorStore.add(reader3.read());
    }


    public List<Document> search(String question) {
        SearchRequest request = SearchRequest.builder()
                .query(question)
                .topK(1)
                .build();

        return vectorStore.similaritySearch(request);
    }
}