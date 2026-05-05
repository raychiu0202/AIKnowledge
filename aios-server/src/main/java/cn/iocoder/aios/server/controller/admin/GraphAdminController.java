package cn.iocoder.aios.server.controller.admin;

import cn.iocoder.aios.framework.common.pojo.CommonResult;
import cn.iocoder.aios.server.listener.DocumentGraphSyncListener;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.Map;

import static cn.iocoder.aios.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - 知识图谱管理
 */
@Tag(name = "管理后台 - 知识图谱管理")
@RestController
@RequestMapping("/graph")
@Validated
public class GraphAdminController {

    @Resource
    private DocumentGraphSyncListener documentGraphSyncListener;

    @PostMapping("/sync-documents")
    @Operation(summary = "同步所有文档到图谱", description = "将所有文档的分类/标签关系同步到知识图谱，用于初始化或修复数据")
    @PreAuthorize("@ss.hasPermission('graph:edit')")
    public CommonResult<Map<String, Object>> syncAllDocuments() {
        return success(documentGraphSyncListener.syncAllDocuments());
    }

}
