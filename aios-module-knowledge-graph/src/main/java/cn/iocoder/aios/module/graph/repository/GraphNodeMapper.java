package cn.iocoder.aios.module.graph.repository;

import cn.iocoder.aios.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.aios.module.graph.entity.GraphNodeDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 图谱节点 Mapper
 */
@Mapper
public interface GraphNodeMapper extends BaseMapperX<GraphNodeDO> {

    default List<GraphNodeDO> selectByEntityType(String entityType) {
        return selectList(new LambdaQueryWrapperX<GraphNodeDO>()
                .eq(GraphNodeDO::getEntityType, entityType)
                .eq(GraphNodeDO::getStatus, 0)
                .orderByDesc(GraphNodeDO::getId));
    }

    default GraphNodeDO selectByEntity(String entityType, Long entityId) {
        return selectOne(new LambdaQueryWrapperX<GraphNodeDO>()
                .eq(GraphNodeDO::getEntityType, entityType)
                .eq(GraphNodeDO::getEntityId, entityId));
    }

    default List<GraphNodeDO> selectByEntityTypes(List<String> entityTypes) {
        return selectList(new LambdaQueryWrapperX<GraphNodeDO>()
                .in(GraphNodeDO::getEntityType, entityTypes)
                .eq(GraphNodeDO::getStatus, 0)
                .orderByDesc(GraphNodeDO::getId));
    }

    default List<GraphNodeDO> searchByName(String keyword) {
        return selectList(new LambdaQueryWrapperX<GraphNodeDO>()
                .like(GraphNodeDO::getName, keyword)
                .eq(GraphNodeDO::getStatus, 0)
                .orderByDesc(GraphNodeDO::getId));
    }

    default List<GraphNodeDO> selectByEntityTypeAndEntityIds(String entityType, Collection<Long> entityIds) {
        return selectList(new LambdaQueryWrapperX<GraphNodeDO>()
                .eq(GraphNodeDO::getEntityType, entityType)
                .in(GraphNodeDO::getEntityId, entityIds)
                .eq(GraphNodeDO::getStatus, 0));
    }

}
