package com.example.service;

import io.pinecone.clients.Pinecone;
import io.pinecone.configs.PineconeConfig;
import io.pinecone.configs.PineconeConnection;
import org.openapitools.db_control.client.model.CreateIndexForModelRequest;
import org.openapitools.db_control.client.model.CreateIndexForModelRequestEmbed;
import org.openapitools.db_control.client.model.IndexModel;
import org.openapitools.db_data.client.ApiException;
import org.springframework.stereotype.Service;
import com.google.protobuf.Struct;
import com.google.protobuf.Value;
import io.pinecone.clients.Index;
import io.pinecone.configs.PineconeConfig;
import io.pinecone.configs.PineconeConnection;

import java.util.*;

@Service
public class PineconeService {

    public void deleteVector(String genre, String filename) {
        System.out.println("删除向量：" + genre + " - " + filename);
        // 删除向量
        PineconeConfig config = new PineconeConfig(System.getenv("PINECONE_API_KEY"));
        config.setHost(System.getenv("PINECONE_HOST"));

        PineconeConnection connection = new PineconeConnection(config);

        Index index = new Index(config, connection, "law-system");
        Struct filter = Struct.newBuilder()
                .putFields(genre, Value.newBuilder()
                        .setStructValue(Struct.newBuilder()
                                .putFields("$eq", Value.newBuilder()
                                        .setStringValue(filename)
                                        .build()))
                        .build())
                .build();
        index.deleteByFilter(filter,"law-namespace");
    }

    //新增
    public void createVector(String genre, String filename, String content) throws org.openapitools.db_control.client.ApiException, ApiException {
        System.out.println("新增向量：" + genre + " - " + filename);
        System.out.println("    vec: " + content);
        PineconeConfig config = new PineconeConfig(System.getenv("PINECONE_API_KEY"));
//        config.setHost(System.getenv("PINECONE_HOST"));
        config.setHost(System.getenv("PINECONE_HOST"));
        config.setTLSEnabled(true);
        config.setSourceTag("pinecone-java-client");
        config.setProxyConfig(null);
//        config.setCustomOkHttpClient(null);
        PineconeConnection connection = new PineconeConnection(config);

        Index index = new Index(config, connection, "law-system");
        ArrayList<Map<String, String>> upsertRecords = new ArrayList<>();

        HashMap<String, String> record1 = new HashMap<>();
        record1.put("_id", "rec1");
        record1.put("category", "digestive system");
        record1.put("chunk_text", "Apples are a great source of dietary fiber, which supports digestion and helps maintain a healthy gut.");

        HashMap<String, String> record2 = new HashMap<>();
        record2.put("_id", "rec2");
        record2.put("category", "cultivation");
        record2.put("chunk_text", "Apples originated in Central Asia and have been cultivated for thousands of years, with over 7,500 varieties available today.");

        upsertRecords.add(record1);
        upsertRecords.add(record2);

        index.upsertRecords("law-namespace", upsertRecords);
        System.out.println("    ✅ 向量新增成功");
//        Pinecone pc = new Pinecone.Builder("REPLACE_WITH_ENV_VALUE").build();
//        String indexName = "law-system";
//        String region = "us-east-1";
//        String cloud = "aws";
//        String deletionProtection = "false";
//        HashMap<String, String> filedMap = new HashMap<>();
//        filedMap.put(genre, filename);
//        filedMap.put("text_segment", content);
//        CreateIndexForModelRequestEmbed embed = new CreateIndexForModelRequestEmbed()
//                .model("llama-text-embed-v2")
//                .fieldMap(filedMap);
//        IndexModel index = pc.createIndexForModel(
//               indexName,cloud,region,embed,deletionProtection,filedMap
//        );
//
//        System.out.println("    ✅ 向量新增成功");
    }
}
