package cn.iocoder.aios.module.document.service.classify;

import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyLevelCreateReqVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyLevelUpdateReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.ClassifyLevelDO;

import java.util.List;

public interface ClassifyLevelService {

    Long createLevel(ClassifyLevelCreateReqVO createReqVO);

    void updateLevel(ClassifyLevelUpdateReqVO updateReqVO);

    void deleteLevel(Long id);

    ClassifyLevelDO getLevel(Long id);

    List<ClassifyLevelDO> getLevelList();

    ClassifyLevelDO getLevelByLevel(Integer level);

}
