package cn.iocoder.aios.module.search.service.impl;

import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentDO;
import cn.iocoder.aios.module.document.dal.mysql.DocumentMapper;
import cn.iocoder.aios.module.document.service.DocumentService;
import cn.iocoder.aios.module.search.service.IndexSyncService;
import cn.iocoder.aios.module.search.service.TextExtractService;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.mapping.*;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 索引同步 Service 实现类（Spring Boot 3.x + ES 8.x Java Client）
 */
@Service
@Slf4j
public class IndexSyncServiceImpl implements IndexSyncService {

    private static final String INDEX_NAME = "document_index";

    @Resource
    private ElasticsearchClient elasticsearchClient;

    @Resource
    private DocumentMapper documentMapper;

    @Resource
    private DocumentService documentService;

    @Resource
    private TextExtractService textExtractService;

    @Override
    public void syncDocument(Long docId) {
        DocumentDO document = documentMapper.selectById(docId);
        if (document == null) {
            log.warn("文档不存在，跳过索引同步: docId={}", docId);
            return;
        }
        try {
            Map<String, Object> jsonMap = convertToMap(document);
            elasticsearchClient.index(i -> i
                    .index(INDEX_NAME)
                    .id(String.valueOf(docId))
                    .document(jsonMap)
            );
            log.info("文档索引已同步: docId={}", docId);
        } catch (IOException e) {
            log.error("文档索引同步失败: docId={}", docId, e);
        }
    }

    @Override
    public void removeDocument(Long docId) {
        try {
            elasticsearchClient.delete(d -> d
                    .index(INDEX_NAME)
                    .id(String.valueOf(docId))
            );
            log.info("文档索引已删除: docId={}", docId);
        } catch (IOException e) {
            log.error("文档索引删除失败: docId={}", docId, e);
        }
    }

    @Override
    public long syncAll() {
        try {
            // 确保索引存在
            ensureIndexExists();

            // 读取所有文档（绕过租户过滤）
            List<DocumentDO> allDocs = documentMapper.selectList(
                    new LambdaQueryWrapperX<DocumentDO>().isNull(DocumentDO::getDeleted).or().eq(DocumentDO::getDeleted, false));

            // 逐条写入 ES
            int successCount = 0;
            for (DocumentDO doc : allDocs) {
                try {
                    Map<String, Object> jsonMap = convertToMap(doc);
                    elasticsearchClient.index(i -> i
                            .index(INDEX_NAME)
                            .id(String.valueOf(doc.getId()))
                            .document(jsonMap)
                    );
                    successCount++;
                } catch (IOException e) {
                    log.warn("文档索引失败: docId={}", doc.getId(), e);
                }
            }
            log.info("全量索引同步完成: 共 {} 条", successCount);
            return successCount;
        } catch (IOException e) {
            log.error("全量索引同步失败", e);
            return 0;
        }
    }

    private void ensureIndexExists() throws IOException {
        boolean exists = elasticsearchClient.indices().exists(
                ExistsRequest.of(e -> e.index(INDEX_NAME))
        ).value();
        if (!exists) {
            elasticsearchClient.indices().create(CreateIndexRequest.of(c -> c
                    .index(INDEX_NAME)
                    .mappings(m -> m
                            .properties("title", Property.of(p -> p.text(t -> t.analyzer("standard"))))
                            .properties("summary", Property.of(p -> p.text(t -> t.analyzer("standard"))))
                            .properties("fileName", Property.of(p -> p.text(t -> t.analyzer("standard"))))
                            .properties("content", Property.of(p -> p.text(t -> t.analyzer("standard"))))
                            .properties("fileType", Property.of(p -> p.keyword(k -> k)))
                            .properties("categoryId", Property.of(p -> p.long_(l -> l)))
                            .properties("categoryName", Property.of(p -> p.keyword(k -> k)))
                            .properties("tags", Property.of(p -> p.keyword(k -> k)))
                            .properties("secretLevel", Property.of(p -> p.integer(i -> i)))
                            .properties("dataCategoryId", Property.of(p -> p.long_(l -> l)))
                            .properties("status", Property.of(p -> p.integer(i -> i)))
                            .properties("createTime", Property.of(p -> p.date(d -> d.format("yyyy-MM-dd'T'HH:mm:ss||epoch_millis"))))
                    )
            ));
            log.info("ES 索引 {} 创建成功", INDEX_NAME);
        }
    }

    private Map<String, Object> convertToMap(DocumentDO doc) {
        Map<String, Object> map = new HashMap<>();
        map.put("title", doc.getTitle());
        map.put("summary", doc.getSummary());
        map.put("fileName", doc.getFileName());
        map.put("fileType", doc.getFileType());
        map.put("categoryId", doc.getCategoryId());
        map.put("secretLevel", doc.getSecretLevel());
        map.put("dataCategoryId", doc.getDataCategoryId());
        map.put("status", doc.getStatus());
        if (doc.getCreateTime() != null) {
            map.put("createTime", doc.getCreateTime().toString());
        }
        String contentText = extractContentText(doc);
        if (contentText != null && !contentText.isEmpty()) {
            map.put("content", contentText);
        }
        return map;
    }

    private String extractContentText(DocumentDO doc) {
        if (doc.getContent() != null && !doc.getContent().isEmpty()) {
            return doc.getContent();
        }
        if (doc.getFilePath() == null || doc.getFilePath().isEmpty()) {
            return "";
        }
        try {
            byte[] fileBytes = documentService.getDocumentFileContent(doc.getId());
            if (fileBytes != null && fileBytes.length > 0) {
                return textExtractService.extractText(fileBytes, doc.getFileType());
            }
        } catch (Exception e) {
            log.warn("索引同步时提取文件内容失败, docId={}: {}", doc.getId(), e.getMessage());
        }
        return "";
    }

}
