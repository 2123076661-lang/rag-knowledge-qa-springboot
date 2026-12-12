package com.rag.ragknowledgeqa;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.rag")
@MapperScan("com.rag.ragknowledgeqa.mapper")
public class RagKnowledgeQaApplication {
    public static void main(String[] args) {
        SpringApplication.run(RagKnowledgeQaApplication.class, args);
    }
}
