package cn.iocoder.aios.server.listener;

import cn.iocoder.aios.module.document.dal.dataobject.DocumentCategoryDO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentDO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentTagDO;
import cn.iocoder.aios.module.document.dal.mysql.DocumentMapper;
import cn.iocoder.aios.module.document.event.DocumentChangeEvent;
import cn.iocoder.aios.module.document.service.DocumentCategoryService;
import cn.iocoder.aios.module.document.service.DocumentTagService;
import cn.iocoder.aios.module.graph.service.GraphService;
import cn.iocoder.aios.server.service.GraphEntityExtractionService;
import cn.iocoder.aios.server.service.GraphRelationDiscoveryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import org.springframework.beans.factory.annotation.Autowired;
import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文档图谱同步监听器
 *
 * 监听 DocumentChangeEvent，自动将文档及其分类/标签同步到知识图谱。
 * 采用确定性关系：DOCUMENT → CATEGORY (CLASSIFIED)、DOCUMENT → TAG (CLASSIFIED)
 */
@Component
@Slf4j
@ConditionalOnProperty(name = "aios.graph.auto-sync.enabled", havingValue = "true", matchIfMissing = true)
public class DocumentGraphSyncListener {

    @Resource
    private DocumentMapper documentMapper;

    @Resource
    private DocumentCategoryService categoryService;

    @Resource
    private DocumentTagService tagService;

    @Resource
    private GraphService graphService;

    @Autowired(required = false)
    private GraphEntityExtractionService entityExtractionService;

    @Autowired(required = false)
    private GraphRelationDiscoveryService relationDiscoveryService;

    @Async
    @EventListener
    public void onDocumentChange(DocumentChangeEvent event) {
        Long docId = event.getDocId();
        String action = event.getAction();
        log.info("[onDocumentChange][图谱同步，docId={}, action={}]", docId, action);

        try {
            switch (action) {
                case DocumentChangeEvent.ACTION_CREATE:
                case DocumentChangeEvent.ACTION_UPDATE:
                    handleCreateOrUpdate(docId);
                    break;
                case DocumentChangeEvent.ACTION_DELETE:
                    handleDelete(docId);
                    break;
                default:
                    log.warn("[onDocumentChange][未知操作类型: {}]", action);
            }
        } catch (Exception e) {
            log.error("[onDocumentChange][图谱同步失败，docId={}, action={}]", docId, action, e);
        }
    }

    private void handleCreateOrUpdate(Long docId) {
        DocumentDO doc = documentMapper.selectById(docId);
        if (doc == null) {
            return;
        }
        syncDocumentToGraph(doc);
    }

    private void handleDelete(Long docId) {
        graphService.deleteNode("DOCUMENT", docId);
        log.info("[handleDelete][已删除文档图谱节点，docId={}]", docId);
    }

    /**
     * 幂等同步：先删旧关系再重建
     */
    private void syncDocumentToGraph(DocumentDO doc) {
        // 1. 创建/更新 DOCUMENT 节点
        String properties = buildDocProperties(doc);
        graphService.createOrUpdateNode("DOCUMENT", doc.getId(), doc.getTitle(), properties);

        // 2. 清理旧的 CLASSIFIED 关系
        graphService.deleteRelationsByEntity("DOCUMENT", doc.getId(), "CLASSIFIED");

        // 3. 重建 CATEGORY 关系
        if (doc.getCategoryId() != null) {
            DocumentCategoryDO category = categoryService.getCategory(doc.getCategoryId());
            if (category != null) {
                graphService.createOrUpdateNode("CATEGORY", category.getId(), category.getName(), null);
                graphService.createRelation("DOCUMENT", doc.getId(), "CATEGORY", category.getId(),
                        "CLASSIFIED", 1.0, null);
            }
        }

        // 4. 重建 TAG 关系
        List<DocumentTagDO> tags = tagService.getTagsByDocumentId(doc.getId());
        if (tags != null) {
            for (DocumentTagDO tag : tags) {
                graphService.createOrUpdateNode("TAG", tag.getId(), tag.getName(), null);
                graphService.createRelation("DOCUMENT", doc.getId(), "TAG", tag.getId(),
                        "CLASSIFIED", 1.0, null);
            }
        }

        log.info("[syncDocumentToGraph][图谱同步完成，docId={}, categoryId={}, tags={}]",
                doc.getId(), doc.getCategoryId(), tags != null ? tags.size() : 0);

        // 5. AI 实体提取（可选，需配置 aios.graph.entity-extraction.enabled=true）
        try {
            if (entityExtractionService != null) {
                entityExtractionService.extractAndSave(doc.getId(), doc.getTitle(), doc.getContent());
            }
        } catch (Exception e) {
            log.debug("[syncDocumentToGraph][实体提取跳过，docId={}, error={}]", doc.getId(), e.getMessage());
        }

        // 6. 文档间关系发现（可选，需配置 aios.graph.relation-discovery.enabled=true）
        try {
            if (relationDiscoveryService != null) {
                relationDiscoveryService.discoverRelations(doc);
            }
        } catch (Exception e) {
            log.debug("[syncDocumentToGraph][关系发现跳过，docId={}, error={}]", doc.getId(), e.getMessage());
        }
    }

    /**
     * 同步所有文档到图谱（用于初始化）
     */
    public Map<String, Object> syncAllDocuments() {
        List<DocumentDO> allDocs = documentMapper.selectList();
        int success = 0;
        int failed = 0;
        for (DocumentDO doc : allDocs) {
            try {
                syncDocumentToGraph(doc);
                success++;
            } catch (Exception e) {
                failed++;
                log.error("[syncAllDocuments][同步失败，docId={}]", doc.getId(), e);
            }
        }
        log.info("[syncAllDocuments][同步完成，total={}, success={}, failed={}]",
                allDocs.size(), success, failed);
        Map<String, Object> result = new HashMap<>();
        result.put("total", allDocs.size());
        result.put("success", success);
        result.put("failed", failed);
        return result;
    }

    private String buildDocProperties(DocumentDO doc) {
        Map<String, Object> props = new HashMap<>();
        if (doc.getFileType() != null) {
            props.put("fileType", doc.getFileType());
        }
        if (doc.getStatus() != null) {
            props.put("status", doc.getStatus());
        }
        if (doc.getSecretLevel() != null) {
            props.put("secretLevel", doc.getSecretLevel());
        }
        if (props.isEmpty()) {
            return null;
        }
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(props);
        } catch (Exception e) {
            return null;
        }
    }

}
