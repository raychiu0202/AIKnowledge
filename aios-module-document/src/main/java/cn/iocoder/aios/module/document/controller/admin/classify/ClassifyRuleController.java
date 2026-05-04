package cn.iocoder.aios.module.document.controller.admin.classify;

import cn.iocoder.aios.framework.common.pojo.CommonResult;
import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.framework.common.util.object.BeanUtils;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.*;
import cn.iocoder.aios.module.document.dal.dataobject.classify.ClassifyLevelDO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.ClassifyRuleDO;
import cn.iocoder.aios.module.document.service.classify.ClassifyLevelService;
import cn.iocoder.aios.module.document.service.classify.ClassifyRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.aios.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 分类规则")
@RestController
@RequestMapping("/classify/rule")
@Validated
public class ClassifyRuleController {

    @Resource
    private ClassifyRuleService classifyRuleService;
    @Resource
    private ClassifyLevelService classifyLevelService;

    @PostMapping("/create")
    @Operation(summary = "创建分类规则")
    @PreAuthorize("@ss.hasPermission('classify:rule:create')")
    public CommonResult<Long> createRule(@Valid @RequestBody ClassifyRuleCreateReqVO createReqVO) {
        return success(classifyRuleService.createRule(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新分类规则")
    @PreAuthorize("@ss.hasPermission('classify:rule:update')")
    public CommonResult<Boolean> updateRule(@Valid @RequestBody ClassifyRuleUpdateReqVO updateReqVO) {
        classifyRuleService.updateRule(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除分类规则")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('classify:rule:delete')")
    public CommonResult<Boolean> deleteRule(@RequestParam("id") Long id) {
        classifyRuleService.deleteRule(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取分类规则")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('classify:rule:query')")
    public CommonResult<ClassifyRuleRespVO> getRule(@RequestParam("id") Long id) {
        ClassifyRuleDO rule = classifyRuleService.getRule(id);
        return success(buildRuleRespVO(rule));
    }

    @GetMapping("/page")
    @Operation(summary = "获取分类规则分页")
    @PreAuthorize("@ss.hasPermission('classify:rule:query')")
    public CommonResult<PageResult<ClassifyRuleRespVO>> getRulePage(@Valid ClassifyRulePageReqVO pageReqVO) {
        PageResult<ClassifyRuleDO> pageResult = classifyRuleService.getRulePage(pageReqVO);
        // 转换并填充等级名称
        Map<Integer, String> levelNameMap = getLevelNameMap();
        List<ClassifyRuleRespVO> voList = pageResult.getList().stream()
                .map(rule -> {
                    ClassifyRuleRespVO vo = BeanUtils.toBean(rule, ClassifyRuleRespVO.class);
                    vo.setStatus(rule.getEnabled() ? 0 : 1);
                    vo.setSuggestLevelName(levelNameMap.getOrDefault(rule.getSuggestLevel(), ""));
                    return vo;
                })
                .collect(Collectors.toList());
        return success(new PageResult<>(voList, pageResult.getTotal()));
    }

    @PostMapping("/match")
    @Operation(summary = "对文档执行规则匹配")
    public CommonResult<Integer> matchRules(@RequestParam(value = "content", required = false) String content,
                                            @RequestParam(value = "fileType", required = false) String fileType,
                                            @RequestParam(value = "categoryId", required = false) Long categoryId,
                                            @RequestParam(value = "dataCategoryId", required = false) Long dataCategoryId) {
        return success(classifyRuleService.matchRules(content, fileType, categoryId, dataCategoryId));
    }

    @PostMapping("/match-detail")
    @Operation(summary = "对文档执行规则匹配（含匹配原因）")
    public CommonResult<Map<String, Object>> matchRulesDetail(@RequestParam(value = "content", required = false) String content,
                                                                @RequestParam(value = "fileType", required = false) String fileType,
                                                                @RequestParam(value = "categoryId", required = false) Long categoryId,
                                                                @RequestParam(value = "dataCategoryId", required = false) Long dataCategoryId) {
        ClassifyRuleService.MatchResult result = classifyRuleService.matchRulesWithReason(content, fileType, categoryId, dataCategoryId);
        Map<String, Object> detail = new java.util.HashMap<>();
        detail.put("level", result.getLevel());
        detail.put("reason", result.getReason());
        return success(detail);
    }

    private ClassifyRuleRespVO buildRuleRespVO(ClassifyRuleDO rule) {
        if (rule == null) return null;
        ClassifyRuleRespVO vo = BeanUtils.toBean(rule, ClassifyRuleRespVO.class);
        vo.setStatus(rule.getEnabled() ? 0 : 1);
        Map<Integer, String> levelNameMap = getLevelNameMap();
        vo.setSuggestLevelName(levelNameMap.getOrDefault(rule.getSuggestLevel(), ""));
        return vo;
    }

    private Map<Integer, String> getLevelNameMap() {
        List<ClassifyLevelDO> levels = classifyLevelService.getLevelList();
        return levels.stream().collect(Collectors.toMap(ClassifyLevelDO::getLevel, ClassifyLevelDO::getName, (a, b) -> a));
    }

}
