package cn.iocoder.aios.server.controller;

import cn.iocoder.aios.framework.common.enums.CommonStatusEnum;
import cn.iocoder.aios.framework.common.pojo.CommonResult;
import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.module.ai.controller.admin.knowledge.vo.segment.AiKnowledgeSegmentPageReqVO;
import cn.iocoder.aios.module.ai.controller.admin.knowledge.vo.segment.AiKnowledgeSegmentSaveReqVO;
import cn.iocoder.aios.module.ai.controller.admin.knowledge.vo.segment.AiKnowledgeSegmentUpdateStatusReqVO;
import cn.iocoder.aios.module.ai.dal.dataobject.knowledge.AiKnowledgeDocumentDO;
import cn.iocoder.aios.module.ai.dal.dataobject.knowledge.AiKnowledgeSegmentDO;
import cn.iocoder.aios.module.ai.dal.mysql.knowledge.AiKnowledgeDocumentMapper;
import cn.iocoder.aios.module.ai.service.knowledge.AiKnowledgeSegmentService;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentDO;
import cn.iocoder.aios.module.document.service.DocumentService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.context.annotation.Lazy;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.aios.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - 文档分段管理
 * 桥接文档管理模块和 AI 知识库模块
 */
@Tag(name = "管理后台 - 文档分段")
@RestController
@RequestMapping("/document/document")
@Validated
public class DocumentSegmentController {

    @Resource
    private DocumentService documentService;

    @Resource
    private AiKnowledgeDocumentMapper knowledgeDocumentMapper;

    @Resource
    @Lazy
    private AiKnowledgeSegmentService knowledgeSegmentService;

    @GetMapping("/vectorization-status")
    @Operation(summary = "获取文档向量化状态")
    @Parameter(name = "id", description = "文档ID", required = true)
    public CommonResult<Map<String, Object>> getVectorizationStatus(@RequestParam("id") Long id) {
        DocumentDO doc = documentService.getDocument(id);
        if (doc == null) {
            return success(null);
        }

        Map<String, Object> result = new HashMap<>();
        // 查找关联的知识库文档
        List<AiKnowledgeDocumentDO> kdList = knowledgeDocumentMapper.selectList(
                new LambdaQueryWrapper<AiKnowledgeDocumentDO>()
                        .eq(AiKnowledgeDocumentDO::getDocumentId, id));

        if (kdList == null || kdList.isEmpty()) {
            result.put("status", "none"); // 未向量化（草稿或无内容）
            result.put("totalSegments", 0);
            result.put("totalTokens", 0);
        } else {
            AiKnowledgeDocumentDO kd = kdList.get(0);
            // 统计分段信息
            AiKnowledgeSegmentPageReqVO pageReq = new AiKnowledgeSegmentPageReqVO();
            pageReq.setDocumentId(kd.getId());
            pageReq.setPageNo(1);
            pageReq.setPageSize(1); // 只获取总数
            PageResult<AiKnowledgeSegmentDO> segmentPage = knowledgeSegmentService.getKnowledgeSegmentPage(pageReq);

            result.put("status", doc.getStatus() == 1 ? "completed" : "none");
            result.put("totalSegments", segmentPage.getTotal());
            result.put("totalTokens", kd.getTokens() != null ? kd.getTokens() : 0);
            result.put("knowledgeDocumentId", kd.getId());
        }
        return success(result);
    }

    @GetMapping("/segments")
    @Operation(summary = "获取文档分段列表")
    @Parameter(name = "id", description = "文档ID", required = true)
    public CommonResult<PageResult<SegmentRespVO>> getDocumentSegments(
            @RequestParam("id") Long id,
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        // 1. 查找关联的知识库文档
        List<AiKnowledgeDocumentDO> kdList = knowledgeDocumentMapper.selectList(
                new LambdaQueryWrapper<AiKnowledgeDocumentDO>()
                        .eq(AiKnowledgeDocumentDO::getDocumentId, id));
        if (kdList == null || kdList.isEmpty()) {
            return success(new PageResult<>(java.util.Collections.emptyList(), 0L));
        }

        // 2. 获取分段分页
        AiKnowledgeSegmentPageReqVO pageReq = new AiKnowledgeSegmentPageReqVO();
        pageReq.setDocumentId(kdList.get(0).getId());
        pageReq.setPageNo(pageNo);
        pageReq.setPageSize(pageSize);
        PageResult<AiKnowledgeSegmentDO> segmentPage = knowledgeSegmentService.getKnowledgeSegmentPage(pageReq);

        // 3. 转换为 VO
        List<SegmentRespVO> voList = segmentPage.getList().stream()
                .map(this::toSegmentRespVO)
                .collect(Collectors.toList());
        return success(new PageResult<>(voList, segmentPage.getTotal()));
    }

    @PutMapping("/segment/update")
    @Operation(summary = "编辑分段内容")
    public CommonResult<Boolean> updateSegment(@Valid @RequestBody SegmentUpdateReqVO reqVO) {
        AiKnowledgeSegmentSaveReqVO saveReq = new AiKnowledgeSegmentSaveReqVO();
        saveReq.setId(reqVO.getId());
        saveReq.setContent(reqVO.getContent());
        knowledgeSegmentService.updateKnowledgeSegment(saveReq);
        return success(true);
    }

    @PutMapping("/segment/status")
    @Operation(summary = "启用/禁用分段")
    public CommonResult<Boolean> updateSegmentStatus(@Valid @RequestBody SegmentStatusReqVO reqVO) {
        AiKnowledgeSegmentUpdateStatusReqVO statusReq = new AiKnowledgeSegmentUpdateStatusReqVO();
        statusReq.setId(reqVO.getId());
        statusReq.setStatus(reqVO.getStatus());
        knowledgeSegmentService.updateKnowledgeSegmentStatus(statusReq);
        return success(true);
    }

    private SegmentRespVO toSegmentRespVO(AiKnowledgeSegmentDO segment) {
        SegmentRespVO vo = new SegmentRespVO();
        vo.setId(segment.getId());
        vo.setContent(segment.getContent());
        vo.setContentLength(segment.getContentLength());
        vo.setTokens(segment.getTokens());
        vo.setVectorId(segment.getVectorId());
        vo.setStatus(segment.getStatus());
        vo.setStatusName(segment.getStatus() == CommonStatusEnum.ENABLE.getStatus() ? "启用" : "禁用");
        vo.setRetrievalCount(segment.getRetrievalCount());
        return vo;
    }

    // ========== 内部 VO 类 ==========

    @Data
    public static class SegmentRespVO {
        private Long id;
        private String content;
        private Integer contentLength;
        private Integer tokens;
        private String vectorId;
        private Integer status;
        private String statusName;
        private Integer retrievalCount;
    }

    @Data
    public static class SegmentUpdateReqVO {
        @jakarta.validation.constraints.NotNull(message = "分段ID不能为空")
        private Long id;
        private String content;
    }

    @Data
    public static class SegmentStatusReqVO {
        @jakarta.validation.constraints.NotNull(message = "分段ID不能为空")
        private Long id;
        @jakarta.validation.constraints.NotNull(message = "状态不能为空")
        private Integer status;
    }

}
