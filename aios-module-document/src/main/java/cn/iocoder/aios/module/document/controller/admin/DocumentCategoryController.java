package cn.iocoder.aios.module.document.controller.admin;

import cn.iocoder.aios.framework.common.pojo.CommonResult;
import cn.iocoder.aios.framework.common.util.object.BeanUtils;
import cn.iocoder.aios.module.document.controller.admin.vo.category.DocumentCategoryCreateReqVO;
import cn.iocoder.aios.module.document.controller.admin.vo.category.DocumentCategoryRespVO;
import cn.iocoder.aios.module.document.controller.admin.vo.category.DocumentCategoryUpdateReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentCategoryDO;
import cn.iocoder.aios.module.document.service.DocumentCategoryService;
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

@Tag(name = "管理后台 - 文档分类")
@RestController
@RequestMapping("/document/category")
@Validated
public class DocumentCategoryController {

    @Resource
    private DocumentCategoryService categoryService;

    @PostMapping("/create")
    @Operation(summary = "创建分类")
    @PreAuthorize("@ss.hasPermission('document:category:create')")
    public CommonResult<Long> createCategory(@Valid @RequestBody DocumentCategoryCreateReqVO createReqVO) {
        return success(categoryService.createCategory(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新分类")
    @PreAuthorize("@ss.hasPermission('document:category:update')")
    public CommonResult<Boolean> updateCategory(@Valid @RequestBody DocumentCategoryUpdateReqVO updateReqVO) {
        categoryService.updateCategory(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除分类")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('document:category:delete')")
    public CommonResult<Boolean> deleteCategory(@RequestParam("id") Long id) {
        categoryService.deleteCategory(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得分类")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('document:category:query')")
    public CommonResult<DocumentCategoryRespVO> getCategory(@RequestParam("id") Long id) {
        DocumentCategoryDO category = categoryService.getCategory(id);
        return success(BeanUtils.toBean(category, DocumentCategoryRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获得分类列表")
    @PreAuthorize("@ss.hasPermission('document:category:query')")
    public CommonResult<List<DocumentCategoryRespVO>> getCategoryList() {
        List<DocumentCategoryDO> list = categoryService.getCategoryList();
        return success(BeanUtils.toBean(list, DocumentCategoryRespVO.class));
    }

    @GetMapping("/tree")
    @Operation(summary = "获得分类树形结构")
    @PreAuthorize("@ss.hasPermission('document:category:query')")
    public CommonResult<List<DocumentCategoryRespVO>> getCategoryTree() {
        List<DocumentCategoryDO> tree = categoryService.getCategoryTree();
        return success(BeanUtils.toBean(tree, DocumentCategoryRespVO.class));
    }

}
