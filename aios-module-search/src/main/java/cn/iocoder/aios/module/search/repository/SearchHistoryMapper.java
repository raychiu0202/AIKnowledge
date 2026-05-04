package cn.iocoder.aios.module.search.repository;

import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.aios.module.search.entity.SearchHistoryDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 搜索历史 Mapper
 *
 * @author AI Knowledge Team
 */
@Mapper
public interface SearchHistoryMapper extends BaseMapperX<SearchHistoryDO> {

    default List<SearchHistoryDO> selectRecentSearches(Long userId, int limit) {
        return selectList(new LambdaQueryWrapperX<SearchHistoryDO>()
                .eq(SearchHistoryDO::getUserId, userId)
                .orderByDesc(SearchHistoryDO::getSearchTime)
                .last("LIMIT " + limit));
    }

    default List<SearchHistoryDO> selectPage(Long userId, Integer pageNo, Integer pageSize) {
        // 简化实现，直接返回最近的记录
        return selectList(new LambdaQueryWrapperX<SearchHistoryDO>()
                .eq(SearchHistoryDO::getUserId, userId)
                .orderByDesc(SearchHistoryDO::getSearchTime)
                .last("LIMIT " + (pageNo * pageSize)));
    }

    default void deleteOldHistory(Long userId, LocalDateTime beforeTime) {
        delete(new LambdaQueryWrapperX<SearchHistoryDO>()
                .eq(SearchHistoryDO::getUserId, userId)
                .lt(SearchHistoryDO::getSearchTime, beforeTime));
    }

}
