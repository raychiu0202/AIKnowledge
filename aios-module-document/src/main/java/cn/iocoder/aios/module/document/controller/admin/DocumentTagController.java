package cn.iocoder.aios.module.document.controller.admin;

import cn.iocoder.aios.framework.common.pojo.CommonResult;
import cn.iocoder.aios.framework.common.util.object.BeanUtils;
import cn.iocoder.aios.module.document.controller.admin.vo.tag.DocumentTagCreateReqVO;
import cn.iocoder.aios.module.document.controller.admin.vo.tag.DocumentTagRespVO;
import cn.iocoder.aios.module.document.controller.admin.vo.tag.DocumentTagUpdateReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentTagDO;
import cn.iocoder.aios.module.document.service.DocumentTagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

import static cn.iocoder.aios.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 文档标签")
@RestController
@RequestMapping("/document/tag")
@Validated
public class DocumentTagController {

    @Resource
    private DocumentTagService tagService;

    @PostMapping("/create")
    @Operation(summary = "创建标签")
    @PreAuthorize("@ss.hasPermission('document:tag:create')")
    public CommonResult<Long> createTag(@Valid @RequestBody DocumentTagCreateReqVO createReqVO) {
        return success(tagService.createTag(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新标签")
    @PreAuthorize("@ss.hasPermission('document:tag:update')")
    public CommonResult<Boolean> updateTag(@Valid @RequestBody DocumentTagUpdateReqVO updateReqVO) {
        tagService.updateTag(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除标签")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('document:tag:delete')")
    public CommonResult<Boolean> deleteTag(@RequestParam("id") Long id) {
        tagService.deleteTag(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得标签")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('document:tag:query')")
    public CommonResult<DocumentTagRespVO> getTag(@RequestParam("id") Long id) {
        DocumentTagDO tag = tagService.getTag(id);
        return success(BeanUtils.toBean(tag, DocumentTagRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得标签列表")
    @PreAuthorize("@ss.hasPermission('document:tag:query')")
    public CommonResult<List<DocumentTagRespVO>> getTagList(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "status", required = false) Integer status) {
        List<DocumentTagDO> list = tagService.getTagList(name, status);
        return success(BeanUtils.toBean(list, DocumentTagRespVO.class));
    }

    @PostMapping("/bind")
    @Operation(summary = "绑定标签到文档")
    @PreAuthorize("@ss.hasPermission('document:tag:bind')")
    public CommonResult<Boolean> bindTag(@RequestParam("documentId") Long documentId,
                                          @RequestParam("tagId") Long tagId) {
        tagService.bindTagToDocument(documentId, tagId);
        return success(true);
    }

    @DeleteMapping("/unbind")
    @Operation(summary = "取消标签与文档的绑定")
    @PreAuthorize("@ss.hasPermission('document:tag:bind')")
    public CommonResult<Boolean> unbindTag(@RequestParam("documentId") Long documentId,
                                            @RequestParam("tagId") Long tagId) {
        tagService.unbindTagFromDocument(documentId, tagId);
        return success(true);
    }

    @GetMapping("/list-by-document")
    @Operation(summary = "获得文档关联的标签列表")
    @Parameter(name = "documentId", description = "文档编号", required = true)
    @PreAuthorize("@ss.hasPermission('document:tag:query')")
    public CommonResult<List<DocumentTagRespVO>> getTagsByDocument(@RequestParam("documentId") Long documentId) {
        List<DocumentTagDO> list = tagService.getTagsByDocumentId(documentId);
        return success(BeanUtils.toBean(list, DocumentTagRespVO.class));
    }

}
