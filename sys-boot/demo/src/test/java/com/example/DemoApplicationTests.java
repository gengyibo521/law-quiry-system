package com.example;

import com.example.service.PineconeService;
import org.junit.jupiter.api.Test;
import org.openapitools.db_control.client.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class DemoApplicationTests {

    @Autowired
    private PineconeService pineconeService;

    @Test
    void contextLoads() {
        pineconeService.deleteVector("file_name", "7.txt");
    }
    @Test
    void createVector() throws org.openapitools.db_data.client.ApiException, ApiException {
        pineconeService.createVector("file_name", "7.txt", "是一个插入测试");
    }

}
