package cn.iocoder.aios.module.graph.repository;

import cn.iocoder.aios.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.aios.module.graph.entity.GraphRelationDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 图谱关系 Mapper
 *
 * @author AI Knowledge Team
 */
@Mapper
public interface GraphRelationMapper extends BaseMapperX<GraphRelationDO> {

    default List<GraphRelationDO> selectByFromNodeId(String fromNodeId) {
        return selectList(new LambdaQueryWrapperX<GraphRelationDO>()
                .eq(GraphRelationDO::getFromNodeId, fromNodeId));
    }

    default List<GraphRelationDO> selectByToNodeId(String toNodeId) {
        return selectList(new LambdaQueryWrapperX<GraphRelationDO>()
                .eq(GraphRelationDO::getToNodeId, toNodeId));
    }

    default List<GraphRelationDO> selectByRelationType(String relationType) {
        return selectList(new LambdaQueryWrapperX<GraphRelationDO>()
                .eq(GraphRelationDO::getRelationType, relationType));
    }

}
