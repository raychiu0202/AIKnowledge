package cn.iocoder.aios.module.document.service.classify;

import cn.iocoder.aios.framework.common.util.object.BeanUtils;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyLevelCreateReqVO;
import cn.iocoder.aios.module.document.controller.admin.classify.vo.ClassifyLevelUpdateReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.classify.ClassifyLevelDO;
import cn.iocoder.aios.module.document.dal.mysql.classify.ClassifyLevelMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.util.List;

@Service
@Validated
public class ClassifyLevelServiceImpl implements ClassifyLevelService {

    @Resource
    private ClassifyLevelMapper classifyLevelMapper;

    @Override
    public Long createLevel(ClassifyLevelCreateReqVO createReqVO) {
        validateLevelUnique(null, createReqVO.getLevel());
        ClassifyLevelDO level = BeanUtils.toBean(createReqVO, ClassifyLevelDO.class);
        if (level.getStatus() == null) {
            level.setStatus(0);
        }
        if (level.getSort() == null) {
            level.setSort(createReqVO.getLevel());
        }
        classifyLevelMapper.insert(level);
        return level.getId();
    }

    @Override
    public void updateLevel(ClassifyLevelUpdateReqVO updateReqVO) {
        validateLevelExists(updateReqVO.getId());
        ClassifyLevelDO updateObj = BeanUtils.toBean(updateReqVO, ClassifyLevelDO.class);
        classifyLevelMapper.updateById(updateObj);
    }

    @Override
    public void deleteLevel(Long id) {
        validateLevelExists(id);
        classifyLevelMapper.deleteById(id);
    }

    @Override
    public ClassifyLevelDO getLevel(Long id) {
        return classifyLevelMapper.selectById(id);
    }

    @Override
    public List<ClassifyLevelDO> getLevelList() {
        return classifyLevelMapper.selectListByStatus(null);
    }

    @Override
    public ClassifyLevelDO getLevelByLevel(Integer level) {
        return classifyLevelMapper.selectByLevel(level);
    }

    private void validateLevelExists(Long id) {
        if (classifyLevelMapper.selectById(id) == null) {
            throw new RuntimeException("分级标准不存在");
        }
    }

    private void validateLevelUnique(Long id, Integer level) {
        ClassifyLevelDO existing = classifyLevelMapper.selectByLevel(level);
        if (existing != null && !existing.getId().equals(id)) {
            throw new RuntimeException("等级数值已存在");
        }
    }

}
