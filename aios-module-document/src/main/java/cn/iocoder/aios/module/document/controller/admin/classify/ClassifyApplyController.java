package cn.iocoder.aios.module.document.controller.admin.classify;

import cn.iocoder.aios.framework.common.pojo.CommonResult;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyApplyReqVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyBatchReqVO;
import cn.iocoder.aios.module.document.service.classify.ClassifyApplyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;

import static cn.iocoder.aios.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 分级标注")
@RestController
@RequestMapping("/classify/apply")
@Validated
public class ClassifyApplyController {

    @Resource
    private ClassifyApplyService classifyApplyService;

    @PostMapping("/mark")
    @Operation(summary = "手动标注文档密级")
    @PreAuthorize("@ss.hasPermission('classify:apply:mark')")
    public CommonResult<Boolean> markDocument(@Valid @RequestBody ClassifyApplyReqVO reqVO) {
        classifyApplyService.markDocument(reqVO);
        return success(true);
    }

    @PostMapping("/batch")
    @Operation(summary = "批量标注文档密级")
    @PreAuthorize("@ss.hasPermission('classify:apply:batch')")
    public CommonResult<Boolean> batchMarkDocuments(@Valid @RequestBody ClassifyBatchReqVO reqVO) {
        classifyApplyService.batchMarkDocuments(reqVO);
        return success(true);
    }

    @GetMapping("/suggest")
    @Operation(summary = "AI建议密级等级")
    public CommonResult<Integer> suggestLevel(@RequestParam("documentId") Long documentId) {
        return success(classifyApplyService.suggestLevel(documentId));
    }

}
