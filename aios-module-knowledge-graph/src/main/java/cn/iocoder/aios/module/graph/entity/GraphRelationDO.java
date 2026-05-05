package cn.iocoder.aios.module.graph.entity;

import cn.iocoder.aios.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 图谱关系 DO
 *
 * 统一存储 10 种关系类型：AUTHORED / EDITED / VIEWED / DOWNLOADED / BELONGS_TO /
 * REFERENCES / SIMILAR_TO / CONTAINS_MEDIA / MENTIONS / CLASSIFIED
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
     * 起始节点ID（关联 ak_graph_node.id）
     */
    private Long fromNodeId;

    /**
     * 目标节点ID（关联 ak_graph_node.id）
     */
    private Long toNodeId;

    /**
     * 关系类型
     * @see cn.iocoder.aios.module.graph.enums.GraphRelationType
     */
    private String relationType;

    /**
     * 关系权重/强度（0-100）
     * 用于表示关系的强弱程度：
     * - AUTHORED: 固定 100
     * - SIMILAR_TO: 向量相似度 * 100
     * - MENTIONS: 提及次数
     */
    private BigDecimal weight;

    /**
     * 扩展属性（JSON）
     * 如：{source: "ai_extraction", confidence: 0.95}
     */
    private String properties;

    /**
     * Neo4j 关系ID（可选，Neo4j 启用时同步）
     */
    private String neo4jId;

}
