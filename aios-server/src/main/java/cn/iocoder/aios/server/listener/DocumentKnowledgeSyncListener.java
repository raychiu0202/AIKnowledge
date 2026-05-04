package cn.iocoder.aios.server.listener;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.aios.framework.common.enums.CommonStatusEnum;
import cn.iocoder.aios.module.ai.dal.dataobject.knowledge.AiKnowledgeDO;
import cn.iocoder.aios.module.ai.dal.dataobject.knowledge.AiKnowledgeDocumentDO;
import cn.iocoder.aios.module.ai.dal.mysql.knowledge.AiKnowledgeDocumentMapper;
import cn.iocoder.aios.module.ai.service.knowledge.AiKnowledgeDocumentService;
import cn.iocoder.aios.module.ai.service.knowledge.AiKnowledgeSegmentService;
import cn.iocoder.aios.module.ai.service.knowledge.AiKnowledgeService;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentDO;
import cn.iocoder.aios.module.document.dal.mysql.DocumentMapper;
import cn.iocoder.aios.module.document.event.DocumentChangeEvent;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 文档知识库同步监听器
 * 监听文档变更事件，自动同步到 AI 知识库（分段 + 向量化）
 *
 * 核心规则：
 * - 文档状态变为「已发布」(status=1) → 自动创建知识库文档 + 分段向量化
 * - 文档状态变为「草稿」(status=0) → 删除知识库文档和分段
 * - 文档删除 → 级联删除知识库文档和分段
 *
 * 通过 aios.ai.vectorization.enabled 配置开关控制，默认关闭。
 * 待系统内存充裕后可开启。
 */
@Component
@Slf4j
@ConditionalOnProperty(name = "aios.ai.vectorization.enabled", havingValue = "true")
public class DocumentKnowledgeSyncListener {

    /** 系统默认知识库 ID */
    private static final Long DEFAULT_KNOWLEDGE_ID = 1L;

    /** 文档状态：已发布 */
    private static final int STATUS_PUBLISHED = 1;

    @Resource
    private DocumentMapper documentMapper;

    @Resource
    private AiKnowledgeService knowledgeService;

    @Resource
    private AiKnowledgeDocumentService knowledgeDocumentService;

    @Resource
    private AiKnowledgeDocumentMapper knowledgeDocumentMapper;

    @Resource
    private AiKnowledgeSegmentService knowledgeSegmentService;

    /**
     * 监听文档变更事件（异步处理）
     */
    @Async
    @EventListener
    public void onDocumentChange(DocumentChangeEvent event) {
        Long docId = event.getDocId();
        String action = event.getAction();
        log.info("[onDocumentChange][文档变更，docId={}, action={}]", docId, action);

        try {
            switch (action) {
                case DocumentChangeEvent.ACTION_CREATE:
                    handleCreate(docId);
                    break;
                case DocumentChangeEvent.ACTION_UPDATE:
                    handleUpdate(docId);
                    break;
                case DocumentChangeEvent.ACTION_DELETE:
                    handleDelete(docId);
                    break;
                default:
                    log.warn("[onDocumentChange][未知操作类型: {}]", action);
            }
        } catch (Exception e) {
            log.error("[onDocumentChange][文档知识库同步失败，docId={}, action={}]", docId, action, e);
        }
    }

    /**
     * 处理文档创建
     * 已发布 → 自动分段向量化；草稿 → 不处理
     */
    private void handleCreate(Long docId) {
        DocumentDO doc = documentMapper.selectById(docId);
        if (doc == null) {
            return;
        }
        if (doc.getStatus() == STATUS_PUBLISHED && StrUtil.isNotEmpty(doc.getContent())) {
            createKnowledgeDocument(doc);
        }
    }

    /**
     * 处理文档更新
     * 检测状态变化：草稿↔已发布，或内容变化需重新向量化
     */
    private void handleUpdate(Long docId) {
        DocumentDO doc = documentMapper.selectById(docId);
        if (doc == null) {
            return;
        }

        // 查找已有的知识库文档
        AiKnowledgeDocumentDO existingKd = findKnowledgeDocumentByDocumentId(docId);

        if (doc.getStatus() == STATUS_PUBLISHED && StrUtil.isNotEmpty(doc.getContent())) {
            if (existingKd != null) {
                // 已有知识库文档 → 删除旧的分段，重新分段向量化
                knowledgeSegmentService.deleteKnowledgeSegmentByDocumentId(existingKd.getId());
                // 更新内容
                existingKd.setContent(doc.getContent());
                existingKd.setContentLength(doc.getContent().length());
                knowledgeDocumentMapper.updateById(existingKd);
                // 重新分段向量化
                knowledgeSegmentService.createKnowledgeSegmentBySplitContentAsync(existingKd.getId(), doc.getContent());
                log.info("[handleUpdate][文档已更新，重新向量化，docId={}, kdId={}]", docId, existingKd.getId());
            } else {
                // 新发布 → 创建知识库文档
                createKnowledgeDocument(doc);
            }
        } else {
            // 草稿或无内容 → 如果已有知识库文档，删除
            if (existingKd != null) {
                knowledgeDocumentService.deleteKnowledgeDocument(existingKd.getId());
                log.info("[handleUpdate][文档变为草稿，删除知识库数据，docId={}]", docId);
            }
        }
    }

    /**
     * 处理文档删除 → 级联删除知识库数据
     */
    private void handleDelete(Long docId) {
        AiKnowledgeDocumentDO existingKd = findKnowledgeDocumentByDocumentId(docId);
        if (existingKd != null) {
            knowledgeDocumentService.deleteKnowledgeDocument(existingKd.getId());
            log.info("[handleDelete][文档已删除，同步删除知识库数据，docId={}]", docId);
        }
    }

    /**
     * 创建知识库文档并触发分段向量化
     */
    private void createKnowledgeDocument(DocumentDO doc) {
        // 校验默认知识库存在
        AiKnowledgeDO knowledge = knowledgeService.getKnowledge(DEFAULT_KNOWLEDGE_ID);
        if (knowledge == null) {
            log.warn("[createKnowledgeDocument][默认知识库不存在，跳过向量化，knowledgeId={}]", DEFAULT_KNOWLEDGE_ID);
            return;
        }

        // 创建知识库文档记录
        AiKnowledgeDocumentDO kd = new AiKnowledgeDocumentDO();
        kd.setKnowledgeId(DEFAULT_KNOWLEDGE_ID);
        kd.setDocumentId(doc.getId()); // 关联文档管理模块的文档
        kd.setName(doc.getTitle());
        kd.setUrl(doc.getFilePath());
        kd.setContent(doc.getContent());
        kd.setContentLength(doc.getContent() != null ? doc.getContent().length() : 0);
        kd.setSegmentMaxTokens(knowledge.getSegmentMaxTokens() != null ? knowledge.getSegmentMaxTokens() : 800);
        kd.setRetrievalCount(0);
        kd.setStatus(CommonStatusEnum.ENABLE.getStatus());
        knowledgeDocumentMapper.insert(kd);

        // 异步分段向量化
        knowledgeSegmentService.createKnowledgeSegmentBySplitContentAsync(kd.getId(), doc.getContent());

        log.info("[createKnowledgeDocument][创建知识库文档，docId={}, kdId={}]", doc.getId(), kd.getId());
    }

    /**
     * 根据文档管理模块的 documentId 查找知识库文档
     */
    private AiKnowledgeDocumentDO findKnowledgeDocumentByDocumentId(Long documentId) {
        List<AiKnowledgeDocumentDO> list = knowledgeDocumentMapper.selectList(
                new LambdaQueryWrapper<AiKnowledgeDocumentDO>()
                        .eq(AiKnowledgeDocumentDO::getDocumentId, documentId)
                        .last("LIMIT 1"));
        return list != null && !list.isEmpty() ? list.get(0) : null;
    }

}
