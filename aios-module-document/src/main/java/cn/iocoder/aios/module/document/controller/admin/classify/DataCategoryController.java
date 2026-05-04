package cn.iocoder.aios.module.document.controller.admin.classify;

import cn.iocoder.aios.framework.common.pojo.CommonResult;
import cn.iocoder.aios.framework.common.util.object.BeanUtils;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.DataCategoryCreateReqVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.DataCategoryRespVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.DataCategoryUpdateReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.DataCategoryDO;
import cn.iocoder.aios.module.document.service.classify.DataCategoryService;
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

@Tag(name = "管理后台 - 数据分类（合规维度）")
@RestController
@RequestMapping("/classify/data-category")
@Validated
public class DataCategoryController {

    @Resource
    private DataCategoryService dataCategoryService;

    @PostMapping("/create")
    @Operation(summary = "创建数据分类")
    @PreAuthorize("@ss.hasPermission('data-category:create')")
    public CommonResult<Long> createCategory(@Valid @RequestBody DataCategoryCreateReqVO createReqVO) {
        return success(dataCategoryService.createCategory(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新数据分类")
    @PreAuthorize("@ss.hasPermission('data-category:update')")
    public CommonResult<Boolean> updateCategory(@Valid @RequestBody DataCategoryUpdateReqVO updateReqVO) {
        dataCategoryService.updateCategory(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除数据分类")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('data-category:delete')")
    public CommonResult<Boolean> deleteCategory(@RequestParam("id") Long id) {
        dataCategoryService.deleteCategory(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取数据分类")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('data-category:query')")
    public CommonResult<DataCategoryRespVO> getCategory(@RequestParam("id") Long id) {
        DataCategoryDO category = dataCategoryService.getCategory(id);
        return success(BeanUtils.toBean(category, DataCategoryRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获取数据分类列表")
    @PreAuthorize("@ss.hasPermission('data-category:query')")
    public CommonResult<List<DataCategoryRespVO>> getCategoryList() {
        List<DataCategoryDO> list = dataCategoryService.getCategoryList();
        return success(BeanUtils.toBean(list, DataCategoryRespVO.class));
    }

}
