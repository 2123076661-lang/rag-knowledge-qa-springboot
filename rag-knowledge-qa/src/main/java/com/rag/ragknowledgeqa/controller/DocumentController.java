package com.rag.ragknowledgeqa.controller;

import com.rag.ragknowledgeqa.entity.Document;
import com.rag.ragknowledgeqa.entity.DocumentChunk;
import com.rag.ragknowledgeqa.service.DocumentChunkService;
import com.rag.ragknowledgeqa.service.DocumentService;
import com.rag.ragknowledgeqa.service.VectorIngestService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chroma.vectorstore.ChromaVectorStore;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/doc")
public class DocumentController {

    private static final Logger log = LoggerFactory.getLogger(DocumentController.class);

    private final DocumentService documentService;
    private final DocumentChunkService documentChunkService;
    private final VectorIngestService vectorIngestService;
    private final ChromaVectorStore chromaVectorStore;

    public DocumentController(DocumentService documentService,
                              DocumentChunkService documentChunkService,
                              VectorIngestService vectorIngestService,
                              ChromaVectorStore chromaVectorStore) {
        this.documentService = documentService;
        this.documentChunkService = documentChunkService;
        this.vectorIngestService = vectorIngestService;
        this.chromaVectorStore = chromaVectorStore;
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
            log.error("上传文件异常", e);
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
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    text.append(line).append("\n");
                }
            }
            String content = text.toString();
            // 剔除空字符
            content = content.replace("\0", "");
            log.info("===== 读取完整文档内容 =====\n{}", content);

            int chunkSize = 300;
            int overlap = 50;
            int start = 0;
            while (start < content.length()) {
                int end = Math.min(start + chunkSize, content.length());
                String chunkText = content.substring(start, end);
                log.info("===== 分片内容 ====\n{}", chunkText);

                DocumentChunk chunk = new DocumentChunk();
                chunk.setDocumentId(docId);
                chunk.setContent(chunkText);
                documentChunkService.saveChunk(chunk);
                vectorIngestService.addChunkToVector(chunkText, chunk.getId(), docId);

                start = start + chunkSize - overlap;
            }
            doc.setStatus("已分片");
            documentService.updateById(doc);
            return "分片+向量化入库完成";
        } catch (Exception e) {
            log.error("分片处理异常", e);
            return "失败：" + e.getMessage();
        }
    }

    @GetMapping("/retrieve")
    public List<org.springframework.ai.document.Document> retrieveChunk(String query, Integer topK) {
        if (topK == null || topK <= 0) {
            topK = 3;
        }
        SearchRequest request = SearchRequest.builder()
                .query(query)
                .topK(topK)
                .build();
        return chromaVectorStore.similaritySearch(request);
    }
}