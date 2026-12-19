package com.rag.ragknowledgeqa.controller;

import com.rag.ragknowledgeqa.service.QaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

@RestController
@RequestMapping("/qa")
public class QaController {

    private final QaService qaService;

    public QaController(QaService qaService) {
        this.qaService = qaService;
    }

    /**
     * RAG严格模式问答（普通一次性返回）
     */
    @GetMapping("/ask")
    public String ask(
            @RequestParam String question,
            @RequestParam(defaultValue = "3") int topK
    ) {
        return qaService.ask(question, topK);
    }

    @GetMapping("/ask/stream")
    public SseEmitter askStream(
            @RequestParam String question,
            @RequestParam(defaultValue = "3") int topK
    ) {
        SseEmitter emitter = new SseEmitter(30000L); // 超时 30s
        try {
            qaService.askStream(question, topK, chunk -> {
                try {
                    emitter.send(SseEmitter.event().data(chunk));
                } catch (IOException e) {
                    emitter.completeWithError(e);
                }
            });
            emitter.onCompletion(() -> {});
            emitter.onTimeout(() -> emitter.complete());
        } catch (Exception e) {
            emitter.completeWithError(e);
        }
        return emitter;
    }
}