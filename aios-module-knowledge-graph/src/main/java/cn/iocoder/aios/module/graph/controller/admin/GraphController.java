package cn.iocoder.aios.module.graph.controller.admin;

import cn.iocoder.aios.framework.common.pojo.CommonResult;
import cn.iocoder.aios.module.graph.controller.vo.GraphNodeVO;
import cn.iocoder.aios.module.graph.controller.vo.GraphVisualizationVO;
import cn.iocoder.aios.module.graph.controller.vo.RelatedDocumentVO;
import cn.iocoder.aios.module.graph.service.GraphService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

import static cn.iocoder.aios.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - 知识图谱
 *
 * 主要服务于搜索页的「图谱视图」，同时提供独立的图谱管理接口
 */
@Tag(name = "管理后台 - 知识图谱")
@RestController
@RequestMapping("/graph")
@Validated
public class GraphController {

    @Resource
    private GraphService graphService;

    @GetMapping("/visualization")
    @Operation(summary = "获取图谱可视化数据", description = "搜索页图谱视图调用，支持关键词搜索和类型过滤")
    @PreAuthorize("@ss.hasPermission('search:query')")
    public CommonResult<GraphVisualizationVO> getVisualizationData(
            @Parameter(description = "搜索关键词") @RequestParam(value = "keyword", required = false) String keyword,
            @Parameter(description = "实体类型过滤，逗号分隔") @RequestParam(value = "entityTypes", required = false) List<String> entityTypes,
            @Parameter(description = "关系类型过滤，逗号分隔") @RequestParam(value = "relationTypes", required = false) List<String> relationTypes,
            @Parameter(description = "返回节点数量限制") @RequestParam(value = "limit", defaultValue = "100") Integer limit) {
        return success(graphService.getVisualizationData(keyword, entityTypes, relationTypes, limit));
    }

    @PostMapping("/search")
    @Operation(summary = "搜索图谱节点")
    @PreAuthorize("@ss.hasPermission('search:query')")
    public CommonResult<List<GraphNodeVO>> searchNodes(@RequestBody Map<String, Object> req) {
        String keyword = (String) req.get("keyword");
        @SuppressWarnings("unchecked")
        List<String> entityTypes = (List<String>) req.get("entityTypes");
        Integer limit = (Integer) req.getOrDefault("limit", 20);
        return success(graphService.searchNodes(keyword, entityTypes, limit));
    }

    @GetMapping("/node/{id}")
    @Operation(summary = "查询节点详情及邻居")
    @PreAuthorize("@ss.hasPermission('search:query')")
    public CommonResult<GraphVisualizationVO> getNodeDetail(
            @PathVariable("id") Long id,
            @Parameter(description = "遍历深度") @RequestParam(value = "depth", defaultValue = "1") Integer depth) {
        return success(graphService.getNodeDetail(id, depth));
    }

    @PostMapping("/path")
    @Operation(summary = "查询最短路径")
    @PreAuthorize("@ss.hasPermission('search:query')")
    public CommonResult<GraphVisualizationVO> getShortestPath(@RequestBody Map<String, Object> req) {
        Long fromId = Long.valueOf(req.get("fromNodeId").toString());
        Long toId = Long.valueOf(req.get("toNodeId").toString());
        Integer maxDepth = (Integer) req.getOrDefault("maxDepth", 5);
        return success(graphService.getShortestPath(fromId, toId, maxDepth));
    }

    @GetMapping("/stats")
    @Operation(summary = "获取图谱统计信息")
    @PreAuthorize("@ss.hasPermission('search:query')")
    public CommonResult<Map<String, Object>> getStats() {
        return success(graphService.getStats());
    }

    @GetMapping("/related-documents")
    @Operation(summary = "获取文档的相关文档", description = "基于图谱关系（SIMILAR_TO、REFERENCES、共享标签/概念）查找相关文档")
    @PreAuthorize("@ss.hasPermission('search:query')")
    public CommonResult<List<RelatedDocumentVO>> getRelatedDocuments(
            @Parameter(description = "文档ID") @RequestParam("docId") Long docId,
            @Parameter(description = "返回数量") @RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        return success(graphService.getRelatedDocuments(docId, limit));
    }

    @PostMapping("/node")
    @Operation(summary = "创建或更新节点")
    @PreAuthorize("@ss.hasPermission('graph:edit')")
    public CommonResult<Long> createOrUpdateNode(@RequestBody Map<String, Object> req) {
        String entityType = (String) req.get("entityType");
        Long entityId = Long.valueOf(req.get("entityId").toString());
        String name = (String) req.get("name");
        String properties = req.get("properties") != null ? req.get("properties").toString() : null;
        return success(graphService.createOrUpdateNode(entityType, entityId, name, properties));
    }

    @PostMapping("/relation")
    @Operation(summary = "创建关系")
    @PreAuthorize("@ss.hasPermission('graph:edit')")
    public CommonResult<Boolean> createRelation(@RequestBody Map<String, Object> req) {
        String fromEntityType = (String) req.get("fromEntityType");
        Long fromEntityId = Long.valueOf(req.get("fromEntityId").toString());
        String toEntityType = (String) req.get("toEntityType");
        Long toEntityId = Long.valueOf(req.get("toEntityId").toString());
        String relationType = (String) req.get("relationType");
        Double weight = req.get("weight") != null ? Double.valueOf(req.get("weight").toString()) : 1.0;
        String properties = req.get("properties") != null ? req.get("properties").toString() : null;
        graphService.createRelation(fromEntityType, fromEntityId, toEntityType, toEntityId,
                relationType, weight, properties);
        return success(true);
    }

    @DeleteMapping("/node")
    @Operation(summary = "删除节点及其关系")
    @PreAuthorize("@ss.hasPermission('graph:edit')")
    public CommonResult<Boolean> deleteNode(@RequestParam("entityType") String entityType,
                                             @RequestParam("entityId") Long entityId) {
        graphService.deleteNode(entityType, entityId);
        return success(true);
    }

    @DeleteMapping("/relation")
    @Operation(summary = "删除关系")
    @PreAuthorize("@ss.hasPermission('graph:edit')")
    public CommonResult<Boolean> deleteRelation(@RequestParam("id") Long id) {
        graphService.deleteRelation(id);
        return success(true);
    }

    @PostMapping("/import")
    @Operation(summary = "批量导入实体关系（CSV）")
    @PreAuthorize("@ss.hasPermission('graph:import')")
    public CommonResult<Map<String, Object>> importRelations(@RequestParam("file") MultipartFile file) throws Exception {
        return success(graphService.importRelations(file.getBytes()));
    }

}
