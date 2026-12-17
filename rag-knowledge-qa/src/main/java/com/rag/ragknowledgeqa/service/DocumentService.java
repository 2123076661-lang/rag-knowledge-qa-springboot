package com.rag.ragknowledgeqa.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.rag.ragknowledgeqa.entity.Document;

public interface DocumentService extends IService<Document> {
    boolean saveDoc(Document document);

}