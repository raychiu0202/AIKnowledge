package cn.iocoder.aios.module.document.dal.mysql.classify;

import cn.iocoder.aios.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.aios.module.document.dal.dataobject.classify.ClassifyLevelDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ClassifyLevelMapper extends BaseMapperX<ClassifyLevelDO> {

    default List<ClassifyLevelDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<ClassifyLevelDO>()
                .eqIfPresent(ClassifyLevelDO::getStatus, status)
                .orderByAsc(ClassifyLevelDO::getSort));
    }

    default ClassifyLevelDO selectByLevel(Integer level) {
        return selectOne(new LambdaQueryWrapperX<ClassifyLevelDO>()
                .eq(ClassifyLevelDO::getLevel, level));
    }

}
