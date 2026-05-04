package cn.iocoder.aios.module.search.controller.admin;

import cn.iocoder.aios.framework.common.pojo.CommonResult;
import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.module.search.controller.admin.vo.SearchHistoryVO;
import cn.iocoder.aios.module.search.controller.admin.vo.SearchReqVO;
import cn.iocoder.aios.module.search.controller.admin.vo.SearchResultVO;
import cn.iocoder.aios.module.search.controller.admin.vo.SmartSearchRespVO;
import cn.iocoder.aios.module.search.service.DocumentEmbeddingService;
import cn.iocoder.aios.module.search.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

import static cn.iocoder.aios.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 搜索管理")
@RestController
@RequestMapping("/search")
@Validated
@Slf4j
public class SearchController {

    @Resource
    private SearchService searchService;

    @Resource
    private DocumentEmbeddingService documentEmbeddingService;

    @PostMapping("/keyword")
    @Operation(summary = "关键词搜索")
    @PreAuthorize("@ss.hasPermission('search:query')")
    public CommonResult<PageResult<SearchResultVO>> keywordSearch(@Valid @RequestBody SearchReqVO reqVO) {
        return success(searchService.keywordSearch(reqVO));
    }

    @PostMapping("/semantic")
    @Operation(summary = "语义搜索")
    @PreAuthorize("@ss.hasPermission('search:query')")
    public CommonResult<PageResult<SearchResultVO>> semanticSearch(@Valid @RequestBody SearchReqVO reqVO) {
        return success(searchService.semanticSearch(reqVO));
    }

    @PostMapping("/mixed")
    @Operation(summary = "混合搜索")
    @PreAuthorize("@ss.hasPermission('search:query')")
    public CommonResult<PageResult<SearchResultVO>> mixedSearch(@Valid @RequestBody SearchReqVO reqVO) {
        return success(searchService.mixedSearch(reqVO));
    }

    @PostMapping("/smart")
    @Operation(summary = "智能搜索（关键词搜索 + AI 回答）")
    @PreAuthorize("@ss.hasPermission('search:query')")
    public CommonResult<SmartSearchRespVO> smartSearch(@Valid @RequestBody SearchReqVO reqVO) {
        return success(searchService.smartSearch(reqVO));
    }

    @PostMapping("/sync")
    @Operation(summary = "同步索引")
    @PreAuthorize("@ss.hasPermission('search:sync')")
    public CommonResult<String> syncIndex(
            @RequestParam("syncType") String syncType,
            @RequestParam(value = "docIds", required = false) List<Long> docIds) {
        return success(searchService.syncIndex(syncType, docIds));
    }

    @GetMapping("/history")
    @Operation(summary = "获取搜索历史")
    @PreAuthorize("@ss.hasPermission('search:query')")
    public CommonResult<PageResult<SearchHistoryVO>> getSearchHistory(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return success(searchService.getSearchHistory(pageNum, pageSize));
    }

    @GetMapping("/history/recent")
    @Operation(summary = "获取最近搜索")
    @PreAuthorize("@ss.hasPermission('search:query')")
    public CommonResult<List<SearchHistoryVO>> getRecentSearches(
            @RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        return success(searchService.getRecentSearches(limit));
    }

    @PostMapping("/vectorize")
    @Operation(summary = "手动触发文档向量化（异步）")
    @PreAuthorize("@ss.hasPermission('search:sync')")
    public CommonResult<String> vectorizeDocument(@RequestParam("docId") Long docId) {
        // 异步执行，避免 Ollama 调用耗尽 HTTP 线程
        new Thread(() -> {
            try {
                documentEmbeddingService.processDocument(docId);
            } catch (Exception e) {
                log.error("文档向量化失败: docId={}", docId, e);
            }
        }, "vectorize-" + docId).start();
        return success("文档向量化已启动（异步）: docId=" + docId);
    }

}
