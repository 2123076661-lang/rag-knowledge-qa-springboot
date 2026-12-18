package com.rag.ragknowledgeqa.service;

import org.springframework.ai.chroma.vectorstore.ChromaVectorStore;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class VectorIngestService {

    private final ChromaVectorStore chromaVectorStore;

    public VectorIngestService(ChromaVectorStore chromaVectorStore) {
        this.chromaVectorStore = chromaVectorStore;
    }

    public void addChunkToVector(String chunkText, Long chunkId, Long documentId) {
        Document aiDoc = new Document(
                chunkText,
                Map.of(
                        "chunkId", String.valueOf(chunkId),
                        "docId", String.valueOf(documentId)
                )
        );
        chromaVectorStore.add(List.of(aiDoc));
    }
}