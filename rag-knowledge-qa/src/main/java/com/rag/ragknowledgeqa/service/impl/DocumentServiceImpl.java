package com.rag.ragknowledgeqa.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.rag.ragknowledgeqa.entity.Document;
import com.rag.ragknowledgeqa.mapper.DocumentMapper;
import com.rag.ragknowledgeqa.service.DocumentService;
import org.springframework.stereotype.Service;

@Service
public class DocumentServiceImpl extends ServiceImpl<DocumentMapper, Document> implements DocumentService {

    private final DocumentMapper documentMapper;

    public DocumentServiceImpl(DocumentMapper documentMapper) {
        this.documentMapper = documentMapper;
    }

    @Override
    public boolean saveDoc(Document document) {
        return documentMapper.insert(document) > 0;
    }
}