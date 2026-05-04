package cn.iocoder.aios.module.document.service;

import cn.iocoder.aios.framework.common.util.object.BeanUtils;
import cn.iocoder.aios.module.document.controller.admin.vo.category.DocumentCategoryCreateReqVO;
import cn.iocoder.aios.module.document.controller.admin.vo.category.DocumentCategoryUpdateReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentCategoryDO;
import cn.iocoder.aios.module.document.dal.mysql.DocumentCategoryMapper;
import cn.iocoder.aios.module.document.enums.ErrorCodeConstants;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.aios.framework.common.exception.util.ServiceExceptionUtil.exception;

/**
 * 文档分类 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class DocumentCategoryServiceImpl implements DocumentCategoryService {

    @Resource
    private DocumentCategoryMapper categoryMapper;

    @Override
    public Long createCategory(DocumentCategoryCreateReqVO createReqVO) {
        // 校验名称唯一
        validateCategoryNameUnique(null, createReqVO.getName());
        // 插入
        DocumentCategoryDO category = BeanUtils.toBean(createReqVO, DocumentCategoryDO.class);
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getSort() == null) {
            category.setSort(0);
        }
        if (category.getStatus() == null) {
            category.setStatus(0);
        }
        categoryMapper.insert(category);
        // 返回
        return category.getId();
    }

    @Override
    public void updateCategory(DocumentCategoryUpdateReqVO updateReqVO) {
        // 校验存在
        validateCategoryExists(updateReqVO.getId());
        // 校验名称唯一
        validateCategoryNameUnique(updateReqVO.getId(), updateReqVO.getName());
        // 更新
        DocumentCategoryDO updateObj = BeanUtils.toBean(updateReqVO, DocumentCategoryDO.class);
        categoryMapper.updateById(updateObj);
    }

    @Override
    public void deleteCategory(Long id) {
        // 校验存在
        validateCategoryExists(id);
        // 校验是否有子分类
        List<DocumentCategoryDO> children = categoryMapper.selectListByParentId(id);
        if (!children.isEmpty()) {
            throw exception(ErrorCodeConstants.CATEGORY_HAS_CHILDREN);
        }
        // 删除
        categoryMapper.deleteById(id);
    }

    @Override
    public DocumentCategoryDO getCategory(Long id) {
        return categoryMapper.selectById(id);
    }

    @Override
    public List<DocumentCategoryDO> getCategoryList() {
        return categoryMapper.selectList();
    }

    @Override
    public List<DocumentCategoryDO> getCategoryTree() {
        // 获取所有分类
        List<DocumentCategoryDO> allCategories = categoryMapper.selectListByStatus(0);
        // 构建树形结构
        return buildTree(allCategories);
    }

    /**
     * 构建树形结构
     */
    private List<DocumentCategoryDO> buildTree(List<DocumentCategoryDO> allCategories) {
        // 按parentId分组
        Map<Long, List<DocumentCategoryDO>> groupMap = allCategories.stream()
                .collect(Collectors.groupingBy(DocumentCategoryDO::getParentId));
        // 为每个节点设置子节点
        allCategories.forEach(category -> {
            List<DocumentCategoryDO> children = groupMap.get(category.getId());
            category.setChildren(children != null ? children : new ArrayList<>());
        });
        // 返回顶级节点（parentId = 0）
        return groupMap.getOrDefault(0L, new ArrayList<>());
    }

    private void validateCategoryExists(Long id) {
        if (categoryMapper.selectById(id) == null) {
            throw exception(ErrorCodeConstants.CATEGORY_NOT_EXISTS);
        }
    }

    private void validateCategoryNameUnique(Long id, String name) {
        DocumentCategoryDO existing = categoryMapper.selectByName(name);
        if (existing != null && !existing.getId().equals(id)) {
            throw exception(ErrorCodeConstants.CATEGORY_NAME_DUPLICATE);
        }
    }

}
