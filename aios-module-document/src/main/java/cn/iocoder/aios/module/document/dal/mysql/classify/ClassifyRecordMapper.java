package cn.iocoder.aios.module.document.dal.mysql.classify;

import cn.iocoder.aios.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.aios.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.aios.module.document.dal.dataobject.classify.ClassifyRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ClassifyRecordMapper extends BaseMapperX<ClassifyRecordDO> {

    default List<ClassifyRecordDO> selectByDocumentId(Long documentId) {
        return selectList(new LambdaQueryWrapperX<ClassifyRecordDO>()
                .eq(ClassifyRecordDO::getDocumentId, documentId)
                .orderByDesc(ClassifyRecordDO::getCreateTime));
    }

}
