package cn.iocoder.aios.module.graph.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 图谱关系类型枚举
 */
@Getter
@AllArgsConstructor
public enum GraphRelationType {

    // 人 → 文档（行为关系）
    AUTHORED("AUTHORED", "创建了", "person_to_document"),
    EDITED("EDITED", "编辑了", "person_to_document"),
    VIEWED("VIEWED", "浏览了", "person_to_document"),
    DOWNLOADED("DOWNLOADED", "下载了", "person_to_document"),

    // 人 → 部门
    BELONGS_TO("BELONGS_TO", "属于", "person_to_department"),

    // 文档 → 文档
    REFERENCES("REFERENCES", "引用了", "document_to_document"),
    SIMILAR_TO("SIMILAR_TO", "相似于", "document_to_document"),

    // 文档 → 素材
    CONTAINS_MEDIA("CONTAINS_MEDIA", "包含素材", "document_to_media"),

    // 文档 → 概念
    MENTIONS("MENTIONS", "提及了", "document_to_concept"),

    // 文档 → 分类/标签
    CLASSIFIED("CLASSIFIED", "归类为", "document_to_category");

    /**
     * 类型编码
     */
    private final String code;

    /**
     * 类型名称（动作描述）
     */
    private final String name;

    /**
     * 关系分组
     */
    private final String group;

}
