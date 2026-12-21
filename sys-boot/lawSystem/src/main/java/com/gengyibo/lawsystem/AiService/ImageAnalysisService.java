package com.gengyibo.lawsystem.AiService;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

@Service
public class ImageAnalysisService {

    @Value("${langchain4j.community.dashscope.streaming-vision-model.api-key}")
    private String apiKey;

    private static final String API_URL = "https://dashscope.aliyuncs.com/api/v1/services/aigc/multimodal-generation/generation";

    /**
     * 解析图片并流式输出结果
     * @param imageUrl 图片URL
     * @param message 用户问题
     * @return 流式输出的解析结果
     */
    public Flux<String> analyzeImage(String imageUrl, String message) {
        Sinks.Many<String> sink = Sinks.many().unicast().onBackpressureBuffer();

        // 启动异步线程处理请求
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                // 创建连接
                URL url = new URL(API_URL);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Authorization", "Bearer " + apiKey);
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setDoOutput(true);
                connection.setReadTimeout(120000); // 2分钟超时
                connection.setConnectTimeout(30000); // 30秒连接超时

                // 构建请求体
                JSONObject requestBody = new JSONObject();
                requestBody.put("model", "qwen3-vl-flash");
                requestBody.put("input", buildInput(imageUrl, message));
                requestBody.put("parameters", buildParameters());

                // 发送请求
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = requestBody.toString().getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }

                // 读取响应
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        String content = parseResponse(responseLine);
                        if (!content.isEmpty()) {
                            sink.tryEmitNext(content);
                        }
                    }
                }

                // 完成流
                sink.tryEmitComplete();

            } catch (Exception e) {
                System.err.println("图片解析错误: " + e.getMessage());
                sink.tryEmitNext("❌ 图片解析失败：" + e.getMessage());
                sink.tryEmitComplete();
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }).start();

        return sink.asFlux();
    }

    private JSONObject buildInput(String imageUrl, String message) {
        JSONObject input = new JSONObject();
        JSONArray messages = new JSONArray();
        
        JSONObject messageObj = new JSONObject();
        messageObj.put("role", "user");
        
        JSONArray content = new JSONArray();
        JSONObject imageContent = new JSONObject();
        imageContent.put("image", imageUrl);
        content.add(imageContent);
        
        JSONObject textContent = new JSONObject();
        textContent.put("text", message);
        content.add(textContent);
        
        messageObj.put("content", content);
        messages.add(messageObj);
        input.put("messages", messages);
        
        return input;
    }

    private JSONObject buildParameters() {
        JSONObject parameters = new JSONObject();
        parameters.put("result_format", "message");
        parameters.put("stream", true);
        return parameters;
    }

    private String parseResponse(String response) {
        if (response.startsWith("data: ")) {
            response = response.substring(6);
        }
        if (response.equals("[DONE]")) {
            return "";
        }
        try {
            JSONObject json = JSON.parseObject(response);
            if (json.containsKey("output")) {
                JSONObject output = json.getJSONObject("output");
                if (output.containsKey("choices")) {
                    JSONArray choices = output.getJSONArray("choices");
                    if (!choices.isEmpty()) {
                        JSONObject choice = choices.getJSONObject(0);
                        if (choice.containsKey("message")) {
                            JSONObject message = choice.getJSONObject("message");
                            if (message.containsKey("content")) {
                                JSONArray content = message.getJSONArray("content");
                                if (!content.isEmpty()) {
                                    JSONObject contentItem = content.getJSONObject(0);
                                    if (contentItem.containsKey("text")) {
                                        return contentItem.getString("text");
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            // 忽略解析错误
        }
        return "";
    }
}
