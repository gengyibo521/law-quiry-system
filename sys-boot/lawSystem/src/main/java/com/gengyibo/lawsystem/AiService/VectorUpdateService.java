package com.gengyibo.lawsystem.AiService;

// 省略已有import

import com.gengyibo.lawsystem.config.ragConfig.EmbeddingStoreYibo;
import com.google.protobuf.Struct;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import io.pinecone.clients.Index;
import io.pinecone.configs.PineconeConfig;
import io.pinecone.configs.PineconeConnection;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;


@Service
public class VectorUpdateService {
    // 省略已有属性

    @Autowired
    private EmbeddingStoreYibo embeddingStoreYibo;

    @Autowired
    private EmbeddingModel embeddingModel;

    @Value("${pinecone.api-key}")
    private String pineconeApiKey;

    @Value("${pinecone.index-name}")
    private String pineconeIndexName;

    @Value("${pinecone.environment}")
    private String pineconeEnvironment;

    /**
     * 改造后：新增指定律师的文件向量
     */
    @Transactional
    public void updateFileVector(String lawyerId, String filename, String filePath) throws IOException {
        System.out.println("🔄 开始更新【律师" + lawyerId + "】的文件向量：" + filename);
        // 1. 获取该律师的专属EmbeddingStore
        var embeddingStore = embeddingStoreYibo.createEmbeddingStore(lawyerId);
        // 2. 解析文档
        Document document = FileSystemDocumentLoader.loadDocument(filePath, new ApacheTikaDocumentParser());
        // 3. 元数据绑定律师ID（双层保障）
        Metadata metadata = new Metadata();
        metadata.put("file_name", filename);
        metadata.put("lawyer_id", lawyerId); // 元数据也标记，防止Namespace异常时的隔离兜底
        Document docWithMetadata = Document.from(document.text(), metadata);
        // 4. 写入专属向量库
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();
        ingestor.ingest(docWithMetadata);
        System.out.println(document.text());
        System.out.println("✅ 【律师" + lawyerId + "】的文件向量更新完成：" + filename);
    }

    /**
     * 改造后：删除指定律师的文件向量
     */
    public void deleteVector(String lawyerId, String filename) {
        try {
            String namespace = "lawyer-" + lawyerId;
            PineconeConfig config = new PineconeConfig(pineconeApiKey);
            config.setHost(System.getenv("PINECONE_HOST"));
            try (PineconeConnection connection = new PineconeConnection(config);
                 Index index = new Index(config, connection, pineconeIndexName)) {
                // 过滤条件：文件名 + 律师ID（双重过滤）
                Struct filter = Struct.newBuilder()
                        .putFields("file_name", com.google.protobuf.Value.newBuilder()
                                .setStructValue(Struct.newBuilder()
                                        .putFields("$eq", com.google.protobuf.Value.newBuilder()
                                                .setStringValue(filename)
                                                .build()))
                                .build())
                        .putFields("lawyer_id", com.google.protobuf.Value.newBuilder()
                                .setStructValue(Struct.newBuilder()
                                        .putFields("$eq", com.google.protobuf.Value.newBuilder()
                                                .setStringValue(lawyerId)
                                                .build()))
                                .build())
                        .build();
                index.deleteByFilter(filter, namespace); // 操作专属Namespace
                System.out.println("✅ 【律师" + lawyerId + "】的向量删除成功：" + filename);
            }
        } catch (Exception e) {
            System.err.println("❌ 删除向量失败：" + filename + " - " + e.getMessage());
            throw new RuntimeException("删除向量失败", e);
        }
    }

    /**
     * 新增：只根据文件名删除向量（在所有命名空间中）
     */
    public void deleteVectorByFilename(String lawyerId, String filename) {
        try {
            String namespace = "lawyer-" + lawyerId;
            PineconeConfig config = new PineconeConfig(pineconeApiKey);
            config.setHost(System.getenv("PINECONE_HOST"));
            try (PineconeConnection connection = new PineconeConnection(config);
                 Index index = new Index(config, connection, pineconeIndexName)) {
                // 过滤条件：只根据文件名
                Struct filter = Struct.newBuilder()
                        .putFields("file_name", com.google.protobuf.Value.newBuilder()
                                .setStructValue(Struct.newBuilder()
                                        .putFields("$eq", com.google.protobuf.Value.newBuilder()
                                                .setStringValue(filename)
                                                .build()))
                                .build())
                        .build();
                // 不指定namespace，将在所有命名空间中删除匹配的向量
                index.deleteByFilter(filter, namespace);
                System.out.println("✅ 只根据文件名删除向量成功：" + filename);
            }
        } catch (Exception e) {
            System.err.println("❌ 删除向量失败：" + filename + " - " + e.getMessage());
            throw new RuntimeException("删除向量失败", e);
        }
    }

}
