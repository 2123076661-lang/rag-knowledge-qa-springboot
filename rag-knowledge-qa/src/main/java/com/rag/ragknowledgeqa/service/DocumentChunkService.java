package com.rag.ragknowledgeqa.service;

import com.rag.ragknowledgeqa.entity.DocumentChunk;

public interface DocumentChunkService {
    boolean saveChunk(DocumentChunk chunk);
}