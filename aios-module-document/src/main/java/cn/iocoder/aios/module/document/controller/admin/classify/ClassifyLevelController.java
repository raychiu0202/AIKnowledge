package cn.iocoder.aios.module.document.controller.admin.classify;

import cn.iocoder.aios.framework.common.pojo.CommonResult;
import cn.iocoder.aios.framework.common.util.object.BeanUtils;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyLevelCreateReqVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyLevelRespVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyLevelUpdateReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.ClassifyLevelDO;
import cn.iocoder.aios.module.document.service.classify.ClassifyLevelService;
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

@Tag(name = "管理后台 - 分级标准")
@RestController
@RequestMapping("/classify/level")
@Validated
public class ClassifyLevelController {

    @Resource
    private ClassifyLevelService classifyLevelService;

    @PostMapping("/create")
    @Operation(summary = "创建分级标准")
    @PreAuthorize("@ss.hasPermission('classify:level:create')")
    public CommonResult<Long> createLevel(@Valid @RequestBody ClassifyLevelCreateReqVO createReqVO) {
        return success(classifyLevelService.createLevel(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新分级标准")
    @PreAuthorize("@ss.hasPermission('classify:level:update')")
    public CommonResult<Boolean> updateLevel(@Valid @RequestBody ClassifyLevelUpdateReqVO updateReqVO) {
        classifyLevelService.updateLevel(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除分级标准")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('classify:level:delete')")
    public CommonResult<Boolean> deleteLevel(@RequestParam("id") Long id) {
        classifyLevelService.deleteLevel(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取分级标准")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('classify:level:query')")
    public CommonResult<ClassifyLevelRespVO> getLevel(@RequestParam("id") Long id) {
        ClassifyLevelDO level = classifyLevelService.getLevel(id);
        return success(BeanUtils.toBean(level, ClassifyLevelRespVO.class));
    }

    @GetMapping("/list")
    @Operation(summary = "获取分级标准列表")
    @PreAuthorize("@ss.hasPermission('classify:level:query')")
    public CommonResult<List<ClassifyLevelRespVO>> getLevelList() {
        List<ClassifyLevelDO> list = classifyLevelService.getLevelList();
        return success(BeanUtils.toBean(list, ClassifyLevelRespVO.class));
    }

}
