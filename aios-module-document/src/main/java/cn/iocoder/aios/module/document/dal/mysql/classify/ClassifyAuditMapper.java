package cn.iocoder.aios.module.document.dal.mysql.classify;

import cn.iocoder.aios.framework.common.pojo.PageResult;
import cn.iocoder.aios.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyAuditPageReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.ClassifyAuditDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;

@Mapper
public interface ClassifyAuditMapper extends BaseMapperX<ClassifyAuditDO> {

    default PageResult<ClassifyAuditDO> selectPage(ClassifyAuditPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ClassifyAuditDO>()
                .eqIfPresent(ClassifyAuditDO::getAction, reqVO.getAction())
                .likeIfPresent(ClassifyAuditDO::getUserName, reqVO.getUserName())
                .likeIfPresent(ClassifyAuditDO::getDocumentTitle, reqVO.getDocumentTitle())
                .geIfPresent(ClassifyAuditDO::getCreateTime, reqVO.getBeginTime())
                .leIfPresent(ClassifyAuditDO::getCreateTime, reqVO.getEndTime())
                .orderByDesc(ClassifyAuditDO::getCreateTime));
    }

    default Long selectTodayCount() {
        return selectCount(new LambdaQueryWrapperX<ClassifyAuditDO>()
                .ge(ClassifyAuditDO::getCreateTime, LocalDateTime.now().toLocalDate().atStartOfDay()));
    }

}
