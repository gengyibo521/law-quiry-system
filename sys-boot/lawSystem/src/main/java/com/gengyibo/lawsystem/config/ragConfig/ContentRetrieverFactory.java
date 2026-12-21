package com.gengyibo.lawsystem.config.ragConfig;

import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ContentRetrieverFactory {

    @Autowired
    private EmbeddingModel embeddingModel;
    @Autowired
    private EmbeddingStoreYibo embeddingStoreYibo;

    // 为指定律师创建专属ContentRetriever
    public ContentRetriever createRetriever(String lawyerId) {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStoreYibo.createEmbeddingStore(lawyerId))
                .maxResults(5)
                .minScore(0.6)
                .build();
    }
}
