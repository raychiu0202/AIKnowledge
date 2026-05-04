package cn.iocoder.aios.module.graph.entity;

import cn.iocoder.aios.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 图谱节点 DO
 *
 * @author AI Knowledge Team
 */
@TableName("ak_graph_node")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GraphNodeDO extends BaseDO {

    /**
     * 节点ID
     */
    private Long id;

    /**
     * Neo4j节点ID
     */
    private String nodeId;

    /**
     * 节点标签（Document、Product等）
     */
    private String label;

    /**
     * 节点名称
     */
    private String name;

    /**
     * 节点属性（JSON对象）
     */
    private String properties;

    /**
     * 来源文档ID
     */
    private Long sourceDocId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}
