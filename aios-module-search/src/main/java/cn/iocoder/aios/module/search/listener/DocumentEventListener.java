package cn.iocoder.aios.module.search.listener;

import cn.iocoder.aios.module.document.event.DocumentChangeEvent;
import cn.iocoder.aios.module.search.service.DocumentEmbeddingService;
import cn.iocoder.aios.module.search.service.IndexSyncService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.context.event.EventListener;

import jakarta.annotation.Resource;

/**
 * 文档变更事件监听器 — 同步 ES 索引 + 分块向量化
 *
 * @author AI Knowledge Team
 */
@Component
@Slf4j
public class DocumentEventListener {

    @Resource
    private IndexSyncService indexSyncService;

    @Resource
    private DocumentEmbeddingService documentEmbeddingService;

    @Async
    @EventListener
    public void onDocumentChange(DocumentChangeEvent event) {
        log.info("收到文档变更事件: action={}, docId={}", event.getAction(), event.getDocId());
        try {
            switch (event.getAction()) {
                case DocumentChangeEvent.ACTION_CREATE:
                case DocumentChangeEvent.ACTION_UPDATE:
                    // 1. 同步 ES 索引
                    indexSyncService.syncDocument(event.getDocId());
                    // 2. 分块 + 向量化（失败不影响 ES 索引）
                    try {
                        documentEmbeddingService.processDocument(event.getDocId());
                    } catch (Exception e) {
                        log.error("文档向量化失败: docId={}", event.getDocId(), e);
                    }
                    break;
                case DocumentChangeEvent.ACTION_DELETE:
                    indexSyncService.removeDocument(event.getDocId());
                    documentEmbeddingService.deleteChunks(event.getDocId());
                    break;
                default:
                    log.warn("未知的文档变更动作: {}", event.getAction());
            }
        } catch (Exception e) {
            log.error("索引同步失败: action={}, docId={}", event.getAction(), event.getDocId(), e);
        }
    }

}
