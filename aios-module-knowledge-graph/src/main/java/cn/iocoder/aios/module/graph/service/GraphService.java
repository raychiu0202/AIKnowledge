package cn.iocoder.aios.module.graph.service;

import cn.iocoder.aios.module.graph.controller.vo.GraphEdgeVO;
import cn.iocoder.aios.module.graph.controller.vo.GraphNodeVO;
import cn.iocoder.aios.module.graph.controller.vo.GraphVisualizationVO;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 知识图谱 Service 接口
 *
 * @author AI Knowledge Team
 */
public interface GraphService {

    /**
     * 查询节点邻居
     *
     * @param nodeId 节点ID
     * @param depth 深度
     * @return 邻居节点和关系
     */
    Map<String, Object> getNodeNeighbors(String nodeId, Integer depth);

    /**
     * 查询最短路径
     *
     * @param fromId 起始节点ID
     * @param toId 目标节点ID
     * @param maxDepth 最大深度
     * @return 路径信息
     */
    Map<String, Object> getShortestPath(String fromId, String toId, Integer maxDepth);

    /**
     * 添加关系
     *
     * @param fromId 起始节点ID
     * @param toId 目标节点ID
     * @param relationType 关系类型
     * @param properties 关系属性
     * @return 关系ID
     */
    String addRelation(String fromId, String toId, String relationType, Map<String, Object> properties);

    /**
     * 图谱可视化数据
     *
     * @param label 节点标签过滤
     * @param limit 返回数量
     * @return 可视化数据
     */
    GraphVisualizationVO getVisualizationData(String label, Integer limit);

    /**
     * 图谱搜索
     *
     * @param keyword 关键词
     * @param nodeLabels 节点标签
     * @param limit 数量限制
     * @return 搜索结果
     */
    List<GraphNodeVO> searchGraph(String keyword, List<String> nodeLabels, Integer limit);

    /**
     * 批量导入实体关系
     *
     * @param file CSV文件
     * @return 导入结果
     */
    Map<String, Object> importRelations(byte[] file);

}
