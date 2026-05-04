package cn.iocoder.aios.module.search.service.impl;

import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentDO;
import cn.iocoder.aios.module.document.dal.mysql.DocumentMapper;
import cn.iocoder.aios.module.search.controller.admin.vo.SearchHistoryVO;
import cn.iocoder.aios.module.search.controller.admin.vo.SearchReqVO;
import cn.iocoder.aios.module.search.controller.admin.vo.SearchResultVO;
import cn.iocoder.aios.module.search.controller.admin.vo.SmartSearchRespVO;
import cn.iocoder.aios.module.search.entity.SearchHistoryDO;
import cn.iocoder.aios.module.search.entity.DocChunkDO;
import cn.iocoder.aios.module.search.repository.SearchHistoryMapper;
import cn.iocoder.aios.module.search.repository.DocChunkMapper;
import cn.iocoder.aios.module.search.service.IndexSyncService;
import cn.iocoder.aios.module.search.service.SearchRagService;
import cn.iocoder.aios.module.search.service.SearchService;
import cn.iocoder.aios.module.search.service.VectorSearchService;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.HighlightField;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 搜索 Service 实现类（Spring Boot 3.x + ES 8.x Java Client）
 */
@Service
@Slf4j
public class SearchServiceImpl implements SearchService {

    private static final String INDEX_NAME = "document_index";

    @Resource
    private SearchHistoryMapper searchHistoryMapper;

    @Resource
    private ElasticsearchClient elasticsearchClient;

    @Resource
    private IndexSyncService indexSyncService;

    @Resource
    private SearchRagService searchRagService;

    @Resource
    private VectorSearchService vectorSearchService;

    @Resource
    private DocumentMapper documentMapper;

    @Resource
    private DocChunkMapper docChunkMapper;

    @Override
    public PageResult<SearchResultVO> keywordSearch(SearchReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();

        try {
            // 1. 构建查询
            var boolBuilder = new co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery.Builder();

            // 关键词搜索
            if (reqVO.getKeyword() != null && !reqVO.getKeyword().isEmpty()) {
                boolBuilder.must(m -> m.multiMatch(mm -> mm
                        .fields("title", "summary", "fileName", "content")
                        .query(reqVO.getKeyword())
                ));
            }

            // 分类筛选
            if (reqVO.getCategoryIds() != null && !reqVO.getCategoryIds().isEmpty()) {
                boolBuilder.filter(f -> f.terms(t -> t.field("categoryId").terms(
                        ta -> ta.value(reqVO.getCategoryIds().stream()
                                .map(id -> FieldValue.of(id))
                                .toList())
                )));
            }

            // 密级筛选
            if (reqVO.getSecretLevel() != null) {
                boolBuilder.filter(f -> f.term(t -> t.field("secretLevel").value(reqVO.getSecretLevel())));
            }

            // 标签筛选
            if (reqVO.getTags() != null && !reqVO.getTags().isEmpty()) {
                boolBuilder.filter(f -> f.terms(t -> t.field("tags").terms(
                        ta -> ta.value(reqVO.getTags().stream()
                                .map(tag -> FieldValue.of(tag))
                                .toList())
                )));
            }

            Query boolQuery = boolBuilder.build()._toQuery();

            // 2. 分页
            int pageNum = reqVO.getPageNum() != null ? reqVO.getPageNum() - 1 : 0;
            int pageSize = reqVO.getPageSize() != null ? reqVO.getPageSize() : 20;
            int from = pageNum * pageSize;

            // 3. 执行搜索
            SearchResponse<Map> response = elasticsearchClient.search(s -> s
                    .index(INDEX_NAME)
                    .query(boolQuery)
                    .from(from)
                    .size(pageSize)
                    .highlight(h -> h
                            .fields("title", HighlightField.of(hf -> hf))
                            .fields("summary", HighlightField.of(hf -> hf))
                            .fields("fileName", HighlightField.of(hf -> hf))
                            .fields("content", HighlightField.of(hf -> hf))
                            .preTags("<em>")
                            .postTags("</em>")
                    ),
                    Map.class
            );

            // 4. 转换结果
            List<SearchResultVO> resultList = new ArrayList<>();
            for (var hit : response.hits().hits()) {
                Map<String, Object> source = hit.source();
                if (source == null) continue;
                SearchResultVO vo = new SearchResultVO();
                try {
                    vo.setDocId(Long.parseLong(hit.id()));
                } catch (NumberFormatException ignored) {
                }
                vo.setTitle(getStringValue(source, "title"));
                vo.setContent(getStringValue(source, "summary"));
                vo.setCategoryName(getStringValue(source, "categoryName"));
                vo.setSecretLevel(getIntValue(source, "secretLevel"));
                vo.setScore(hit.score() != null ? hit.score() : 0.0);

                // 标签
                Object tagsObj = source.get("tags");
                if (tagsObj instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<String> tagList = (List<String>) tagsObj;
                    vo.setTags(tagList.toArray(new String[0]));
                }

                // 上传时间
                Object createTimeObj = source.get("createTime");
                if (createTimeObj instanceof String) {
                    try {
                        vo.setUploadTime(LocalDateTime.parse((String) createTimeObj,
                                java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")));
                    } catch (Exception ignored) {
                    }
                }

                // 高亮
                if (hit.highlight() != null) {
                    List<String> titleHighlight = hit.highlight().get("title");
                    if (titleHighlight != null && !titleHighlight.isEmpty()) {
                        vo.setTitle(titleHighlight.get(0));
                    }
                    List<String> summaryHighlight = hit.highlight().get("summary");
                    if (summaryHighlight != null && !summaryHighlight.isEmpty()) {
                        vo.setHighlight(summaryHighlight.get(0));
                    }
                    List<String> contentHighlight = hit.highlight().get("content");
                    if (contentHighlight != null && !contentHighlight.isEmpty()) {
                        vo.setHighlight(contentHighlight.get(0));
                    }
                }

                resultList.add(vo);
            }

            long totalHits = response.hits().total() != null ? response.hits().total().value() : 0;

            // 5. 记录搜索历史
            String keyword = reqVO.getKeyword() != null ? reqVO.getKeyword() : reqVO.getQuery();
            saveSearchHistory(userId, "keyword", keyword, (int) totalHits);

            return new PageResult<>(resultList, totalHits);

        } catch (IOException e) {
            log.error("搜索失败", e);
            return PageResult.empty();
        }
    }

    @Override
    public PageResult<SearchResultVO> semanticSearch(SearchReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        String query = reqVO.getQuery() != null ? reqVO.getQuery() : reqVO.getKeyword();
        if (query == null || query.isEmpty()) {
            return PageResult.empty();
        }

        // 1. 向量检索
        List<VectorSearchService.VectorSearchResult> vectorResults =
                vectorSearchService.search(query);

        if (vectorResults.isEmpty()) {
            saveSearchHistory(userId, "semantic", query, 0);
            return PageResult.empty();
        }

        // 2. 转换为 SearchResultVO，回填文档元数据
        List<SearchResultVO> resultList = new ArrayList<>();
        Set<Long> docIds = vectorResults.stream()
                .map(VectorSearchService.VectorSearchResult::getDocId)
                .collect(Collectors.toSet());
        Map<Long, DocumentDO> docMap = loadDocuments(docIds);

        for (VectorSearchService.VectorSearchResult vr : vectorResults) {
            SearchResultVO vo = new SearchResultVO();
            vo.setDocId(vr.getDocId());
            vo.setContent(vr.getContent());
            vo.setSimilarity(vr.getSimilarity());
            vo.setScore(vr.getSimilarity());

            // 回填文档元数据
            DocumentDO doc = docMap.get(vr.getDocId());
            if (doc != null) {
                vo.setTitle(doc.getTitle());
            } else {
                vo.setTitle("文档#" + vr.getDocId());
            }
            resultList.add(vo);
        }

        saveSearchHistory(userId, "semantic", query, resultList.size());
        return new PageResult<>(resultList, (long) resultList.size());
    }

    @Override
    public PageResult<SearchResultVO> mixedSearch(SearchReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        String query = reqVO.getQuery() != null ? reqVO.getQuery() : reqVO.getKeyword();

        // 1. 同时执行关键词搜索和语义搜索
        PageResult<SearchResultVO> keywordResult = keywordSearch(reqVO);
        List<VectorSearchService.VectorSearchResult> vectorResults =
                vectorSearchService.search(query);

        // 2. 加载语义结果的文档元数据
        Set<Long> vectorDocIds = vectorResults.stream()
                .map(VectorSearchService.VectorSearchResult::getDocId)
                .collect(Collectors.toSet());
        Map<Long, DocumentDO> docMap = loadDocuments(vectorDocIds);

        // 3. 加权合并（alpha 权重给关键词，1-alpha 给语义）
        double alpha = reqVO.getAlpha() != null ? reqVO.getAlpha() : 0.7;
        Map<Long, SearchResultVO> mergedMap = new LinkedHashMap<>();

        // 关键词结果
        for (SearchResultVO kr : keywordResult.getList()) {
            kr.setScore(kr.getScore() * alpha);
            mergedMap.put(kr.getDocId(), kr);
        }

        // 语义结果
        for (VectorSearchService.VectorSearchResult vr : vectorResults) {
            SearchResultVO existing = mergedMap.get(vr.getDocId());
            if (existing != null) {
                // 双路命中：加权合并
                existing.setScore(existing.getScore() + vr.getSimilarity() * (1 - alpha));
                existing.setSimilarity(vr.getSimilarity());
            } else {
                SearchResultVO vo = new SearchResultVO();
                vo.setDocId(vr.getDocId());
                vo.setContent(vr.getContent());
                vo.setSimilarity(vr.getSimilarity());
                vo.setScore(vr.getSimilarity() * (1 - alpha));

                DocumentDO doc = docMap.get(vr.getDocId());
                vo.setTitle(doc != null ? doc.getTitle() : "文档#" + vr.getDocId());

                mergedMap.put(vr.getDocId(), vo);
            }
        }

        // 4. 按合并分数排序
        List<SearchResultVO> mergedList = new ArrayList<>(mergedMap.values());
        mergedList.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));

        saveSearchHistory(userId, "mixed", query, mergedList.size());
        return new PageResult<>(mergedList, (long) mergedList.size());
    }

    @Override
    public SmartSearchRespVO smartSearch(SearchReqVO reqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        SmartSearchRespVO result = new SmartSearchRespVO();
        String query = reqVO.getKeyword() != null ? reqVO.getKeyword() : reqVO.getQuery();

        // 1. 执行 ES 关键词搜索
        PageResult<SearchResultVO> keywordResult = keywordSearch(reqVO);
        result.setDocuments(keywordResult.getList());
        result.setTotal(keywordResult.getTotal());

        // 2. 执行语义向量检索
        List<VectorSearchService.VectorSearchResult> vectorResults =
                vectorSearchService.search(query);

        // 3. 收集 RAG 上下文：优先使用语义检索命中的分块内容
        List<String> ragContext = new ArrayList<>();
        Set<String> sourcesSet = new LinkedHashSet<>();

        // 语义检索命中的分块（最相关的内容）
        for (VectorSearchService.VectorSearchResult vr : vectorResults) {
            String chunkContent = vr.getContent();
            ragContext.add(chunkContent);
            // 回填文档标题作为来源
            DocumentDO doc = documentMapper.selectById(vr.getDocId());
            sourcesSet.add(doc != null ? doc.getTitle() : "文档#" + vr.getDocId());
        }

        // 补充关键词搜索结果（标题+摘要）
        for (SearchResultVO doc : keywordResult.getList()) {
            if (doc.getTitle() != null && !sourcesSet.contains(doc.getTitle())) {
                StringBuilder sb = new StringBuilder();
                sb.append(doc.getTitle());
                if (doc.getContent() != null && !doc.getContent().isEmpty()) {
                    sb.append(": ").append(doc.getContent());
                }
                ragContext.add(sb.toString());
                sourcesSet.add(doc.getTitle());
            }
        }

        result.setAiSources(new ArrayList<>(sourcesSet));

        // 4. 生成 AI 回答
        if (!ragContext.isEmpty()) {
            try {
                String aiAnswer = searchRagService.generateAnswer(query, ragContext);
                if (aiAnswer != null && !aiAnswer.isBlank()) {
                    result.setAiAnswer(aiAnswer);
                }
            } catch (Exception e) {
                log.warn("[smartSearch] AI 回答生成失败，跳过", e);
            }
        }

        // 保存搜索历史
        saveSearchHistory(userId, "smart", query,
                keywordResult.getList() != null ? keywordResult.getList().size() : 0);

        return result;
    }

    @Override
    public String syncIndex(String syncType, List<Long> docIds) {
        if ("full".equals(syncType)) {
            long count = indexSyncService.syncAll();
            return "全量同步完成，共 " + count + " 条文档";
        } else if ("incremental".equals(syncType) && docIds != null) {
            for (Long docId : docIds) {
                indexSyncService.syncDocument(docId);
            }
            return "增量同步完成，共 " + docIds.size() + " 条文档";
        }
        return "未知同步类型";
    }

    @Override
    public PageResult<SearchHistoryVO> getSearchHistory(Integer pageNum, Integer pageSize) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        List<SearchHistoryDO> list = searchHistoryMapper.selectPage(userId, pageNum, pageSize);
        List<SearchHistoryVO> voList = list.stream().map(this::convertToVO).collect(Collectors.toList());
        return new PageResult<>(voList, (long) voList.size());
    }

    @Override
    public List<SearchHistoryVO> getRecentSearches(Integer limit) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        List<SearchHistoryDO> histories = searchHistoryMapper.selectRecentSearches(userId, limit);
        return histories.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    // ========== 辅助方法 ==========

    /**
     * 批量加载文档元数据
     */
    private Map<Long, DocumentDO> loadDocuments(Set<Long> docIds) {
        if (docIds == null || docIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, DocumentDO> map = new HashMap<>();
        for (Long docId : docIds) {
            DocumentDO doc = documentMapper.selectById(docId);
            if (doc != null) {
                map.put(docId, doc);
            }
        }
        return map;
    }

    private void saveSearchHistory(Long userId, String searchType, String keyword, Integer resultCount) {
        if (keyword == null || keyword.isEmpty()) {
            return;
        }
        SearchHistoryDO history = SearchHistoryDO.builder()
                .userId(userId)
                .keyword(keyword)
                .searchType(searchType)
                .resultCount(resultCount)
                .searchTime(LocalDateTime.now())
                .build();
        searchHistoryMapper.insert(history);
    }

    private SearchHistoryVO convertToVO(SearchHistoryDO history) {
        SearchHistoryVO vo = new SearchHistoryVO();
        vo.setId(history.getId());
        vo.setKeyword(history.getKeyword());
        vo.setSearchType(history.getSearchType());
        vo.setResultCount(history.getResultCount());
        vo.setSearchTime(history.getSearchTime());
        return vo;
    }

    private String getStringValue(Map<String, Object> source, String key) {
        Object val = source.get(key);
        return val != null ? val.toString() : null;
    }

    private Integer getIntValue(Map<String, Object> source, String key) {
        Object val = source.get(key);
        if (val == null) return null;
        if (val instanceof Number) return ((Number) val).intValue();
        try { return Integer.parseInt(val.toString()); } catch (Exception e) { return null; }
    }

}
