package com.gengyibo.lawsystem.config.ragConfig;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pinecone.PineconeEmbeddingStore;
import dev.langchain4j.store.embedding.pinecone.PineconeServerlessIndexConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class EmbeddingStoreYibo {

    @Value("${pinecone.api-key}")
    private String pineconeApiKey;
    @Value("${pinecone.index-name}")
    private String pineconeIndexName;
    @Value("${pinecone.environment}")
    private String pineconeEnvironment;

    @Value("${pinecone.namespace-prefix}") // 新增Namespace前缀配置
    private String namespacePrefix;

    @Autowired
    private EmbeddingModel embeddingModel;

    // 动态创建指定律师的EmbeddingStore
    public EmbeddingStore<TextSegment> createEmbeddingStore(String lawyerId) {
        // 生成专属Namespace：lawyer-1001、lawyer-1002...
        String namespace = namespacePrefix + lawyerId;
        return PineconeEmbeddingStore.builder()
                .apiKey(pineconeApiKey)
                .nameSpace(namespace)
                .index(pineconeIndexName)
                .createIndex(PineconeServerlessIndexConfig.builder()
                        .cloud("AWS")
                        .region(pineconeEnvironment)
                        .dimension(embeddingModel.dimension())
                        .build())
                .build();
    }
}
