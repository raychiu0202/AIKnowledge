package cn.iocoder.aios.module.graph.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 图谱实体类型枚举
 */
@Getter
@AllArgsConstructor
public enum GraphEntityType {

    DOCUMENT("DOCUMENT", "文档", "#409EFF"),
    PERSON("PERSON", "人员", "#F56C6C"),
    DEPARTMENT("DEPARTMENT", "部门", "#A0522D"),
    CONCEPT("CONCEPT", "概念", "#9B59B6"),
    MEDIA("MEDIA", "素材", "#00BCD4"),
    CATEGORY("CATEGORY", "分类", "#E6A23C"),
    TAG("TAG", "标签", "#67C23A");

    /**
     * 类型编码
     */
    private final String code;

    /**
     * 类型名称
     */
    private final String name;

    /**
     * 显示颜色（前端图谱节点颜色）
     */
    private final String color;

}
