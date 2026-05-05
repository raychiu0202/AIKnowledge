package cn.iocoder.aios.server.service;

import cn.iocoder.aios.module.document.dal.dataobject.DocumentDO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentTagDO;
import cn.iocoder.aios.module.document.dal.mysql.DocumentMapper;
import cn.iocoder.aios.module.document.service.DocumentTagService;
import cn.iocoder.aios.module.graph.service.GraphService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 图谱关系发现服务
 *
 * 自动发现文档间的关系：
 * - SIMILAR_TO：基于共享标签和同分类的相似关系
 * - REFERENCES：文档内容引用另一文档标题的关系
 *
 * 权重计算：SIMILAR_TO = 共享标签数 × 0.2 + 同分类加分 0.3（上限 1.0）
 */
@Service
@Slf4j
@ConditionalOnProperty(name = "aios.graph.relation-discovery.enabled", havingValue = "true", matchIfMissing = false)
public class GraphRelationDiscoveryService {

    @Resource
    private DocumentMapper documentMapper;

    @Resource
    private DocumentTagService tagService;

    @Resource
    private GraphService graphService;

    /**
     * 发现指定文档与其他文档间的关系
     *
     * @param doc 文档对象
     */
    public void discoverRelations(DocumentDO doc) {
        if (doc == null || doc.getId() == null) {
            return;
        }

        try {
            discoverSimilarRelations(doc);
            discoverReferenceRelations(doc);
        } catch (Exception e) {
            log.warn("[discoverRelations][关系发现失败，docId={}, error={}]",
                    doc.getId(), e.getMessage());
        }
    }

    /**
     * 基于标签和分类的相似关系发现
     */
    private void discoverSimilarRelations(DocumentDO doc) {
        // 1. 获取当前文档的标签
        List<DocumentTagDO> docTags = tagService.getTagsByDocumentId(doc.getId());
        if (docTags == null || docTags.isEmpty()) {
            return;
        }
        Set<Long> docTagIds = docTags.stream()
                .map(DocumentTagDO::getId)
                .collect(Collectors.toSet());
        Set<String> docTagNames = docTags.stream()
                .map(DocumentTagDO::getName)
                .collect(Collectors.toSet());

        // 2. 清理旧的 SIMILAR_TO 关系
        graphService.deleteRelationsByEntity("DOCUMENT", doc.getId(), "SIMILAR_TO");

        // 3. 遍历其他文档，计算相似度
        List<DocumentDO> allDocs = documentMapper.selectList();
        int discovered = 0;

        for (DocumentDO otherDoc : allDocs) {
            if (otherDoc.getId().equals(doc.getId())) {
                continue;
            }

            List<DocumentTagDO> otherTags = tagService.getTagsByDocumentId(otherDoc.getId());
            if (otherTags == null || otherTags.isEmpty()) {
                continue;
            }

            // 计算共享标签
            Set<String> otherTagNames = otherTags.stream()
                    .map(DocumentTagDO::getName)
                    .collect(Collectors.toSet());
            Set<String> sharedTags = new HashSet<>(docTagNames);
            sharedTags.retainAll(otherTagNames);

            // 判断是否满足条件：共享 >= 2 个标签，或同分类 + 共享 >= 1 个标签
            boolean sameCategory = doc.getCategoryId() != null
                    && doc.getCategoryId().equals(otherDoc.getCategoryId());

            boolean shouldCreate = sharedTags.size() >= 2
                    || (sameCategory && sharedTags.size() >= 1);

            if (shouldCreate) {
                // 计算权重
                double weight = Math.min(1.0, sharedTags.size() * 0.2 + (sameCategory ? 0.3 : 0.0));

                graphService.createRelation(
                        "DOCUMENT", doc.getId(),
                        "DOCUMENT", otherDoc.getId(),
                        "SIMILAR_TO", weight,
                        "{\"sharedTags\":" + sharedTags.size() + ",\"sameCategory\":" + sameCategory + "}"
                );
                discovered++;
            }
        }

        if (discovered > 0) {
            log.info("[discoverSimilarRelations][发现 {} 条相似关系，docId={}]",
                    discovered, doc.getId());
        }
    }

    /**
     * 基于内容引用的关系发现
     */
    private void discoverReferenceRelations(DocumentDO doc) {
        String content = doc.getContent();
        if (content == null || content.isBlank()) {
            return;
        }

        // 清理旧的 REFERENCES 关系
        graphService.deleteRelationsByEntity("DOCUMENT", doc.getId(), "REFERENCES");

        // 查找文档内容中是否引用了其他文档的标题
        List<DocumentDO> allDocs = documentMapper.selectList();
        int discovered = 0;

        for (DocumentDO otherDoc : allDocs) {
            if (otherDoc.getId().equals(doc.getId())) {
                continue;
            }
            if (otherDoc.getTitle() == null || otherDoc.getTitle().length() < 3) {
                continue; // 标题太短，跳过
            }

            // 在内容中搜索其他文档标题
            if (content.contains(otherDoc.getTitle())) {
                graphService.createRelation(
                        "DOCUMENT", doc.getId(),
                        "DOCUMENT", otherDoc.getId(),
                        "REFERENCES", 0.8,
                        "{\"autoDetected\":true}"
                );
                discovered++;
            }
        }

        if (discovered > 0) {
            log.info("[discoverReferenceRelations][发现 {} 条引用关系，docId={}]",
                    discovered, doc.getId());
        }
    }

}
