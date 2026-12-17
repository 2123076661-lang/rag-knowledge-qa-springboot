package com.rag.ragknowledgeqa.controller;

import com.rag.ragknowledgeqa.entity.Document;
import com.rag.ragknowledgeqa.entity.DocumentChunk;
import com.rag.ragknowledgeqa.service.DocumentChunkService;
import com.rag.ragknowledgeqa.service.DocumentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.util.UUID;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/doc")
public class DocumentController {

    private final DocumentService documentService;
    private final DocumentChunkService documentChunkService;

    public DocumentController(DocumentService documentService, DocumentChunkService documentChunkService) {
        this.documentService = documentService;
        this.documentChunkService = documentChunkService;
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

    @PostMapping("/split")
    public String splitDoc(Long docId) {
        try {
            Document doc = documentService.getById(docId);
            if (doc == null) {
                return "文档不存在";
            }
            String filePath = doc.getFilePath();
            StringBuilder text = new StringBuilder();
            // 指定 UTF-8 读取
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    text.append(line).append("\n");
                }
            }
            String content = text.toString();
            // 重点：剔除空字符 0x00
            content = content.replace("\0", "");

            int chunkSize = 300;
            int overlap = 50;
            int start = 0;
            while (start < content.length()) {
                int end = Math.min(start + chunkSize, content.length());
                String chunkText = content.substring(start, end);
                DocumentChunk chunk = new DocumentChunk();
                chunk.setDocumentId(docId);
                chunk.setContent(chunkText);
                documentChunkService.saveChunk(chunk);
                start = start + chunkSize - overlap;
            }
            doc.setStatus("已分片");
            documentService.updateById(doc);
            return "分片完成";
        } catch (Exception e) {
            e.printStackTrace();
            return "失败：" + e.getMessage();
        }
    }
}