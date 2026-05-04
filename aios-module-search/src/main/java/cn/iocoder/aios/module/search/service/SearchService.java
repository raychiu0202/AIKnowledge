package cn.iocoder.aios.module.search.service;

import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.module.search.controller.admin.vo.SearchHistoryVO;
import cn.iocoder.aios.module.search.controller.admin.vo.SearchReqVO;
import cn.iocoder.aios.module.search.controller.admin.vo.SearchResultVO;
import cn.iocoder.aios.module.search.controller.admin.vo.SmartSearchRespVO;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 搜索 Service 接口
 *
 * @author AI Knowledge Team
 */
public interface SearchService {

    /**
     * 关键词搜索
     *
     * @param reqVO 搜索请求
     * @return 搜索结果
     */
    PageResult<SearchResultVO> keywordSearch(@Valid SearchReqVO reqVO);

    /**
     * 语义搜索
     *
     * @param reqVO 搜索请求
     * @return 搜索结果
     */
    PageResult<SearchResultVO> semanticSearch(@Valid SearchReqVO reqVO);

    /**
     * 混合搜索
     *
     * @param reqVO 搜索请求
     * @return 搜索结果
     */
    PageResult<SearchResultVO> mixedSearch(@Valid SearchReqVO reqVO);

    /**
     * 同步索引
     *
     * @param syncType 同步类型（full全量、increment增量）
     * @param docIds 文档ID列表
     * @return 同步结果
     */
    String syncIndex(String syncType, List<Long> docIds);

    /**
     * 获取搜索历史
     *
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 搜索历史
     */
    PageResult<SearchHistoryVO> getSearchHistory(Integer pageNum, Integer pageSize);

    /**
     * 智能搜索（关键词搜索 + AI 回答）
     *
     * @param reqVO 搜索请求
     * @return 智能搜索结果（AI回答 + 文档列表）
     */
    SmartSearchRespVO smartSearch(@Valid SearchReqVO reqVO);

    /**
     * 获取最近搜索
     *
     * @param limit 数量限制
     * @return 最近搜索
     */
    List<SearchHistoryVO> getRecentSearches(Integer limit);

}
