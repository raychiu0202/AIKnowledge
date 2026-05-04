package cn.iocoder.aios.module.search.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.Setting;

import java.time.LocalDateTime;

/**
 * 文档 ES 索引实体
 *
 * @author AI Knowledge Team
 */
@Document(indexName = "document_index")
@Setting(shards = 1, replicas = 0)
@Data
public class DocumentIndex {

    /**
     * ES 文档 ID（与文档 ID 相同）
     */
    @Id
    private Long id;

    /**
     * 文档标题（分词索引）
     */
    @Field(type = FieldType.Text, analyzer = "standard", searchAnalyzer = "standard")
    private String title;

    /**
     * 文档摘要（分词索引）
     */
    @Field(type = FieldType.Text, analyzer = "standard", searchAnalyzer = "standard")
    private String summary;

    /**
     * 文件名（分词索引）
     */
    @Field(type = FieldType.Text, analyzer = "standard", searchAnalyzer = "standard")
    private String fileName;

    /**
     * 文件正文内容（分词索引）
     */
    @Field(type = FieldType.Text, analyzer = "standard", searchAnalyzer = "standard")
    private String content;

    /**
     * 文件类型
     */
    @Field(type = FieldType.Keyword)
    private String fileType;

    /**
     * 分类ID
     */
    @Field(type = FieldType.Long)
    private Long categoryId;

    /**
     * 分类名称
     */
    @Field(type = FieldType.Keyword)
    private String categoryName;

    /**
     * 标签列表
     */
    @Field(type = FieldType.Keyword)
    private String[] tags;

    /**
     * 密级（1-5）
     */
    @Field(type = FieldType.Integer)
    private Integer secretLevel;

    /**
     * 数据分类ID
     */
    @Field(type = FieldType.Long)
    private Long dataCategoryId;

    /**
     * 状态（0草稿 1已发布）
     */
    @Field(type = FieldType.Integer)
    private Integer status;

    /**
     * 创建时间
     */
    @Field(type = FieldType.Date)
    private LocalDateTime createTime;

}
