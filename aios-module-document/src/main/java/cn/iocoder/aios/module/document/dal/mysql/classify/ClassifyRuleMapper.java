package cn.iocoder.aios.module.document.dal.mysql.classify;

import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyRulePageReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.ClassifyRuleDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ClassifyRuleMapper extends BaseMapperX<ClassifyRuleDO> {

    default PageResult<ClassifyRuleDO> selectPage(ClassifyRulePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ClassifyRuleDO>()
                .likeIfPresent(ClassifyRuleDO::getName, reqVO.getName())
                .eqIfPresent(ClassifyRuleDO::getType, reqVO.getType())
                .eqIfPresent(ClassifyRuleDO::getEnabled, reqVO.getEnabled())
                .orderByDesc(ClassifyRuleDO::getPriority));
    }

    default List<ClassifyRuleDO> selectEnabledList() {
        return selectList(new LambdaQueryWrapperX<ClassifyRuleDO>()
                .eq(ClassifyRuleDO::getEnabled, true)
                .orderByDesc(ClassifyRuleDO::getPriority));
    }

}
