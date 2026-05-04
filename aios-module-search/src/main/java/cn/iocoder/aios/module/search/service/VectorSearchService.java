package cn.iocoder.aios.module.search.service;

import cn.iocoder.aios.module.search.entity.DocChunkDO;
import cn.iocoder.aios.module.search.repository.DocChunkMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 向量检索服务
 * <p>
 * 对查询文本生成 embedding，与已向量化的文档分块计算余弦相似度，返回 top-K 结果。
 * 使用 Caffeine LRU 缓存，避免全量加载所有向量到内存。
 */
@Service
@Slf4j
public class VectorSearchService {

    private static final int DEFAULT_TOP_K = 5;
    private static final double SIMILARITY_THRESHOLD = 0.3;
    private static final int MAX_CACHE_SIZE = 10000;

    @Resource
    private EmbeddingService embeddingService;

    @Resource
    private DocChunkMapper docChunkMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * LRU 缓存：chunkId -> parsed embedding vector
     * 最大 10000 条，30 分钟未访问自动淘汰，避免内存无限增长
     */
    private final Cache<Long, float[]> embeddingCache = Caffeine.newBuilder()
            .maximumSize(MAX_CACHE_SIZE)
            .expireAfterAccess(30, TimeUnit.MINUTES)
            .recordStats()
            .build();

    /**
     * 语义检索：查找与查询最相关的文档分块
     *
     * @param query 用户查询文本
     * @param topK  返回结果数量
     * @return 按相似度降序排列的结果列表
     */
    public List<VectorSearchResult> search(String query, int topK) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }

        // 1. 生成查询向量
        float[] queryVector = embeddingService.embed(query);
        if (queryVector == null) {
            log.warn("[search] 查询向量生成失败");
            return Collections.emptyList();
        }

        // 2. 按需加载所有分块向量（LRU 缓存，未命中的从数据库加载）
        List<DocChunkDO> allChunks = docChunkMapper.selectWithEmbeddings();
        if (allChunks.isEmpty()) {
            return Collections.emptyList();
        }

        // 3. 计算余弦相似度并排序
        List<VectorSearchResult> results = new ArrayList<>();
        for (DocChunkDO chunk : allChunks) {
            float[] chunkVector = getOrLoadEmbedding(chunk);
            if (chunkVector == null) {
                continue;
            }
            double similarity = cosineSimilarity(queryVector, chunkVector);
            if (similarity >= SIMILARITY_THRESHOLD) {
                results.add(new VectorSearchResult(
                        chunk.getId(),
                        chunk.getDocId(),
                        chunk.getContent(),
                        similarity
                ));
            }
        }

        // 4. 按相似度降序排序，取 top-K
        results.sort((a, b) -> Double.compare(b.getSimilarity(), a.getSimilarity()));
        if (results.size() > topK) {
            results = results.subList(0, topK);
        }

        log.info("[search] 语义检索完成: query='{}', 候选={}, 命中={}, top={}, cacheStats={}",
                query.substring(0, Math.min(30, query.length())),
                allChunks.size(), results.size(),
                results.isEmpty() ? 0 : String.format("%.3f", results.get(0).getSimilarity()),
                embeddingCache.stats().toString());

        return results;
    }

    public List<VectorSearchResult> search(String query) {
        return search(query, DEFAULT_TOP_K);
    }

    /**
     * 从缓存获取向量，未命中则从数据库按需加载
     */
    private float[] getOrLoadEmbedding(DocChunkDO chunk) {
        return embeddingCache.get(chunk.getId(), key -> {
            if (chunk.getEmbedding() == null || chunk.getEmbedding().isEmpty()) {
                return null;
            }
            return parseEmbeddingJson(chunk.getEmbedding());
        });
    }

    /**
     * 清除指定文档的缓存
     */
    public void invalidateDocCache(Long docId) {
        List<DocChunkDO> chunks = docChunkMapper.selectByDocId(docId);
        for (DocChunkDO chunk : chunks) {
            embeddingCache.invalidate(chunk.getId());
        }
    }

    /**
     * 新增分块后更新缓存
     */
    public void addToCache(Long chunkId, float[] vector) {
        embeddingCache.put(chunkId, vector);
    }

    /**
     * 解析 JSON 格式的 embedding 为 float 数组
     */
    private float[] parseEmbeddingJson(String json) {
        try {
            List<Double> list = objectMapper.readValue(json, new TypeReference<List<Double>>() {});
            float[] vector = new float[list.size()];
            for (int i = 0; i < list.size(); i++) {
                vector[i] = list.get(i).floatValue();
            }
            return vector;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 余弦相似度计算
     */
    private double cosineSimilarity(float[] a, float[] b) {
        if (a.length != b.length) {
            return 0.0;
        }
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < a.length; i++) {
            dotProduct += a[i] * b[i];
            normA += (double) a[i] * a[i];
            normB += (double) b[i] * b[i];
        }
        double denominator = Math.sqrt(normA) * Math.sqrt(normB);
        if (denominator < 1e-8) {
            return 0.0;
        }
        return dotProduct / denominator;
    }

    @Data
    @AllArgsConstructor
    public static class VectorSearchResult {
        private Long chunkId;
        private Long docId;
        private String content;
        private double similarity;
    }

}
