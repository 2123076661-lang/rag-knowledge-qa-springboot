package com.rag.ragknowledgeqa.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Service
public class QaService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public QaService(ChatClient.Builder builder, VectorStore vectorStore) {
        this.chatClient = builder.build();
        this.vectorStore = vectorStore;
    }

    public String ask(String question, int topK) {
        SearchRequest request = SearchRequest.builder()
                .query(question)
                .topK(topK)
                .similarityThreshold(0.5)
                .build();
        List<Document> chunkList = vectorStore.similaritySearch(request);

        String context = chunkList.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n"));

        System.out.println("====召回上下文====");
        System.out.println(context);
        System.out.println("====用户提问====");
        System.out.println(question);

        // ✅ 核心加固：上下文为空直接返回，不传给大模型
        if (context.isBlank()) {
            return "知识库中没有找到相关内容";
        }

        String prompt = """
                你是知识库问答助手，必须严格遵守以下规则：
                1. 只能使用【上下文】中提供的文档内容回答用户问题。
                2. 如果上下文不存在和问题相关的信息，直接回复：知识库中没有找到相关内容。
                3. 禁止使用大模型自身的训练知识，禁止编造、脑补任何不在上下文中的信息。

                上下文：
                {context}
                用户问题：{question}
                """;

        return chatClient.prompt()
                .user(u -> u.text(prompt)
                        .param("context", context)
                        .param("question", question))
                .call()
                .content();
    }

    // 在 QaService 里面追加这个方法
    public void askStream(String question, int topK, Consumer<String> onChunk) {
        SearchRequest request = SearchRequest.builder()
                .query(question)
                .topK(topK)
                .similarityThreshold(0.5)
                .build();
        List<Document> chunkList = vectorStore.similaritySearch(request);

        String context = chunkList.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n"));

        System.out.println("====流式召回上下文====");
        System.out.println(context);
        System.out.println("====用户提问====");
        System.out.println(question);

        if (context.isBlank()) {
            onChunk.accept("知识库中没有找到相关内容");
            return;
        }

        String prompt = """
            你是知识库问答助手，必须严格遵守以下规则：
            1. 只能使用【上下文】中提供的文档内容回答用户问题。
            2. 如果上下文不存在和问题相关的信息，直接回复：知识库中没有找到相关内容。
            3. 禁止使用大模型自身的训练知识，禁止编造、脑补任何不在上下文中的信息。

            上下文：
            {context}
            用户问题：{question}
            """;

        chatClient.prompt()
                .user(u -> u.text(prompt)
                        .param("context", context)
                        .param("question", question))
                .stream()
                .content()
                .subscribe(onChunk);
    }
}