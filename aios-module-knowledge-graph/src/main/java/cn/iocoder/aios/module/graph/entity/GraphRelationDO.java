package cn.iocoder.aios.module.graph.entity;

import cn.iocoder.aios.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 图谱关系 DO
 *
 * @author AI Knowledge Team
 */
@TableName("ak_graph_relation")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraphRelationDO extends BaseDO {

    /**
     * 关系ID
     */
    private Long id;

    /**
     * Neo4j关系ID
     */
    private String relationId;

    /**
     * 起始节点ID
     */
    private String fromNodeId;

    /**
     * 目标节点ID
     */
    private String toNodeId;

    /**
     * 关系类型（REFERENCES等）
     */
    private String relationType;

    /**
     * 关系属性（JSON对象）
     */
    private String properties;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}
