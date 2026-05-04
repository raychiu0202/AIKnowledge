package cn.iocoder.aios.module.search.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Embedding 服务
 * <p>
 * 调用 Ollama embedding API（nomic-embed-text），生成 768 维向量。
 */
@Service
@Slf4j
public class EmbeddingService {

    private static final String OLLAMA_URL = "http://127.0.0.1:11434";
    private static final String MODEL = "nomic-embed-text";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 生成单条文本的向量
     *
     * @param text 输入文本
     * @return 768 维 float 数组，失败返回 null
     */
    public float[] embed(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        // 截断过长文本
        if (text.length() > 8000) {
            text = text.substring(0, 8000);
        }

        try {
            String requestBody = objectMapper.writeValueAsString(
                    new EmbedRequest(MODEL, text));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(OLLAMA_URL + "/api/embed"))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(60))
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                log.warn("[embed] Ollama 返回异常 status={}", response.statusCode());
                return null;
            }

            return parseEmbeddingResponse(response.body());
        } catch (Exception e) {
            log.warn("[embed] 向量生成失败: {}", e.getMessage());
            return null;
        }
    }

    private float[] parseEmbeddingResponse(String body) {
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode embeddings = root.get("embeddings");
            if (embeddings != null && embeddings.isArray() && !embeddings.isEmpty()) {
                JsonNode firstEmbedding = embeddings.get(0);
                float[] vector = new float[firstEmbedding.size()];
                for (int i = 0; i < firstEmbedding.size(); i++) {
                    vector[i] = (float) firstEmbedding.get(i).asDouble();
                }
                return vector;
            }
            // 兼容旧版 Ollama API（返回 "embedding" 而非 "embeddings"）
            JsonNode embedding = root.get("embedding");
            if (embedding != null && embedding.isArray()) {
                float[] vector = new float[embedding.size()];
                for (int i = 0; i < embedding.size(); i++) {
                    vector[i] = (float) embedding.get(i).asDouble();
                }
                return vector;
            }
            log.warn("[embed] 无法解析 Ollama 响应: {}", body.substring(0, Math.min(200, body.length())));
            return null;
        } catch (Exception e) {
            log.warn("[embed] 解析响应失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Ollama embed API 请求体
     */
    public record EmbedRequest(String model, String input) {}

}
