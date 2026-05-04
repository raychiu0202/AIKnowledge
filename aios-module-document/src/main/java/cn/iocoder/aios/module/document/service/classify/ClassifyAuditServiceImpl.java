package cn.iocoder.aios.module.document.service.classify;

import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyAuditPageReqVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyStatsRespVO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentDO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.ClassifyAuditDO;
import cn.iocoder.aios.module.document.dal.mysql.DocumentMapper;
import cn.iocoder.aios.module.document.dal.mysql.classify.ClassifyAuditMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;

@Service
@Validated
public class ClassifyAuditServiceImpl implements ClassifyAuditService {

    @Resource
    private ClassifyAuditMapper classifyAuditMapper;
    @Resource
    private DocumentMapper documentMapper;

    @Override
    public void createAudit(String action, Long userId, String userName, Long documentId,
                            String documentTitle, Integer oldLevel, Integer newLevel, String detail) {
        ClassifyAuditDO audit = ClassifyAuditDO.builder()
                .action(action)
                .userId(userId)
                .userName(userName)
                .documentId(documentId)
                .documentTitle(documentTitle)
                .oldLevel(oldLevel)
                .newLevel(newLevel)
                .detail(detail)
                .approveStatus(0) // 无需审批
                .build();
        classifyAuditMapper.insert(audit);
    }

    @Override
    public void createPendingAudit(String action, Long userId, String userName, Long documentId,
                                   String documentTitle, Integer oldLevel, Integer newLevel, String detail) {
        ClassifyAuditDO audit = ClassifyAuditDO.builder()
                .action(action)
                .userId(userId)
                .userName(userName)
                .documentId(documentId)
                .documentTitle(documentTitle)
                .oldLevel(oldLevel)
                .newLevel(newLevel)
                .detail(detail)
                .approveStatus(1) // 待审批
                .build();
        classifyAuditMapper.insert(audit);
    }

    @Override
    public void approveAudit(Long auditId, Long approveUserId, String approveUserName,
                             boolean approved, String remark) {
        ClassifyAuditDO audit = classifyAuditMapper.selectById(auditId);
        if (audit == null) {
            throw new RuntimeException("审计记录不存在");
        }
        if (audit.getApproveStatus() != 1) {
            throw new RuntimeException("该记录不是待审批状态");
        }

        // 更新审批状态
        ClassifyAuditDO updateObj = new ClassifyAuditDO();
        updateObj.setId(auditId);
        updateObj.setApproveStatus(approved ? 2 : 3); // 2-已通过 3-已拒绝
        updateObj.setApproveUserId(approveUserId);
        updateObj.setApproveUserName(approveUserName);
        updateObj.setApproveTime(LocalDateTime.now());
        updateObj.setApproveRemark(remark);
        classifyAuditMapper.updateById(updateObj);

        // 如果审批通过，执行密级变更
        if (approved && audit.getDocumentId() != null) {
            DocumentDO docUpdate = new DocumentDO();
            docUpdate.setId(audit.getDocumentId());
            docUpdate.setSecretLevel(audit.getNewLevel());
            documentMapper.updateById(docUpdate);
        }
    }

    @Override
    public PageResult<ClassifyAuditDO> getAuditPage(ClassifyAuditPageReqVO pageReqVO) {
        return classifyAuditMapper.selectPage(pageReqVO);
    }

    @Override
    public ClassifyStatsRespVO getStats() {
        ClassifyStatsRespVO stats = new ClassifyStatsRespVO();
        stats.setPublicCount(documentMapper.selectCountBySecretLevel(1));
        stats.setInternalCount(documentMapper.selectCountBySecretLevel(2));
        stats.setSensitiveCount(documentMapper.selectCountBySecretLevel(3));
        stats.setImportantCount(documentMapper.selectCountBySecretLevel(4));
        stats.setCoreCount(documentMapper.selectCountBySecretLevel(5));
        stats.setUnclassifiedCount(documentMapper.selectCountBySecretLevel(null));
        stats.setTodayOperationCount(classifyAuditMapper.selectTodayCount());
        return stats;
    }

}
