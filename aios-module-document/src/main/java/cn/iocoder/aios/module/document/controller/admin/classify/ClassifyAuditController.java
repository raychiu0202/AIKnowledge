package cn.iocoder.aios.module.document.controller.admin.classify;

import cn.iocoder.aios.framework.common.pojo.CommonResult;
import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.framework.common.util.object.BeanUtils;
import cn.iocoder.aios.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyAuditPageReqVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyAuditRespVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyStatsRespVO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.ClassifyAuditDO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.ClassifyLevelDO;
import cn.iocoder.aios.module.document.service.classify.ClassifyAuditService;
import cn.iocoder.aios.module.document.service.classify.ClassifyLevelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.aios.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 分级审计")
@RestController
@RequestMapping("/classify/audit")
@Validated
public class ClassifyAuditController {

    @Resource
    private ClassifyAuditService classifyAuditService;
    @Resource
    private ClassifyLevelService classifyLevelService;
    @Resource
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/page")
    @Operation(summary = "获取审计日志分页")
    @PreAuthorize("@ss.hasPermission('classify:audit:query')")
    public CommonResult<PageResult<ClassifyAuditRespVO>> getAuditPage(@Valid ClassifyAuditPageReqVO pageReqVO) {
        PageResult<ClassifyAuditDO> pageResult = classifyAuditService.getAuditPage(pageReqVO);
        Map<Integer, String> levelNameMap = getLevelNameMap();
        List<ClassifyAuditRespVO> voList = pageResult.getList().stream()
                .map(audit -> {
                    ClassifyAuditRespVO vo = BeanUtils.toBean(audit, ClassifyAuditRespVO.class);
                    vo.setOldLevelName(levelNameMap.getOrDefault(audit.getOldLevel(), ""));
                    vo.setNewLevelName(levelNameMap.getOrDefault(audit.getNewLevel(), ""));
                    return vo;
                })
                .collect(Collectors.toList());
        return success(new PageResult<>(voList, pageResult.getTotal()));
    }

    @GetMapping("/stats")
    @Operation(summary = "获取分级统计数据")
    @PreAuthorize("@ss.hasPermission('classify:audit:query')")
    public CommonResult<ClassifyStatsRespVO> getStats() {
        return success(classifyAuditService.getStats());
    }

    @PostMapping("/approve")
    @Operation(summary = "审批密级变更")
    @PreAuthorize("@ss.hasPermission('classify:audit:approve')")
    public CommonResult<Boolean> approveAudit(@RequestParam("id") Long id,
                                              @RequestParam("approved") Boolean approved,
                                              @RequestParam(value = "remark", required = false) String remark) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        String userName = getUserName(userId);
        classifyAuditService.approveAudit(id, userId, userName, approved, remark);
        return success(true);
    }

    private String getUserName(Long userId) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT nickname FROM system_users WHERE id = ? AND deleted = 0",
                    String.class, userId);
        } catch (Exception e) {
            return "";
        }
    }

    private Map<Integer, String> getLevelNameMap() {
        List<ClassifyLevelDO> levels = classifyLevelService.getLevelList();
        return levels.stream().collect(Collectors.toMap(ClassifyLevelDO::getLevel, ClassifyLevelDO::getName, (a, b) -> a));
    }

}
