package cn.iocoder.aios.module.graph.repository;

import cn.iocoder.aios.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.aios.module.graph.entity.GraphRelationDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 图谱关系 Mapper
 */
@Mapper
public interface GraphRelationMapper extends BaseMapperX<GraphRelationDO> {

    default List<GraphRelationDO> selectByFromNodeId(Long fromNodeId) {
        return selectList(new LambdaQueryWrapperX<GraphRelationDO>()
                .eq(GraphRelationDO::getFromNodeId, fromNodeId));
    }

    default List<GraphRelationDO> selectByToNodeId(Long toNodeId) {
        return selectList(new LambdaQueryWrapperX<GraphRelationDO>()
                .eq(GraphRelationDO::getToNodeId, toNodeId));
    }

    default List<GraphRelationDO> selectByNodeId(Long nodeId) {
        return selectList(new LambdaQueryWrapperX<GraphRelationDO>()
                .and(w -> w.eq(GraphRelationDO::getFromNodeId, nodeId)
                        .or().eq(GraphRelationDO::getToNodeId, nodeId)));
    }

    default List<GraphRelationDO> selectByRelationType(String relationType) {
        return selectList(new LambdaQueryWrapperX<GraphRelationDO>()
                .eq(GraphRelationDO::getRelationType, relationType));
    }

    default List<GraphRelationDO> selectByRelationTypes(List<String> relationTypes) {
        return selectList(new LambdaQueryWrapperX<GraphRelationDO>()
                .in(GraphRelationDO::getRelationType, relationTypes));
    }

    default GraphRelationDO selectByFromAndTo(Long fromNodeId, Long toNodeId, String relationType) {
        return selectOne(new LambdaQueryWrapperX<GraphRelationDO>()
                .eq(GraphRelationDO::getFromNodeId, fromNodeId)
                .eq(GraphRelationDO::getToNodeId, toNodeId)
                .eq(GraphRelationDO::getRelationType, relationType));
    }

    default List<GraphRelationDO> selectByNodeIdAndRelationType(Long nodeId, String relationType) {
        return selectList(new LambdaQueryWrapperX<GraphRelationDO>()
                .and(w -> w.eq(GraphRelationDO::getFromNodeId, nodeId)
                        .or().eq(GraphRelationDO::getToNodeId, nodeId))
                .eq(GraphRelationDO::getRelationType, relationType));
    }

    default List<GraphRelationDO> selectByNodeIds(Collection<Long> nodeIds) {
        return selectList(new LambdaQueryWrapperX<GraphRelationDO>()
                .and(w -> w.in(GraphRelationDO::getFromNodeId, nodeIds)
                        .or().in(GraphRelationDO::getToNodeId, nodeIds)));
    }

}
