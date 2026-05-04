package cn.iocoder.aios.module.search.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 搜索 RAG 服务
 * <p>
 * 基于搜索结果（含语义检索的文档分块内容），调用 Ollama 生成 AI 回答。
 * 使用 JDK 内置 HttpClient，无需额外依赖。
 */
@Service
@Slf4j
public class SearchRagService {

    private static final String OLLAMA_URL = "http://127.0.0.1:11434";
    private static final String MODEL = "llama3.2:1b";

    /** 每篇文档/分块的最大上下文字符数 */
    private static final int MAX_CONTEXT_CHARS = 2000;
    /** 最多传入的文档/分块数 */
    private static final int MAX_DOCS = 5;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    /**
     * 基于搜索结果生成 AI 回答
     *
     * @param keyword 搜索关键词/问题
     * @param docs    搜索到的文档内容列表（标题+摘要 或 分块内容）
     * @return AI 回答，如果生成失败返回 null
     */
    public String generateAnswer(String keyword, List<String> docs) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        if (docs == null || docs.isEmpty()) {
            return null;
        }

        try {
            String prompt = buildPrompt(keyword, docs);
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
                log.warn("[generateAnswer] Ollama 返回异常 status={}", response.statusCode());
                return null;
            }

            return parseOllamaResponse(response.body());
        } catch (Exception e) {
            log.warn("[generateAnswer] AI 回答生成失败", e);
            return null;
        }
    }

    private String buildPrompt(String keyword, List<String> docs) {
        StringBuilder sb = new StringBuilder();
        sb.append("根据以下参考资料，回答用户的问题。");
        sb.append("请用中文回答，条理清晰。如果参考资料中没有相关信息，请说明。\n\n");
        sb.append("用户问题：").append(keyword).append("\n\n");
        sb.append("参考资料：\n");

        int limit = Math.min(docs.size(), MAX_DOCS);
        for (int i = 0; i < limit; i++) {
            String doc = docs.get(i);
            if (doc.length() > MAX_CONTEXT_CHARS) {
                doc = doc.substring(0, MAX_CONTEXT_CHARS) + "...";
            }
            sb.append(i + 1).append(". ").append(doc).append("\n");
        }

        sb.append("\n回答：");
        return sb.toString();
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

}
