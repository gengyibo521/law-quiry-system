package com.gengyibo;

import dev.langchain4j.data.document.Document;
//import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;

import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.tika.ApacheTikaDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class RAGTest {

    @Test
    public void test01() {
        System.out.println("hello world");
        Document document = FileSystemDocumentLoader.loadDocument("src/main/resources/static/test01.txt");
        System.out.println(document.text());
    }

    @Test
    public void test02() {
        System.out.println("hello world");
        ApacheTikaDocumentParser parser = new ApacheTikaDocumentParser();
        Document document = FileSystemDocumentLoader.loadDocument("src/main/resources/static/test01.txt", parser);
//        System.out.println(document.text());
        DocumentByParagraphSplitter splitter = new DocumentByParagraphSplitter(100, 30);
        List<TextSegment> segments = splitter.split(document);
        System.out.println(segments.size());
    }

    @Test
    public void test03() {
        ApacheTikaDocumentParser parser = new ApacheTikaDocumentParser();
        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
        Document document = FileSystemDocumentLoader.loadDocument("src/main/resources/static/test01.txt", parser);
////        System.out.println(document.text());
//        DocumentByParagraphSplitter splitter = new DocumentByParagraphSplitter(100, 30);
//        List<TextSegment> segments = splitter.split(document);

        // 向 embeddingStore 中添加数据，添加数据时，会自动将数据进行分段，并使用轻量级的向量模型生成 embedding
//        EmbeddingStoreIngestor.ingest(document, embeddingStore);
        EmbeddingStoreIngestor.builder()
                        .embeddingStore(embeddingStore)
                                .documentSplitter(new DocumentByParagraphSplitter(100, 30))
                                        .build()
                                                .ingest( document);
        System.out.println(embeddingStore);

    }



}
