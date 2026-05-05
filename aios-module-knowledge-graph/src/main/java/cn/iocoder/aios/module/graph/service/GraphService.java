package cn.iocoder.aios.module.graph.service;

import cn.iocoder.aios.module.graph.controller.vo.GraphEdgeVO;
import cn.iocoder.aios.module.graph.controller.vo.GraphNodeVO;
import cn.iocoder.aios.module.graph.controller.vo.GraphVisualizationVO;
import cn.iocoder.aios.module.graph.controller.vo.RelatedDocumentVO;

import java.util.List;
import java.util.Map;

/**
 * 知识图谱 Service 接口
 *
 * MySQL 为主存储，Neo4j 可选（高级图查询）
 */
public interface GraphService {

    /**
     * 获取图谱可视化数据（搜索页图谱视图调用）
     *
     * @param keyword      搜索关键词（可选，为空返回全局图谱）
     * @param entityTypes  实体类型过滤（可选，为空返回所有类型）
     * @param relationTypes 关系类型过滤（可选，为空返回所有类型）
     * @param limit        返回节点数量限制
     * @return 可视化数据（节点 + 边 + 统计）
     */
    GraphVisualizationVO getVisualizationData(String keyword, List<String> entityTypes,
                                               List<String> relationTypes, Integer limit);

    /**
     * 搜索图谱节点
     *
     * @param keyword     搜索关键词
     * @param entityTypes 实体类型过滤
     * @param limit       返回数量
     * @return 匹配的节点列表
     */
    List<GraphNodeVO> searchNodes(String keyword, List<String> entityTypes, Integer limit);

    /**
     * 查询节点详情及邻居
     *
     * @param nodeId 节点ID
     * @param depth  遍历深度（1=直接邻居，2=二度关系）
     * @return 节点详情 + 邻居节点 + 关系
     */
    GraphVisualizationVO getNodeDetail(Long nodeId, Integer depth);

    /**
     * 查询最短路径
     *
     * @param fromNodeId 起始节点ID
     * @param toNodeId   目标节点ID
     * @param maxDepth   最大搜索深度
     * @return 路径上的节点和边
     */
    GraphVisualizationVO getShortestPath(Long fromNodeId, Long toNodeId, Integer maxDepth);

    /**
     * 创建或更新节点（文档上传/编辑时调用）
     *
     * @param entityType 实体类型
     * @param entityId   来源实体ID
     * @param name       节点名称
     * @param properties 扩展属性
     * @return 节点ID
     */
    Long createOrUpdateNode(String entityType, Long entityId, String name, String properties);

    /**
     * 创建关系
     *
     * @param fromEntityType 起始实体类型
     * @param fromEntityId   起始实体ID
     * @param toEntityType   目标实体类型
     * @param toEntityId     目标实体ID
     * @param relationType   关系类型
     * @param weight         权重
     * @param properties     扩展属性
     */
    void createRelation(String fromEntityType, Long fromEntityId,
                        String toEntityType, Long toEntityId,
                        String relationType, Double weight, String properties);

    /**
     * 批量创建关系（文档上传时一次性创建多种关系）
     *
     * @param relations 关系列表
     */
    void batchCreateRelations(List<RelationCreateDTO> relations);

    /**
     * 删除节点及其所有关系
     *
     * @param entityType 实体类型
     * @param entityId   来源实体ID
     */
    void deleteNode(String entityType, Long entityId);

    /**
     * 删除关系（按关系ID）
     *
     * @param relationId 关系ID
     */
    void deleteRelation(Long relationId);

    /**
     * 删除指定实体的指定类型关系（用于更新时清理旧关系）
     *
     * @param entityType   实体类型
     * @param entityId     来源实体ID
     * @param relationType 关系类型
     */
    void deleteRelationsByEntity(String entityType, Long entityId, String relationType);

    /**
     * 获取图谱统计信息
     *
     * @return 各类型节点数量、关系总数
     */
    Map<String, Object> getStats();

    /**
     * 获取文档的相关文档（基于图谱关系）
     *
     * @param docId 文档ID（document.id）
     * @param limit 返回数量限制
     * @return 相关文档列表，按相关度降序
     */
    List<RelatedDocumentVO> getRelatedDocuments(Long docId, Integer limit);

    /**
     * 批量导入实体关系（CSV）
     *
     * @param file CSV 文件内容
     * @return 导入结果
     */
    Map<String, Object> importRelations(byte[] file);

    /**
     * 关系创建 DTO
     */
    record RelationCreateDTO(
            String fromEntityType,
            Long fromEntityId,
            String toEntityType,
            Long toEntityId,
            String relationType,
            Double weight,
            String properties
    ) {}

}
