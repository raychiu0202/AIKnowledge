package cn.iocoder.aios.module.graph.service.impl;

import cn.iocoder.aios.module.graph.controller.vo.GraphEdgeVO;
import cn.iocoder.aios.module.graph.controller.vo.GraphNodeVO;
import cn.iocoder.aios.module.graph.controller.vo.GraphVisualizationVO;
import cn.iocoder.aios.module.graph.controller.vo.RelatedDocumentVO;
import cn.iocoder.aios.module.graph.entity.GraphNodeDO;
import cn.iocoder.aios.module.graph.entity.GraphRelationDO;
import cn.iocoder.aios.module.graph.enums.GraphEntityType;
import cn.iocoder.aios.module.graph.enums.GraphRelationType;
import cn.iocoder.aios.module.graph.repository.GraphNodeMapper;
import cn.iocoder.aios.module.graph.repository.GraphRelationMapper;
import cn.iocoder.aios.module.graph.service.GraphService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 知识图谱 Service 实现类
 *
 * MySQL 为主存储。Neo4j 可选，启用时通过 Neo4jProperties 配置连接。
 * 所有图谱查询基于 MySQL 实现，Neo4j 用于高级图算法（路径查询等）。
 */
@Service
@Slf4j
public class GraphServiceImpl implements GraphService {

    @Resource
    private GraphNodeMapper graphNodeMapper;

    @Resource
    private GraphRelationMapper graphRelationMapper;

    @Resource
    private ObjectMapper objectMapper;

    // ==================== 查询接口 ====================

    @Override
    public List<RelatedDocumentVO> getRelatedDocuments(Long docId, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }

        // 1. 找到文档对应的图谱节点
        GraphNodeDO docNode = graphNodeMapper.selectByEntity("DOCUMENT", docId);
        if (docNode == null) {
            return Collections.emptyList();
        }

        // 2. 获取该节点的所有关系
        List<GraphRelationDO> relations = graphRelationMapper.selectByNodeId(docNode.getId());

        // 3. 收集候选文档及其分数
        Map<Long, Double> candidateScores = new HashMap<>(); // entityId -> score
        Map<Long, String> candidateRelationType = new HashMap<>(); // entityId -> 主要关系类型

        for (GraphRelationDO rel : relations) {
            Long neighborId = rel.getFromNodeId().equals(docNode.getId())
                    ? rel.getToNodeId() : rel.getFromNodeId();

            GraphNodeDO neighbor = graphNodeMapper.selectById(neighborId);
            if (neighbor == null) continue;

            double weight = rel.getWeight() != null ? rel.getWeight().doubleValue() : 1.0;

            switch (neighbor.getEntityType()) {
                case "DOCUMENT":
                    // 直接关联的文档（SIMILAR_TO / REFERENCES）
                    double score = 0;
                    if ("SIMILAR_TO".equals(rel.getRelationType())) {
                        score = weight * 0.5;
                    } else if ("REFERENCES".equals(rel.getRelationType())) {
                        score = weight * 0.4;
                    } else {
                        score = weight * 0.2;
                    }
                    candidateScores.merge(neighbor.getEntityId(), score, Double::sum);
                    candidateRelationType.putIfAbsent(neighbor.getEntityId(), rel.getRelationType());
                    break;

                case "TAG":
                case "CONCEPT":
                case "CATEGORY":
                    // 二度追踪：找共享同类节点（标签/概念/分类）的其他文档
                    List<GraphRelationDO> tagRels = graphRelationMapper.selectByNodeId(neighborId);
                    for (GraphRelationDO tagRel : tagRels) {
                        Long docNeighborId = tagRel.getFromNodeId().equals(neighborId)
                                ? tagRel.getToNodeId() : tagRel.getFromNodeId();
                        if (docNeighborId.equals(docNode.getId())) continue;

                        GraphNodeDO docNeighbor = graphNodeMapper.selectById(docNeighborId);
                        if (docNeighbor == null || !"DOCUMENT".equals(docNeighbor.getEntityType())) continue;

                        double tagScore = 0.15; // 每个共享标签/概念/分类的分数
                        if ("CATEGORY".equals(neighbor.getEntityType())) {
                            tagScore = 0.1;
                        } else if ("CONCEPT".equals(neighbor.getEntityType())) {
                            tagScore = 0.2;
                        }
                        candidateScores.merge(docNeighbor.getEntityId(), tagScore, Double::sum);
                        candidateRelationType.putIfAbsent(docNeighbor.getEntityId(),
                                "SHARED_" + neighbor.getEntityType());
                    }
                    break;
            }
        }

        // 4. 排除自身，排序，截取
        candidateScores.remove(docId);

        return candidateScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> {
                    Long entityId = entry.getKey();
                    Double relevanceScore = Math.min(1.0, entry.getValue());

                    // 查找文档节点获取详细信息
                    GraphNodeDO node = graphNodeMapper.selectByEntity("DOCUMENT", entityId);

                    RelatedDocumentVO vo = new RelatedDocumentVO();
                    vo.setDocId(entityId);
                    vo.setTitle(node != null ? node.getName() : "未知文档");
                    vo.setRelevanceScore(Math.round(relevanceScore * 100.0) / 100.0);

                    String relType = candidateRelationType.getOrDefault(entityId, "UNKNOWN");
                    vo.setRelationType(relType);
                    vo.setRelationLabel(getRelationLabel(relType));

                    if (node != null) {
                        vo.setDescription(node.getDescription());
                        // 从 properties JSON 提取分类信息
                        if (node.getProperties() != null && !node.getProperties().isBlank()) {
                            try {
                                Map<String, Object> props = objectMapper.readValue(node.getProperties(), Map.class);
                                if (props.containsKey("category")) {
                                    vo.setCategoryName(String.valueOf(props.get("category")));
                                }
                            } catch (JsonProcessingException ignored) {
                            }
                        }
                    }
                    return vo;
                })
                .collect(Collectors.toList());
    }

    private String getRelationLabel(String relationType) {
        if (relationType == null) return "关联";
        switch (relationType) {
            case "SIMILAR_TO": return "内容相似";
            case "REFERENCES": return "互相引用";
            case "SHARED_TAG": return "共享标签";
            case "SHARED_CONCEPT": return "共享概念";
            case "SHARED_CATEGORY": return "同分类";
            case "MENTIONS": return "提及相同概念";
            default: return "关联";
        }
    }

    @Override
    public GraphVisualizationVO getVisualizationData(String keyword, List<String> entityTypes,
                                                      List<String> relationTypes, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 100;
        }

        // 1. 查询节点
        List<GraphNodeDO> nodes;
        if (keyword != null && !keyword.isBlank()) {
            nodes = graphNodeMapper.searchByName(keyword);
        } else if (entityTypes != null && !entityTypes.isEmpty()) {
            nodes = graphNodeMapper.selectByEntityTypes(entityTypes);
        } else {
            // 查询全部，限制数量
            nodes = graphNodeMapper.selectList(); // 基于框架的 selectList
        }

        // 截断
        if (nodes.size() > limit) {
            nodes = nodes.subList(0, limit);
        }

        // 2. 收集节点ID，查询相关关系
        Set<Long> nodeIds = nodes.stream().map(GraphNodeDO::getId).collect(Collectors.toSet());
        List<GraphRelationDO> relations = new ArrayList<>();
        for (Long nodeId : nodeIds) {
            relations.addAll(graphRelationMapper.selectByNodeId(nodeId));
        }

        // 按关系类型过滤
        if (relationTypes != null && !relationTypes.isEmpty()) {
            Set<String> typeSet = new HashSet<>(relationTypes);
            relations = relations.stream()
                    .filter(r -> typeSet.contains(r.getRelationType()))
                    .collect(Collectors.toList());
        }

        // 去重（双向查询可能重复）
        relations = relations.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(GraphRelationDO::getId, r -> r, (a, b) -> a),
                        m -> new ArrayList<>(m.values())
                ));

        // 补充关系中涉及但不在初始节点集合中的节点
        for (GraphRelationDO rel : relations) {
            if (!nodeIds.contains(rel.getFromNodeId())) {
                GraphNodeDO n = graphNodeMapper.selectById(rel.getFromNodeId());
                if (n != null) nodes.add(n);
                nodeIds.add(rel.getFromNodeId());
            }
            if (!nodeIds.contains(rel.getToNodeId())) {
                GraphNodeDO n = graphNodeMapper.selectById(rel.getToNodeId());
                if (n != null) nodes.add(n);
                nodeIds.add(rel.getToNodeId());
            }
        }

        // 3. 构建 VO
        return buildVisualizationVO(nodes, relations);
    }

    @Override
    public List<GraphNodeVO> searchNodes(String keyword, List<String> entityTypes, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 20;
        }
        List<GraphNodeDO> nodes = graphNodeMapper.searchByName(keyword);

        if (entityTypes != null && !entityTypes.isEmpty()) {
            Set<String> typeSet = new HashSet<>(entityTypes);
            nodes = nodes.stream()
                    .filter(n -> typeSet.contains(n.getEntityType()))
                    .collect(Collectors.toList());
        }

        return nodes.stream()
                .limit(limit)
                .map(this::toNodeVO)
                .collect(Collectors.toList());
    }

    @Override
    public GraphVisualizationVO getNodeDetail(Long nodeId, Integer depth) {
        if (depth == null || depth < 1) {
            depth = 1;
        }

        GraphNodeDO node = graphNodeMapper.selectById(nodeId);
        if (node == null) {
            GraphVisualizationVO vo = new GraphVisualizationVO();
            vo.setNodes(Collections.emptyList());
            vo.setEdges(Collections.emptyList());
            return vo;
        }

        // BFS 遍历邻居
        Set<Long> visited = new HashSet<>();
        List<GraphNodeDO> allNodes = new ArrayList<>();
        List<GraphRelationDO> allRelations = new ArrayList<>();
        Queue<Long> queue = new LinkedList<>();
        queue.add(nodeId);
        visited.add(nodeId);

        for (int d = 0; d < depth && !queue.isEmpty(); d++) {
            int size = queue.size();
            for (int i = 0; i < size; i++) {
                Long currentId = queue.poll();
                List<GraphRelationDO> rels = graphRelationMapper.selectByNodeId(currentId);
                for (GraphRelationDO rel : rels) {
                    allRelations.add(rel);
                    Long neighborId = rel.getFromNodeId().equals(currentId)
                            ? rel.getToNodeId() : rel.getFromNodeId();
                    if (!visited.contains(neighborId)) {
                        visited.add(neighborId);
                        queue.add(neighborId);
                        GraphNodeDO neighbor = graphNodeMapper.selectById(neighborId);
                        if (neighbor != null) allNodes.add(neighbor);
                    }
                }
            }
        }

        // 加上中心节点
        allNodes.add(node);

        return buildVisualizationVO(allNodes, allRelations);
    }

    @Override
    public GraphVisualizationVO getShortestPath(Long fromNodeId, Long toNodeId, Integer maxDepth) {
        if (maxDepth == null || maxDepth < 1) {
            maxDepth = 5;
        }

        // BFS 找最短路径
        Set<Long> visited = new HashSet<>();
        Map<Long, GraphRelationDO> parent = new HashMap<>(); // node -> incoming relation
        Map<Long, Long> parentMap = new HashMap<>(); // node -> parent node
        Queue<Long> queue = new LinkedList<>();
        queue.add(fromNodeId);
        visited.add(fromNodeId);

        boolean found = false;
        for (int d = 0; d < maxDepth && !queue.isEmpty() && !found; d++) {
            int size = queue.size();
            for (int i = 0; i < size && !found; i++) {
                Long currentId = queue.poll();
                List<GraphRelationDO> rels = graphRelationMapper.selectByNodeId(currentId);
                for (GraphRelationDO rel : rels) {
                    Long neighborId = rel.getFromNodeId().equals(currentId)
                            ? rel.getToNodeId() : rel.getFromNodeId();
                    if (!visited.contains(neighborId)) {
                        visited.add(neighborId);
                        parent.put(neighborId, rel);
                        parentMap.put(neighborId, currentId);
                        if (neighborId.equals(toNodeId)) {
                            found = true;
                            break;
                        }
                        queue.add(neighborId);
                    }
                }
            }
        }

        List<GraphNodeDO> pathNodes = new ArrayList<>();
        List<GraphRelationDO> pathRelations = new ArrayList<>();

        if (found) {
            // 回溯路径
            Set<Long> pathNodeIds = new HashSet<>();
            List<GraphRelationDO> pathRels = new ArrayList<>();
            Long cur = toNodeId;
            while (!cur.equals(fromNodeId)) {
                GraphRelationDO rel = parent.get(cur);
                pathRels.add(rel);
                pathNodeIds.add(cur);
                pathNodeIds.add(parentMap.get(cur));
                cur = parentMap.get(cur);
            }
            pathNodeIds.add(fromNodeId);

            for (Long nodeId : pathNodeIds) {
                GraphNodeDO n = graphNodeMapper.selectById(nodeId);
                if (n != null) pathNodes.add(n);
            }
            pathRelations = pathRels;
        }

        return buildVisualizationVO(pathNodes, pathRelations);
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        Map<String, Integer> typeCounts = new LinkedHashMap<>();
        for (GraphEntityType type : GraphEntityType.values()) {
            long count = graphNodeMapper.selectCount(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<GraphNodeDO>()
                            .eq(GraphNodeDO::getEntityType, type.getCode())
                            .eq(GraphNodeDO::getStatus, 0));
            typeCounts.put(type.getCode(), (int) count);
        }
        stats.put("nodeTypeCounts", typeCounts);
        stats.put("totalNodes", typeCounts.values().stream().mapToInt(Integer::intValue).sum());
        long totalEdges = graphRelationMapper.selectCount();
        stats.put("totalEdges", totalEdges);
        return stats;
    }

    // ==================== 写入接口 ====================

    @Override
    public Long createOrUpdateNode(String entityType, Long entityId, String name, String properties) {
        GraphNodeDO existing = graphNodeMapper.selectByEntity(entityType, entityId);
        if (existing != null) {
            // 更新
            existing.setName(name);
            existing.setProperties(properties);
            graphNodeMapper.updateById(existing);
            return existing.getId();
        }

        GraphNodeDO node = GraphNodeDO.builder()
                .entityType(entityType)
                .entityId(entityId)
                .name(name)
                .properties(properties)
                .status(0)
                .build();
        graphNodeMapper.insert(node);
        return node.getId();
    }

    @Override
    public void createRelation(String fromEntityType, Long fromEntityId,
                                String toEntityType, Long toEntityId,
                                String relationType, Double weight, String properties) {
        GraphNodeDO fromNode = graphNodeMapper.selectByEntity(fromEntityType, fromEntityId);
        GraphNodeDO toNode = graphNodeMapper.selectByEntity(toEntityType, toEntityId);
        if (fromNode == null || toNode == null) {
            log.warn("创建关系失败：节点不存在 from={}/{} to={}/{}",
                    fromEntityType, fromEntityId, toEntityType, toEntityId);
            return;
        }

        // 检查是否已存在
        GraphRelationDO existing = graphRelationMapper.selectByFromAndTo(
                fromNode.getId(), toNode.getId(), relationType);
        if (existing != null) {
            // 更新权重
            existing.setWeight(BigDecimal.valueOf(weight != null ? weight : 1.0));
            existing.setProperties(properties);
            graphRelationMapper.updateById(existing);
            return;
        }

        GraphRelationDO relation = GraphRelationDO.builder()
                .fromNodeId(fromNode.getId())
                .toNodeId(toNode.getId())
                .relationType(relationType)
                .weight(BigDecimal.valueOf(weight != null ? weight : 1.0))
                .properties(properties)
                .build();
        graphRelationMapper.insert(relation);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCreateRelations(List<RelationCreateDTO> relations) {
        for (RelationCreateDTO dto : relations) {
            createRelation(dto.fromEntityType(), dto.fromEntityId(),
                    dto.toEntityType(), dto.toEntityId(),
                    dto.relationType(), dto.weight(), dto.properties());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNode(String entityType, Long entityId) {
        GraphNodeDO node = graphNodeMapper.selectByEntity(entityType, entityId);
        if (node == null) {
            return;
        }
        // 删除所有关系
        List<GraphRelationDO> relations = graphRelationMapper.selectByNodeId(node.getId());
        for (GraphRelationDO rel : relations) {
            graphRelationMapper.deleteById(rel.getId());
        }
        // 删除节点
        graphNodeMapper.deleteById(node.getId());
    }

    @Override
    public void deleteRelation(Long relationId) {
        graphRelationMapper.deleteById(relationId);
    }

    @Override
    public void deleteRelationsByEntity(String entityType, Long entityId, String relationType) {
        GraphNodeDO node = graphNodeMapper.selectByEntity(entityType, entityId);
        if (node == null) {
            return;
        }
        List<GraphRelationDO> relations = graphRelationMapper.selectByNodeIdAndRelationType(
                node.getId(), relationType);
        for (GraphRelationDO rel : relations) {
            graphRelationMapper.deleteById(rel.getId());
        }
    }

    @Override
    public Map<String, Object> importRelations(byte[] file) {
        Map<String, Object> result = new HashMap<>();
        try {
            String content = new String(file);
            String[] lines = content.split("\n");
            int success = 0;
            int failed = 0;
            List<String> errors = new ArrayList<>();

            // 跳过标题行
            for (int i = 1; i < lines.length; i++) {
                String line = lines[i].trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 5) {
                    failed++;
                    errors.add("第" + (i + 1) + "行：字段不足");
                    continue;
                }
                try {
                    createRelation(parts[0].trim(), Long.parseLong(parts[1].trim()),
                            parts[2].trim(), Long.parseLong(parts[3].trim()),
                            parts[4].trim(), 1.0, null);
                    success++;
                } catch (Exception e) {
                    failed++;
                    errors.add("第" + (i + 1) + "行：" + e.getMessage());
                }
            }
            result.put("totalRelations", success + failed);
            result.put("successRelations", success);
            result.put("failedRelations", failed);
            result.put("errors", errors);
        } catch (Exception e) {
            result.put("error", "文件解析失败：" + e.getMessage());
        }
        return result;
    }

    // ==================== 内部方法 ====================

    private GraphVisualizationVO buildVisualizationVO(List<GraphNodeDO> nodes, List<GraphRelationDO> relations) {
        GraphVisualizationVO vo = new GraphVisualizationVO();

        // 节点 VO
        vo.setNodes(nodes.stream().map(this::toNodeVO).collect(Collectors.toList()));

        // 边 VO
        vo.setEdges(relations.stream().map(this::toEdgeVO).collect(Collectors.toList()));

        // 统计
        GraphVisualizationVO.Stats stats = new GraphVisualizationVO.Stats();
        stats.setTotalNodes(nodes.size());
        stats.setTotalEdges(relations.size());
        Map<String, Integer> typeCounts = nodes.stream()
                .collect(Collectors.groupingBy(GraphNodeDO::getEntityType,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)));
        stats.setNodeTypeCounts(typeCounts);
        vo.setStats(stats);

        return vo;
    }

    private GraphNodeVO toNodeVO(GraphNodeDO node) {
        GraphNodeVO vo = new GraphNodeVO();
        vo.setId(node.getId());
        vo.setEntityType(node.getEntityType());
        vo.setEntityId(node.getEntityId());
        vo.setName(node.getName());
        vo.setDescription(node.getDescription());
        vo.setColor(getEntityTypeColor(node.getEntityType()));

        // 解析 properties JSON
        if (node.getProperties() != null && !node.getProperties().isBlank()) {
            try {
                vo.setProperties(objectMapper.readValue(node.getProperties(), Object.class));
            } catch (JsonProcessingException e) {
                vo.setProperties(node.getProperties());
            }
        }

        // 计算关联数量
        long count = graphRelationMapper.selectByNodeId(node.getId()).size();
        vo.setRelationCount((int) count);

        return vo;
    }

    private GraphEdgeVO toEdgeVO(GraphRelationDO relation) {
        GraphEdgeVO vo = new GraphEdgeVO();
        vo.setSource(relation.getFromNodeId());
        vo.setTarget(relation.getToNodeId());
        vo.setRelationType(relation.getRelationType());
        vo.setWeight(relation.getWeight());

        // 获取关系类型的中文名称
        try {
            GraphRelationType type = GraphRelationType.valueOf(relation.getRelationType());
            vo.setRelationName(type.getName());
        } catch (IllegalArgumentException e) {
            vo.setRelationName(relation.getRelationType());
        }

        if (relation.getProperties() != null && !relation.getProperties().isBlank()) {
            try {
                vo.setProperties(objectMapper.readValue(relation.getProperties(), Object.class));
            } catch (JsonProcessingException e) {
                vo.setProperties(relation.getProperties());
            }
        }

        return vo;
    }

    private String getEntityTypeColor(String entityType) {
        try {
            return GraphEntityType.valueOf(entityType).getColor();
        } catch (IllegalArgumentException e) {
            return "#909399"; // 默认灰色
        }
    }

}
