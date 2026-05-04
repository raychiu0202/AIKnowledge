package cn.iocoder.aios.module.graph.repository;

import cn.iocoder.aios.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.aios.module.graph.entity.GraphNodeDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 图谱节点 Mapper
 *
 * @author AI Knowledge Team
 */
@Mapper
public interface GraphNodeMapper extends BaseMapperX<GraphNodeDO> {

    default List<GraphNodeDO> selectByLabel(String label) {
        return selectList(new LambdaQueryWrapperX<GraphNodeDO>()
                .eq(GraphNodeDO::getLabel, label));
    }

    default List<GraphNodeDO> selectBySourceDocId(Long sourceDocId) {
        return selectList(new LambdaQueryWrapperX<GraphNodeDO>()
                .eq(GraphNodeDO::getSourceDocId, sourceDocId));
    }

    default GraphNodeDO selectByNodeId(String nodeId) {
        return selectOne(new LambdaQueryWrapperX<GraphNodeDO>()
                .eq(GraphNodeDO::getNodeId, nodeId)
                .last("LIMIT 1"));
    }

}
