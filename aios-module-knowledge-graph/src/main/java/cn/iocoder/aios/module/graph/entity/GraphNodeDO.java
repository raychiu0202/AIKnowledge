package cn.iocoder.aios.module.graph.entity;

import cn.iocoder.aios.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 图谱节点 DO
 *
 * 统一存储 7 种实体类型：DOCUMENT / PERSON / DEPARTMENT / CONCEPT / MEDIA / CATEGORY / TAG
 * MySQL 为主存储，Neo4j 可选同步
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
     * 实体类型
     * @see cn.iocoder.aios.module.graph.enums.GraphEntityType
     */
    private String entityType;

    /**
     * 来源实体ID（文档ID / 用户ID / 分类ID / 标签ID 等）
     */
    private Long entityId;

    /**
     * 节点显示名称
     */
    private String name;

    /**
     * 节点描述
     */
    private String description;

    /**
     * 扩展属性（JSON）
     * 不同实体类型存储不同信息，如：
     * - DOCUMENT: {status, securityLevel, fileExt, fileSize}
     * - PERSON: {department, avatar, email}
     * - CONCEPT: {conceptType, frequency}
     * - MEDIA: {format, size, url}
     */
    private String properties;

    /**
     * Neo4j 节点ID（可选，Neo4j 启用时同步）
     */
    private String neo4jId;

    /**
     * 状态：0 正常，1 停用
     */
    private Integer status;

}
