package com.example.service.impl;

import com.example.service.AiService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.HttpEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

@Service
public class AiServiceImpl implements AiService {

    private static final String DEEPSEEK_API_URL = "https://api.deepseek.com/v1/chat/completions";
    private static final String API_KEY = "sk-cfdb6e7112ef4f5fb9d1d061ad7b0a3d";

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public String chat(String message) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "deepseek-chat");
            requestBody.put("messages", new Object[]{
                new HashMap<String, String>() {{ put("role", "user"); put("content", message); }}
            });
            requestBody.put("temperature", 0.7);

            // 设置HTTP头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + API_KEY);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            Map<String, Object> response = restTemplate.postForObject(
                DEEPSEEK_API_URL,
                entity,
                Map.class
            );

            if (response != null) {
                // 检查是否有错误
                if (response.containsKey("error")) {
                    Object error = response.get("error");
                    if (error instanceof Map) {
                        Map<?, ?> errorMap = (Map<?, ?>) error;
                        String errorMessage = errorMap.get("message") != null ? errorMap.get("message").toString() : "API调用失败";
                        return "错误: " + errorMessage;
                    }
                    return "错误: " + error.toString();
                }

                // 处理正常响应
                if (response.containsKey("choices")) {
                    Object choices = response.get("choices");
                    if (choices instanceof List) {
                        List<?> choicesList = (List<?>) choices;
                        if (!choicesList.isEmpty()) {
                            Object firstChoice = choicesList.get(0);
                            if (firstChoice instanceof Map) {
                                Map<?, ?> choiceMap = (Map<?, ?>) firstChoice;
                                if (choiceMap.containsKey("message")) {
                                    Object messageObj = choiceMap.get("message");
                                    if (messageObj instanceof Map) {
                                        Map<?, ?> messageMap = (Map<?, ?>) messageObj;
                                        if (messageMap.containsKey("content")) {
                                            return messageMap.get("content").toString();
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            return "抱歉，无法获取AI响应。";
        } catch (Exception e) {
            // 捕获所有异常并返回友好的错误信息
            return "错误: " + e.getMessage();
        }
    }
}
