package cn.iocoder.aios.module.document.service.classify;

import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyAuditPageReqVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyStatsRespVO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.ClassifyAuditDO;

public interface ClassifyAuditService {

    void createAudit(String action, Long userId, String userName, Long documentId,
                     String documentTitle, Integer oldLevel, Integer newLevel, String detail);

    void createPendingAudit(String action, Long userId, String userName, Long documentId,
                            String documentTitle, Integer oldLevel, Integer newLevel, String detail);

    void approveAudit(Long auditId, Long approveUserId, String approveUserName,
                      boolean approved, String remark);

    PageResult<ClassifyAuditDO> getAuditPage(ClassifyAuditPageReqVO pageReqVO);

    ClassifyStatsRespVO getStats();

}
