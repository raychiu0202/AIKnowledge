package cn.iocoder.aios.module.document.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * AI 标签提取服务
 * <p>
 * 调用 Ollama 本地大模型，根据文档标题和摘要智能推荐标签。
 * 使用 JDK 内置 HttpClient，无需额外依赖。
 */
@Service
@Slf4j
public class AiTagSuggestService {

    private static final String OLLAMA_URL = "http://127.0.0.1:11434";
    private static final String MODEL = "llama3.2:1b";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    /**
     * 根据文档标题和摘要推荐标签
     *
     * @param title   文档标题（必填）
     * @param summary 文档摘要（可选）
     * @param content 文档内容前 N 字（可选）
     * @return 推荐标签列表（3-5个）
     */
    public List<String> suggestTags(String title, String summary, String content) {
        if (title == null || title.isBlank()) {
            return Collections.emptyList();
        }

        try {
            // 构建 prompt
            String prompt = buildPrompt(title, summary, content);

            // 调用 Ollama API（非流式）
            String requestBody = """
                    {"model":"%s","messages":[{"role":"user","content":%s}],"stream":false}
                    """.formatted(MODEL, escapeJson(prompt));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(OLLAMA_URL + "/api/chat"))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(60))
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                log.warn("[suggestTags] Ollama 返回异常 status={}", response.statusCode());
                return Collections.emptyList();
            }

            // 解析响应
            String aiContent = parseOllamaResponse(response.body());
            if (aiContent == null || aiContent.isBlank()) {
                return Collections.emptyList();
            }

            // 提取标签
            return extractTags(aiContent);
        } catch (Exception e) {
            log.warn("[suggestTags] AI 标签推荐失败", e);
            return Collections.emptyList();
        }
    }

    private String buildPrompt(String title, String summary, String content) {
        StringBuilder sb = new StringBuilder();
        sb.append("Extract 3-5 short tags for this document. ");
        sb.append("Output ONLY tags separated by commas. Example: tag1,tag2,tag3\n\n");
        sb.append("Title: ").append(title).append("\n");
        if (summary != null && !summary.isBlank()) {
            sb.append("Summary: ").append(summary).append("\n");
        }
        if (content != null && !content.isBlank()) {
            String truncated = content.length() > 500 ? content.substring(0, 500) : content;
            sb.append("Content: ").append(truncated).append("\n");
        }
        sb.append("\nTags:");
        return sb.toString();
    }

    private String parseOllamaResponse(String responseBody) {
        // 简单解析 JSON，提取 message.content
        // 格式: {"message":{"role":"assistant","content":"..."},...}
        Pattern pattern = Pattern.compile("\"content\"\\s*:\\s*\"(.*?)(?<!\\\\)\"");
        Matcher matcher = pattern.matcher(responseBody);
        if (matcher.find()) {
            return unescapeJson(matcher.group(1));
        }
        return null;
    }

    private List<String> extractTags(String aiContent) {
        // 去除 markdown 标记和编号
        String cleaned = aiContent
                .replaceAll("```.*?```", "")
                .replaceAll("[#*`\\[\\]()]", "")
                .replaceAll("\\d+[.、)\\s:]+", "")
                .replaceAll("(?i)tags?:", "")
                .trim();

        // 按多种分隔符切分
        String[] parts = cleaned.split("[,，、;；\\n\\r\\s]+");

        List<String> tags = Arrays.stream(parts)
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .filter(s -> s.length() >= 2 && s.length() <= 30)
                .filter(s -> !s.matches("(?i)^(tag|label|here|are|the|following|none)$"))
                .distinct()
                .limit(5)
                .collect(Collectors.toList());

        // 如果只得到一个标签且较长（可能是拼接的），尝试按驼峰或下划线切分
        if (tags.size() == 1 && tags.get(0).length() > 8) {
            String single = tags.get(0);
            List<String> split = new ArrayList<>();
            // 按大写字母前切分（驼峰）
            for (String part : single.split("(?=[A-Z])")) {
                if (!part.isBlank() && part.length() >= 2) {
                    split.add(part);
                }
            }
            if (split.size() >= 2) {
                return split.stream().limit(5).collect(Collectors.toList());
            }
        }

        return tags;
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
}
