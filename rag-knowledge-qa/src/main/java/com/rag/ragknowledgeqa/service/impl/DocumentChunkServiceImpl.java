package com.rag.ragknowledgeqa.service.impl;

import com.rag.ragknowledgeqa.entity.DocumentChunk;
import com.rag.ragknowledgeqa.mapper.DocumentChunkMapper;
import com.rag.ragknowledgeqa.service.DocumentChunkService;
import org.springframework.stereotype.Service;

@Service
public class DocumentChunkServiceImpl implements DocumentChunkService {

    private final DocumentChunkMapper chunkMapper;

    public DocumentChunkServiceImpl(DocumentChunkMapper chunkMapper) {
        this.chunkMapper = chunkMapper;
    }

    @Override
    public boolean saveChunk(DocumentChunk chunk) {
        return chunkMapper.insert(chunk) > 0;
    }
}