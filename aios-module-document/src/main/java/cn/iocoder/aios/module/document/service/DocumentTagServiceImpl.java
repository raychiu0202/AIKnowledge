package cn.iocoder.aios.module.document.service;

import cn.iocoder.aios.framework.common.util.object.BeanUtils;
import cn.iocoder.aios.module.document.controller.admin.vo.tag.DocumentTagCreateReqVO;
import cn.iocoder.aios.module.document.controller.admin.vo.tag.DocumentTagUpdateReqVO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentTagDO;
import cn.iocoder.aios.module.document.dal.dataobject.DocumentTagRelationDO;
import cn.iocoder.aios.module.document.dal.mysql.DocumentTagMapper;
import cn.iocoder.aios.module.document.dal.mysql.DocumentTagRelationMapper;
import cn.iocoder.aios.module.document.enums.ErrorCodeConstants;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.aios.framework.common.exception.util.ServiceExceptionUtil.exception;

/**
 * 文档标签 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class DocumentTagServiceImpl implements DocumentTagService {

    @Resource
    private DocumentTagMapper tagMapper;

    @Resource
    private DocumentTagRelationMapper tagRelationMapper;

    @Override
    public Long createTag(DocumentTagCreateReqVO createReqVO) {
        // 校验名称唯一
        validateTagNameUnique(null, createReqVO.getName());
        // 插入
        DocumentTagDO tag = BeanUtils.toBean(createReqVO, DocumentTagDO.class);
        if (tag.getColor() == null) {
            tag.setColor("#1890ff");
        }
        if (tag.getSort() == null) {
            tag.setSort(0);
        }
        if (tag.getStatus() == null) {
            tag.setStatus(0);
        }
        tagMapper.insert(tag);
        return tag.getId();
    }

    @Override
    public void updateTag(DocumentTagUpdateReqVO updateReqVO) {
        // 校验存在
        validateTagExists(updateReqVO.getId());
        // 校验名称唯一
        validateTagNameUnique(updateReqVO.getId(), updateReqVO.getName());
        // 更新
        DocumentTagDO updateObj = BeanUtils.toBean(updateReqVO, DocumentTagDO.class);
        tagMapper.updateById(updateObj);
    }

    @Override
    public void deleteTag(Long id) {
        // 校验存在
        validateTagExists(id);
        // 删除标签关联关系
        tagRelationMapper.deleteByTagId(id);
        // 删除标签
        tagMapper.deleteById(id);
    }

    @Override
    public DocumentTagDO getTag(Long id) {
        return tagMapper.selectById(id);
    }

    @Override
    public List<DocumentTagDO> getTagList(String name, Integer status) {
        return tagMapper.selectList(name, status);
    }

    @Override
    public List<DocumentTagDO> getTagListByStatus(Integer status) {
        return tagMapper.selectListByStatus(status);
    }

    @Override
    public void bindTagToDocument(Long documentId, Long tagId) {
        // 检查是否已存在关联
        List<DocumentTagRelationDO> existing = tagRelationMapper.selectListByDocumentId(documentId);
        boolean alreadyBound = existing.stream().anyMatch(r -> r.getTagId().equals(tagId));
        if (alreadyBound) {
            return; // 已绑定，无需重复
        }
        DocumentTagRelationDO relation = DocumentTagRelationDO.builder()
                .documentId(documentId)
                .tagId(tagId)
                .build();
        tagRelationMapper.insert(relation);
    }

    @Override
    public void unbindTagFromDocument(Long documentId, Long tagId) {
        List<DocumentTagRelationDO> relations = tagRelationMapper.selectListByDocumentId(documentId);
        relations.stream()
                .filter(r -> r.getTagId().equals(tagId))
                .forEach(r -> tagRelationMapper.deleteById(r.getId()));
    }

    @Override
    public List<DocumentTagDO> getTagsByDocumentId(Long documentId) {
        List<DocumentTagRelationDO> relations = tagRelationMapper.selectListByDocumentId(documentId);
        if (relations.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> tagIds = relations.stream().map(DocumentTagRelationDO::getTagId).collect(Collectors.toList());
        return tagMapper.selectBatchIds(tagIds);
    }

    @Override
    public Long getOrCreateByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        name = name.trim();
        // 查找已有标签
        DocumentTagDO existing = tagMapper.selectByName(name);
        if (existing != null) {
            return existing.getId();
        }
        // 不存在则创建，分配随机颜色
        DocumentTagDO tag = new DocumentTagDO();
        tag.setName(name);
        tag.setColor(generateRandomColor());
        tag.setSort(0);
        tag.setStatus(0);
        tagMapper.insert(tag);
        return tag.getId();
    }

    /**
     * 生成随机柔和颜色（避免太暗或太亮）
     */
    private String generateRandomColor() {
        String[] colors = {"#1890ff", "#52c41a", "#faad14", "#f5222d", "#722ed1",
                "#13c2c2", "#eb2f96", "#fa8c16", "#a0d911", "#2f54eb"};
        return colors[(int) (Math.random() * colors.length)];
    }

    private void validateTagExists(Long id) {
        if (tagMapper.selectById(id) == null) {
            throw exception(ErrorCodeConstants.TAG_NOT_EXISTS);
        }
    }

    private void validateTagNameUnique(Long id, String name) {
        DocumentTagDO existing = tagMapper.selectByName(name);
        if (existing != null && !existing.getId().equals(id)) {
            throw exception(ErrorCodeConstants.TAG_NAME_DUPLICATE);
        }
    }

}
