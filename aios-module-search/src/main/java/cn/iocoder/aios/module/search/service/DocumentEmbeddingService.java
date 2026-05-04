package cn.iocoder.aios.module.search.service;

import cn.iocoder.aios.module.document.dal.dataobject.DocumentDO;
import cn.iocoder.aios.module.document.dal.mysql.DocumentMapper;
import cn.iocoder.aios.module.document.service.DocumentService;
import cn.iocoder.aios.module.search.entity.DocChunkDO;
import cn.iocoder.aios.module.search.repository.DocChunkMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 文档分块+向量化管道
 * <p>
 * 协调文本提取 → 分块 → embedding 生成 → MySQL 存储。
 * 由 DocumentChangeEvent 触发调用。
 * 使用分批处理，每 20 个分块释放引用，避免大文档导致 OOM。
 */
@Service
@Slf4j
public class DocumentEmbeddingService {

    /** 每批处理的分块数量 */
    private static final int BATCH_SIZE = 20;

    @Resource
    private DocumentMapper documentMapper;

    @Resource
    private DocumentService documentService;

    @Resource
    private TextExtractService textExtractService;

    @Resource
    private DocumentChunker documentChunker;

    @Resource
    private EmbeddingService embeddingService;

    @Resource
    private DocChunkMapper docChunkMapper;

    @Resource
    private VectorSearchService vectorSearchService;

    /**
     * 处理文档：提取文本 → 分块 → 生成向量 → 存储（分批处理）
     *
     * @param docId 文档ID
     */
    public void processDocument(Long docId) {
        log.info("[processDocument] 开始处理文档: docId={}", docId);

        // 1. 加载文档
        DocumentDO document = documentMapper.selectById(docId);
        if (document == null) {
            log.warn("[processDocument] 文档不存在: docId={}", docId);
            return;
        }

        // 2. 提取文本
        String text = extractText(document);
        if (text == null || text.isEmpty()) {
            log.warn("[processDocument] 文档无文本内容: docId={}", docId);
            return;
        }

        // 3. 分块
        List<DocumentChunker.ChunkInfo> chunks = documentChunker.chunkWithIndex(text);
        log.info("[processDocument] 文档分块完成: docId={}, 分块数={}", docId, chunks.size());

        // 4. 删除旧分块
        vectorSearchService.invalidateDocCache(docId);
        docChunkMapper.deleteByDocId(docId);

        // 5. 分批生成 embedding 并存储，避免所有向量同时驻留内存
        int successCount = 0;
        int totalBatches = (chunks.size() + BATCH_SIZE - 1) / BATCH_SIZE;

        for (int batchStart = 0; batchStart < chunks.size(); batchStart += BATCH_SIZE) {
            int batchEnd = Math.min(batchStart + BATCH_SIZE, chunks.size());
            int batchIndex = batchStart / BATCH_SIZE + 1;
            List<DocumentChunker.ChunkInfo> batch = chunks.subList(batchStart, batchEnd);

            try {
                for (DocumentChunker.ChunkInfo chunkInfo : batch) {
                    try {
                        float[] vector = embeddingService.embed(chunkInfo.getContent());
                        String embeddingJson = null;
                        if (vector != null) {
                            // 直接构建 JSON 数组字符串，避免创建大 List
                            StringBuilder sb = new StringBuilder(vector.length * 12);
                            sb.append('[');
                            for (int i = 0; i < vector.length; i++) {
                                if (i > 0) sb.append(',');
                                sb.append(vector[i]);
                            }
                            sb.append(']');
                            embeddingJson = sb.toString();
                        }

                        DocChunkDO chunkDO = DocChunkDO.builder()
                                .docId(docId)
                                .chunkIndex(chunkInfo.getIndex())
                                .content(chunkInfo.getContent())
                                .embedding(embeddingJson)
                                .tenantId(1L)
                                .build();

                        docChunkMapper.insert(chunkDO);

                        // 更新缓存
                        if (vector != null && chunkDO.getId() != null) {
                            vectorSearchService.addToCache(chunkDO.getId(), vector);
                        }

                        successCount++;
                    } catch (Exception e) {
                        log.warn("[processDocument] 分块向量化失败: docId={}, chunkIndex={}, error={}",
                                docId, chunkInfo.getIndex(), e.getMessage());
                    }
                }

                if (batchIndex < totalBatches) {
                    log.info("[processDocument] 批次进度: docId={}, batch={}/{}, success={}/{}",
                            docId, batchIndex, totalBatches, successCount, chunks.size());
                }
            } catch (Exception e) {
                log.error("[processDocument] 批次处理异常: docId={}, batch={}/{}", docId, batchIndex, totalBatches, e);
            }
        }

        log.info("[processDocument] 处理完成: docId={}, 成功={}/{}", docId, successCount, chunks.size());
    }

    /**
     * 删除文档的所有分块
     */
    public void deleteChunks(Long docId) {
        vectorSearchService.invalidateDocCache(docId);
        docChunkMapper.deleteByDocId(docId);
        log.info("[deleteChunks] 已删除文档分块: docId={}", docId);
    }

    /**
     * 提取文档文本
     * 优先使用数据库中已提取的 content，避免通过 HTTP 自调用下载文件（节省内存）
     */
    private String extractText(DocumentDO document) {
        // 优先使用已提取的 content
        if (document.getContent() != null && !document.getContent().isEmpty()) {
            return document.getContent();
        }
        // content 为空时返回 null，避免通过 HTTP 自调用下载文件导致 OOM
        log.warn("[extractText] 文档 content 为空，跳过文件提取: docId={}", document.getId());
        return null;
    }

}
