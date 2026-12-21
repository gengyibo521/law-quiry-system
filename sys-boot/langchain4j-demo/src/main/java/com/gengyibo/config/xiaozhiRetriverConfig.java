package com.gengyibo.config;

import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.onnx.HuggingFaceTokenCountEstimator;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
public class xiaozhiRetriverConfig {

    @Bean
    ContentRetriever contentRetrieverXiazhi(){
        //使用文档解析器解析文档
        ApacheTikaDocumentParser parser = new ApacheTikaDocumentParser();
        // 只加载实际存在的文件
        Document document01 = FileSystemDocumentLoader.loadDocument(
                "src/main/resources/static/医院信息.md",
                parser
        );
        Document document02 = FileSystemDocumentLoader.loadDocument(
                "src/main/resources/static/科室信息.md",
                parser
        );
        Document document03 = FileSystemDocumentLoader.loadDocument(
                "src/main/resources/static/神经内科.md",
                parser
        );
        List<Document> documents = Arrays.asList(document01, document02, document03);
        //使用内存向量存储
        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
        //创建文本分割器
//        DocumentByParagraphSplitter splitter = new DocumentByParagraphSplitter(
//                100,10
//        );
        //使用EmbeddingStoreIngestor将文档分割，向量化，并保存到内存向量存储中
        EmbeddingStoreIngestor.builder()
//                .documentSplitter(splitter)
                .embeddingStore(embeddingStore)
                .build()
                .ingest(documents);

        return EmbeddingStoreContentRetriever.from(embeddingStore);
    }
}
