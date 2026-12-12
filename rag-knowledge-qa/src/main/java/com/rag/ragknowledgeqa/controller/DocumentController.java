package com.rag.ragknowledgeqa.controller;

import com.rag.ragknowledgeqa.entity.Document;
import com.rag.ragknowledgeqa.service.DocumentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/doc")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping("/add")
    public String addTest() {
        Document doc = new Document();
        doc.setFileName("test.txt");
        doc.setFilePath("/data/test.txt");
        doc.setStatus("待分片");
        boolean ok = documentService.saveDoc(doc);
        return ok ? "保存成功" : "保存失败";
    }
}