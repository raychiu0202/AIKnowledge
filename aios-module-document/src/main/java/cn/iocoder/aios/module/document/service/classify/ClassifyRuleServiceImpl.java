package cn.iocoder.aios.module.document.service.classify;

import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.framework.common.util.object.BeanUtils;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyRuleCreateReqVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyRulePageReqVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyRuleUpdateReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.ClassifyRuleDO;
import cn.iocoder.aios.module.document.dal.mysql.classify.ClassifyRuleMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Validated
public class ClassifyRuleServiceImpl implements ClassifyRuleService {

    @Resource
    private ClassifyRuleMapper classifyRuleMapper;

    @Override
    public Long createRule(ClassifyRuleCreateReqVO createReqVO) {
        ClassifyRuleDO rule = BeanUtils.toBean(createReqVO, ClassifyRuleDO.class);
        if (rule.getPriority() == null) {
            rule.setPriority(0);
        }
        if (rule.getEnabled() == null) {
            rule.setEnabled(true);
        }
        classifyRuleMapper.insert(rule);
        return rule.getId();
    }

    @Override
    public void updateRule(ClassifyRuleUpdateReqVO updateReqVO) {
        validateRuleExists(updateReqVO.getId());
        ClassifyRuleDO updateObj = BeanUtils.toBean(updateReqVO, ClassifyRuleDO.class);
        classifyRuleMapper.updateById(updateObj);
    }

    @Override
    public void deleteRule(Long id) {
        validateRuleExists(id);
        classifyRuleMapper.deleteById(id);
    }

    @Override
    public ClassifyRuleDO getRule(Long id) {
        return classifyRuleMapper.selectById(id);
    }

    @Override
    public PageResult<ClassifyRuleDO> getRulePage(ClassifyRulePageReqVO pageReqVO) {
        return classifyRuleMapper.selectPage(pageReqVO);
    }

    @Override
    public List<ClassifyRuleDO> getEnabledRuleList() {
        return classifyRuleMapper.selectEnabledList();
    }

    @Override
    public Integer matchRules(String content, String fileType, Long categoryId, Long dataCategoryId) {
        MatchResult result = matchRulesWithReason(content, fileType, categoryId, dataCategoryId);
        return result.getLevel();
    }

    private static final String[] RULE_TYPE_NAMES = {"", "关键词", "正则表达式", "扩展名", "分类继承", "数据分类"};

    @Override
    public MatchResult matchRulesWithReason(String content, String fileType, Long categoryId, Long dataCategoryId) {
        List<ClassifyRuleDO> rules = getEnabledRuleList();
        int maxLevel = 2; // 默认内部
        String matchReason = "";
        for (ClassifyRuleDO rule : rules) {
            boolean matched = false;
            switch (rule.getType()) {
                case 1: // 关键词匹配
                    matched = matchKeywords(content, rule.getMatchCondition());
                    break;
                case 2: // 正则匹配
                    matched = matchRegex(content, rule.getMatchCondition());
                    break;
                case 3: // 扩展名匹配
                    matched = matchExtension(fileType, rule.getMatchCondition());
                    break;
                case 4: // 分类继承
                    matched = matchCategory(categoryId, rule.getCategoryId());
                    break;
                case 5: // 数据分类匹配
                    matched = matchDataCategory(dataCategoryId, rule.getDataCategoryId());
                    break;
            }
            if (matched && rule.getSuggestLevel() > maxLevel) {
                maxLevel = rule.getSuggestLevel();
                String typeName = rule.getType() <= 5 ? RULE_TYPE_NAMES[rule.getType()] : "未知";
                matchReason = "匹配规则「" + rule.getName() + "」（" + typeName + "）";
            }
        }
        return new MatchResult(maxLevel, matchReason);
    }

    private boolean matchKeywords(String content, String keywords) {
        if (content == null || keywords == null) return false;
        List<String> keywordList = Arrays.stream(keywords.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        for (String keyword : keywordList) {
            if (content.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private boolean matchRegex(String content, String regex) {
        if (content == null || regex == null) return false;
        try {
            return Pattern.compile(regex).matcher(content).find();
        } catch (Exception e) {
            return false;
        }
    }

    private boolean matchExtension(String fileType, String extensions) {
        if (fileType == null || extensions == null) return false;
        List<String> extList = Arrays.stream(extensions.split(","))
                .map(String::trim)
                .map(s -> s.startsWith(".") ? s.substring(1) : s)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        return extList.contains(fileType.toLowerCase());
    }

    private boolean matchCategory(Long docCategoryId, Long ruleCategoryId) {
        if (docCategoryId == null || ruleCategoryId == null) return false;
        return docCategoryId.equals(ruleCategoryId);
    }

    private boolean matchDataCategory(Long docDataCategoryId, Long ruleDataCategoryId) {
        if (docDataCategoryId == null || ruleDataCategoryId == null) return false;
        return docDataCategoryId.equals(ruleDataCategoryId);
    }

    private void validateRuleExists(Long id) {
        if (classifyRuleMapper.selectById(id) == null) {
            throw new RuntimeException("分类规则不存在");
        }
    }

}
