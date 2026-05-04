package cn.iocoder.aios.module.document.service.classify;

import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyApplyReqVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyBatchReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentDO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.ClassifyRecordDO;
import cn.iocoder.aios.module.document.dal.mysql.DocumentMapper;
import cn.iocoder.aios.module.document.dal.mysql.classify.ClassifyRecordMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

@Service
@Validated
public class ClassifyApplyServiceImpl implements ClassifyApplyService {

    @Resource
    private DocumentMapper documentMapper;
    @Resource
    private ClassifyRecordMapper classifyRecordMapper;
    @Resource
    private ClassifyRuleService classifyRuleService;
    @Resource
    private ClassifyAuditService classifyAuditService;

    @Override
    public void markDocument(ClassifyApplyReqVO reqVO) {
        // 校验文档存在
        DocumentDO document = documentMapper.selectById(reqVO.getDocumentId());
        if (document == null) {
            throw new RuntimeException("文档不存在");
        }

        Integer oldLevel = document.getSecretLevel();
        Integer newLevel = reqVO.getSecretLevel();

        // 判断是否需要审批：密级升至3级及以上需要审批
        boolean needApproval = newLevel != null && newLevel >= 3
                && (oldLevel == null || oldLevel < newLevel);

        if (needApproval) {
            // 创建待审批审计记录，暂不更新文档密级
            Long userId = getCurrentUserId();
            classifyAuditService.createPendingAudit("MARK", userId, null,
                    reqVO.getDocumentId(), document.getTitle(), oldLevel, newLevel, reqVO.getRemark());
        } else {
            // 直接更新文档密级
            DocumentDO updateObj = new DocumentDO();
            updateObj.setId(reqVO.getDocumentId());
            updateObj.setSecretLevel(newLevel);
            documentMapper.updateById(updateObj);

            // 记录分级变更
            ClassifyRecordDO record = ClassifyRecordDO.builder()
                    .documentId(reqVO.getDocumentId())
                    .oldLevel(oldLevel)
                    .newLevel(newLevel)
                    .source(1) // 手动标注
                    .remark(reqVO.getRemark())
                    .build();
            classifyRecordMapper.insert(record);

            // 审计日志
            Long userId = getCurrentUserId();
            classifyAuditService.createAudit("MARK", userId, null,
                    reqVO.getDocumentId(), document.getTitle(), oldLevel, newLevel, reqVO.getRemark());
        }
    }

    @Override
    public void batchMarkDocuments(ClassifyBatchReqVO reqVO) {
        for (Long documentId : reqVO.getDocumentIds()) {
            ClassifyApplyReqVO applyReqVO = new ClassifyApplyReqVO();
            applyReqVO.setDocumentId(documentId);
            applyReqVO.setSecretLevel(reqVO.getSecretLevel());
            applyReqVO.setRemark("批量分级");
            markDocument(applyReqVO);
        }
    }

    @Override
    public Integer suggestLevel(Long documentId) {
        DocumentDO document = documentMapper.selectById(documentId);
        if (document == null) {
            throw new RuntimeException("文档不存在");
        }
        // 基于规则引擎匹配
        return classifyRuleService.matchRules(
                document.getContent(),
                document.getFileType(),
                document.getCategoryId(),
                document.getDataCategoryId()
        );
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() != null) {
            try {
                return Long.parseLong(authentication.getName());
            } catch (Exception e) {
                return 0L;
            }
        }
        return 0L;
    }

}
