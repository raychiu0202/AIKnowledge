package cn.iocoder.aios.module.graph.controller;

import cn.iocoder.aios.framework.common.pojo.CommonResult;
import cn.iocoder.aios.module.graph.controller.vo.*;
import cn.iocoder.aios.module.graph.service.GraphService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

import static cn.iocoder.aios.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 知识图谱管理")
@RestController
@RequestMapping("/graph")
@Validated
public class GraphController {

    @Resource
    private GraphService graphService;

    @GetMapping("/node/{id}/neighbors")
    @Operation(summary = "查询节点邻居")
    @Parameter(name = "id", description = "节点ID", required = true)
    @Parameter(name = "depth", description = "深度")
    @PreAuthorize("@ss.hasPermission('graph:view')")
    public CommonResult<Map<String, Object>> getNodeNeighbors(
            @PathVariable("id") String id,
            @RequestParam(value = "depth", defaultValue = "1") Integer depth) {
        return success(graphService.getNodeNeighbors(id, depth));
    }

    @PostMapping("/path")
    @Operation(summary = "查询最短路径")
    @PreAuthorize("@ss.hasPermission('graph:view')")
    public CommonResult<Map<String, Object>> getShortestPath(@Valid @RequestBody Map<String, Object> req) {
        String fromId = (String) req.get("fromId");
        String toId = (String) req.get("toId");
        Integer maxDepth = (Integer) req.getOrDefault("maxDepth", 5);
        return success(graphService.getShortestPath(fromId, toId, maxDepth));
    }

    @PostMapping("/relation")
    @Operation(summary = "添加关系")
    @PreAuthorize("@ss.hasPermission('graph:edit')")
    public CommonResult<String> addRelation(@Valid @RequestBody Map<String, Object> req) {
        String fromId = (String) req.get("fromId");
        String toId = (String) req.get("toId");
        String relationType = (String) req.get("relationType");
        @SuppressWarnings("unchecked")
        Map<String, Object> properties = (Map<String, Object>) req.get("properties");
        return success(graphService.addRelation(fromId, toId, relationType, properties));
    }

    @GetMapping("/visualization")
    @Operation(summary = "图谱可视化数据")
    @Parameter(name = "label", description = "节点标签过滤")
    @Parameter(name = "limit", description = "返回数量")
    @PreAuthorize("@ss.hasPermission('graph:view')")
    public CommonResult<GraphVisualizationVO> getVisualizationData(
            @RequestParam(value = "label", required = false) String label,
            @RequestParam(value = "limit", defaultValue = "100") Integer limit) {
        return success(graphService.getVisualizationData(label, limit));
    }

    @PostMapping("/search")
    @Operation(summary = "图谱搜索")
    @PreAuthorize("@ss.hasPermission('graph:view')")
    public CommonResult<List<GraphNodeVO>> searchGraph(@Valid @RequestBody Map<String, Object> req) {
        String keyword = (String) req.get("keyword");
        @SuppressWarnings("unchecked")
        List<String> nodeLabels = (List<String>) req.get("nodeLabels");
        Integer limit = (Integer) req.getOrDefault("limit", 20);
        return success(graphService.searchGraph(keyword, nodeLabels, limit));
    }

    @PostMapping("/import")
    @Operation(summary = "批量导入实体关系")
    @PreAuthorize("@ss.hasPermission('graph:import')")
    public CommonResult<Map<String, Object>> importRelations(
            @RequestParam("file") MultipartFile file) throws Exception {
        return success(graphService.importRelations(file.getBytes()));
    }

}
