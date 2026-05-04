package cn.iocoder.aios.module.document.controller.admin;

import cn.iocoder.aios.framework.common.pojo.CommonResult;
import cn.iocoder.aios.module.document.controller.admin.vo.document.DashboardDistributionVO;
import cn.iocoder.aios.module.document.controller.admin.vo.document.DashboardRecentDocVO;
import cn.iocoder.aios.module.document.controller.admin.vo.document.DashboardStatsVO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentDO;
import cn.iocoder.aios.module.document.dal.mysql.DocumentMapper;
import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.aios.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 文档仪表盘")
@RestController
@RequestMapping("/document/dashboard")
@Validated
public class DocumentDashboardController {

    @Resource
    private DocumentMapper documentMapper;

    @GetMapping("/stats")
    @Operation(summary = "获取文档统计")
    @PreAuthorize("@ss.hasPermission('document:document:query')")
    public CommonResult<DashboardStatsVO> getStats() {
        DashboardStatsVO vo = new DashboardStatsVO();
        // 文档总数
        vo.setTotalDocs(documentMapper.selectCount(new LambdaQueryWrapperX<DocumentDO>()
                .eq(DocumentDO::getDeleted, false)));
        // 已发布
        vo.setPublishedDocs(documentMapper.selectCount(new LambdaQueryWrapperX<DocumentDO>()
                .eq(DocumentDO::getDeleted, false).eq(DocumentDO::getStatus, 1)));
        // 草稿
        vo.setDraftDocs(documentMapper.selectCount(new LambdaQueryWrapperX<DocumentDO>()
                .eq(DocumentDO::getDeleted, false).eq(DocumentDO::getStatus, 0)));
        // 本月新增
        LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        vo.setMonthlyNewDocs(documentMapper.selectCount(new LambdaQueryWrapperX<DocumentDO>()
                .eq(DocumentDO::getDeleted, false).ge(DocumentDO::getCreateTime, monthStart)));
        // 存储总量
        List<DocumentDO> allDocs = documentMapper.selectList(new LambdaQueryWrapperX<DocumentDO>()
                .eq(DocumentDO::getDeleted, false).select(DocumentDO::getFileSize));
        long totalSize = 0;
        for (DocumentDO doc : allDocs) {
            if (doc.getFileSize() != null) {
                totalSize += doc.getFileSize();
            }
        }
        vo.setTotalStorage(totalSize);
        return success(vo);
    }

    @GetMapping("/recent")
    @Operation(summary = "获取最近文档")
    @PreAuthorize("@ss.hasPermission('document:document:query')")
    public CommonResult<List<DashboardRecentDocVO>> getRecentDocs() {
        List<DocumentDO> docs = documentMapper.selectList(new LambdaQueryWrapperX<DocumentDO>()
                .eq(DocumentDO::getDeleted, false)
                .orderByDesc(DocumentDO::getCreateTime)
                .last("LIMIT 5"));
        List<DashboardRecentDocVO> result = new ArrayList<>();
        for (DocumentDO doc : docs) {
            DashboardRecentDocVO vo = new DashboardRecentDocVO();
            vo.setId(doc.getId());
            vo.setTitle(doc.getTitle());
            vo.setFileName(doc.getFileName());
            vo.setStatus(doc.getStatus());
            vo.setCreateTime(doc.getCreateTime());
            // 密级名称
            String[] levelNames = {"", "公开", "内部", "敏感", "重要", "核心"};
            if (doc.getSecretLevel() != null && doc.getSecretLevel() >= 1 && doc.getSecretLevel() <= 5) {
                vo.setSecretLevelName(levelNames[doc.getSecretLevel()]);
            }
            result.add(vo);
        }
        return success(result);
    }

    @GetMapping("/secret-level-distribution")
    @Operation(summary = "获取密级分布")
    @PreAuthorize("@ss.hasPermission('document:document:query')")
    public CommonResult<List<DashboardDistributionVO>> getSecretLevelDistribution() {
        String[] levelNames = {"未分级", "公开", "内部", "敏感", "重要", "核心"};
        List<DashboardDistributionVO> result = new ArrayList<>();
        for (int i = 0; i <= 5; i++) {
            Long count;
            if (i == 0) {
                count = documentMapper.selectCount(new LambdaQueryWrapperX<DocumentDO>()
                        .eq(DocumentDO::getDeleted, false).isNull(DocumentDO::getSecretLevel));
            } else {
                count = documentMapper.selectCount(new LambdaQueryWrapperX<DocumentDO>()
                        .eq(DocumentDO::getDeleted, false).eq(DocumentDO::getSecretLevel, i));
            }
            if (count > 0) {
                result.add(new DashboardDistributionVO(levelNames[i], count));
            }
        }
        return success(result);
    }

    @GetMapping("/file-type-distribution")
    @Operation(summary = "获取文件类型分布")
    @PreAuthorize("@ss.hasPermission('document:document:query')")
    public CommonResult<List<DashboardDistributionVO>> getFileTypeDistribution() {
        // 使用原生 SQL 按文件类型分组统计
        List<DocumentDO> allDocs = documentMapper.selectList(new LambdaQueryWrapperX<DocumentDO>()
                .eq(DocumentDO::getDeleted, false).select(DocumentDO::getFileType));
        java.util.Map<String, Long> typeCount = new java.util.LinkedHashMap<>();
        for (DocumentDO doc : allDocs) {
            String type = doc.getFileType();
            if (type == null || type.isEmpty()) {
                type = "未知";
            }
            type = type.toLowerCase();
            typeCount.merge(type, 1L, Long::sum);
        }
        List<DashboardDistributionVO> result = new ArrayList<>();
        typeCount.forEach((name, count) -> result.add(new DashboardDistributionVO(name, count)));
        return success(result);
    }
}
