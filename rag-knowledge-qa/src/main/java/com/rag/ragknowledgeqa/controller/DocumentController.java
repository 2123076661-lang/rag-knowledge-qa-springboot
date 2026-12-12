package com.rag.ragknowledgeqa.controller;

import com.rag.ragknowledgeqa.entity.Document;
import com.rag.ragknowledgeqa.service.DocumentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.UUID;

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

    @PostMapping("/upload")
    public String uploadFile(MultipartFile file) {
        if (file.isEmpty()) {
            return "文件为空";
        }
        String originalName = file.getOriginalFilename();
        String saveName = UUID.randomUUID() + "_" + originalName;
        String savePath = "D:/gitcode/rag-upload/" + saveName;

        try {
            file.transferTo(new File(savePath));
            Document doc = new Document();
            doc.setFileName(originalName);
            doc.setFilePath(savePath);
            doc.setStatus("待分片");
            documentService.saveDoc(doc);
            return "上传成功，文件：" + originalName;
        } catch (Exception e) {
            e.printStackTrace();
            return "上传失败：" + e.getMessage();
        }
    }
}