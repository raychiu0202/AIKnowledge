package cn.iocoder.aios.server.service;

import cn.iocoder.aios.module.graph.service.GraphService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 图谱实体提取服务
 *
 * 使用 LLM（Ollama）从文档内容中自动提取实体（PERSON/DEPARTMENT/CONCEPT），
 * 并创建对应的图谱节点和关系。
 *
 * 复用 AiTagSuggestService 的 Ollama HTTP 调用模式。
 */
@Service
@Slf4j
@ConditionalOnProperty(name = "aios.graph.entity-extraction.enabled", havingValue = "true", matchIfMissing = false)
public class GraphEntityExtractionService {

    private static final String OLLAMA_URL = "http://127.0.0.1:11434";
    private static final String MODEL = "llama3.2:1b";
    private static final int MAX_CONTENT_LENGTH = 3000;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Resource
    private GraphService graphService;

    /**
     * 从文档内容提取实体并保存到图谱
     *
     * @param docId    文档ID
     * @param title    文档标题
     * @param content  文档内容
     */
    public void extractAndSave(Long docId, String title, String content) {
        if (title == null || title.isBlank()) {
            return;
        }

        try {
            List<ExtractedEntity> entities = extractEntities(title, content);
            if (entities.isEmpty()) {
                log.debug("[extractAndSave][未提取到实体，docId={}]", docId);
                return;
            }

            // 清理旧的实体关系（MENTIONS/AUTHORED/BELONGS_TO）
            graphService.deleteRelationsByEntity("DOCUMENT", docId, "MENTIONS");
            graphService.deleteRelationsByEntity("DOCUMENT", docId, "AUTHORED");

            for (ExtractedEntity entity : entities) {
                // 生成稳定的 entityId（基于名称哈希，避免重复创建）
                long entityId = Math.abs(entity.name.hashCode() % 100000000L);

                // 创建实体节点
                graphService.createOrUpdateNode(
                        entity.type, entityId, entity.name,
                        "{\"source\":\"auto_extract\",\"confidence\":" + entity.confidence + "}"
                );

                // 确定关系类型
                String relationType = getRelationType(entity.type);

                // 创建关系：DOCUMENT → 实体
                graphService.createRelation(
                        "DOCUMENT", docId,
                        entity.type, entityId,
                        relationType, entity.confidence, null
                );
            }

            log.info("[extractAndSave][实体提取完成，docId={}, entities={}]",
                    docId, entities.size());
        } catch (Exception e) {
            log.warn("[extractAndSave][实体提取失败，docId={}, error={}]", docId, e.getMessage());
        }
    }

    /**
     * 调用 LLM 提取实体
     */
    private List<ExtractedEntity> extractEntities(String title, String content) {
        try {
            String prompt = buildPrompt(title, content);

            String requestBody = """
                    {"model":"%s","messages":[{"role":"user","content":%s}],"stream":false}
                    """.formatted(MODEL, escapeJson(prompt));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(OLLAMA_URL + "/api/chat"))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(90))
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                log.warn("[extractEntities] Ollama 返回异常 status={}", response.statusCode());
                return Collections.emptyList();
            }

            String aiContent = parseOllamaResponse(response.body());
            if (aiContent == null || aiContent.isBlank()) {
                return Collections.emptyList();
            }

            return parseEntities(aiContent);
        } catch (Exception e) {
            log.debug("[extractEntities] LLM 调用失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private String buildPrompt(String title, String content) {
        StringBuilder sb = new StringBuilder();
        sb.append("从以下文档中提取实体，输出JSON数组。每个实体包含type和name字段。\n");
        sb.append("支持的type：PERSON（人物姓名）、DEPARTMENT（部门/机构名称）、CONCEPT（核心概念/术语）\n");
        sb.append("输出格式：[{\"type\":\"PERSON\",\"name\":\"张三\"},{\"type\":\"CONCEPT\",\"name\":\"机器学习\"}]\n");
        sb.append("仅输出JSON数组，不要其他内容。如果没有实体，输出 []\n\n");
        sb.append("标题：").append(title).append("\n");
        if (content != null && !content.isBlank()) {
            String truncated = content.length() > MAX_CONTENT_LENGTH
                    ? content.substring(0, MAX_CONTENT_LENGTH) : content;
            sb.append("内容：").append(truncated).append("\n");
        }
        return sb.toString();
    }

    /**
     * 解析 LLM 返回的实体列表
     */
    private List<ExtractedEntity> parseEntities(String aiContent) {
        List<ExtractedEntity> result = new ArrayList<>();

        // 尝试提取 JSON 数组部分
        String json = extractJsonArray(aiContent);
        if (json == null) {
            return result;
        }

        try {
            List<Map<String, String>> rawList = objectMapper.readValue(json,
                    new TypeReference<List<Map<String, String>>>() {});

            Set<String> validTypes = Set.of("PERSON", "DEPARTMENT", "CONCEPT");

            for (Map<String, String> item : rawList) {
                String type = item.get("type");
                String name = item.get("name");
                if (type != null && name != null && validTypes.contains(type)
                        && !name.isBlank() && name.length() <= 50) {
                    result.add(new ExtractedEntity(type, name.trim(), 0.8));
                }
            }
        } catch (Exception e) {
            log.debug("[parseEntities] JSON解析失败，尝试正则提取: {}", e.getMessage());
            // 降级：尝试正则匹配
            result.addAll(extractEntitiesByRegex(aiContent));
        }

        // 去重
        Map<String, ExtractedEntity> uniqueMap = new LinkedHashMap<>();
        for (ExtractedEntity entity : result) {
            uniqueMap.put(entity.type + ":" + entity.name, entity);
        }

        return new ArrayList<>(uniqueMap.values());
    }

    /**
     * 从文本中提取 JSON 数组
     */
    private String extractJsonArray(String text) {
        // 找到第一个 [ 和最后一个 ]
        int start = text.indexOf('[');
        int end = text.lastIndexOf(']');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return null;
    }

    /**
     * 降级：正则提取实体
     */
    private List<ExtractedEntity> extractEntitiesByRegex(String text) {
        List<ExtractedEntity> result = new ArrayList<>();
        Pattern pattern = Pattern.compile("\"type\"\\s*:\\s*\"(PERSON|DEPARTMENT|CONCEPT)\"\\s*,\\s*\"name\"\\s*:\\s*\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            String type = matcher.group(1);
            String name = matcher.group(2).trim();
            if (!name.isBlank() && name.length() <= 50) {
                result.add(new ExtractedEntity(type, name, 0.6));
            }
        }
        return result;
    }

    private String getRelationType(String entityType) {
        return switch (entityType) {
            case "PERSON" -> "AUTHORED";
            case "DEPARTMENT" -> "BELONGS_TO";
            case "CONCEPT" -> "MENTIONS";
            default -> "MENTIONS";
        };
    }

    private String parseOllamaResponse(String responseBody) {
        Pattern pattern = Pattern.compile("\"content\"\\s*:\\s*\"(.*?)(?<!\\\\)\"");
        Matcher matcher = pattern.matcher(responseBody);
        if (matcher.find()) {
            return unescapeJson(matcher.group(1));
        }
        return null;
    }

    private String escapeJson(String text) {
        return "\"" + text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t")
                + "\"";
    }

    private String unescapeJson(String text) {
        return text
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }

    /**
     * 提取的实体
     */
    private record ExtractedEntity(String type, String name, double confidence) {}

}
