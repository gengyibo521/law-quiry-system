package com.gengyibo;

import com.gengyibo.AiService.VectorUpdateService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;

@SpringBootTest
class TestRagApplicationTests {
    @Autowired
    private VectorUpdateService vectorUpdateService;

    @Test
    void contextLoads() {
    }
    // 手动测试导入
    @Test
    void testImportData() throws IOException {
        // 明确指定 lawyerId = 1001
        String lawyerId = "1001";
        String filePath = "src/main/resources/static/耿一博.txt";

        // 调用服务时，必须传入 lawyerId
        vectorUpdateService.updateFileVector(lawyerId, "耿一博.txt", filePath);

        System.out.println("导入完成，请刷新 Pinecone 查看");
    }
    @Test
    void testUpdateFileVector() throws IOException {
        // 明确指定 lawyerId = 1001
        String lawyerId = "1001";
        String filePath = System.getProperty("user.dir") + "\\src\\main\\resources\\static\\6.txt";

        // 调用服务时，必须传入 lawyerId
        vectorUpdateService.updateFileVector(lawyerId, "6.txt", filePath);

        System.out.println("更新完成，请刷新 Pinecone 查看");
    }
}
