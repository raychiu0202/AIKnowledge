package cn.iocoder.aios.module.document.service.classify;

import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyRuleCreateReqVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyRulePageReqVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyRuleUpdateReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.ClassifyRuleDO;

import java.util.List;

public interface ClassifyRuleService {

    Long createRule(ClassifyRuleCreateReqVO createReqVO);

    void updateRule(ClassifyRuleUpdateReqVO updateReqVO);

    void deleteRule(Long id);

    ClassifyRuleDO getRule(Long id);

    PageResult<ClassifyRuleDO> getRulePage(ClassifyRulePageReqVO pageReqVO);

    List<ClassifyRuleDO> getEnabledRuleList();

    /**
     * 对文档执行规则匹配，返回建议的最高密级等级
     */
    Integer matchRules(String content, String fileType, Long categoryId, Long dataCategoryId);

    /**
     * 对文档执行规则匹配，返回建议密级 + 匹配原因
     */
    MatchResult matchRulesWithReason(String content, String fileType, Long categoryId, Long dataCategoryId);

    /**
     * 规则匹配结果
     */
    class MatchResult {
        private Integer level;
        private String reason;

        public MatchResult(Integer level, String reason) {
            this.level = level;
            this.reason = reason;
        }

        public Integer getLevel() { return level; }
        public String getReason() { return reason; }
    }

}
