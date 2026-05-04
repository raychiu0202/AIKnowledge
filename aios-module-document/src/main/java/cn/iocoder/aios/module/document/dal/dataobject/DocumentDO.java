package cn.iocoder.aios.module.document.dal.dataobject;

import cn.iocoder.aios.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 文档 DO
 *
 * @author 芋道源码
 */
@TableName("document")
@KeySequence("document_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentDO extends BaseDO {

    /**
     * 文档ID
     */
    private Long id;

    /**
     * 文档标题
     */
    private String title;

    /**
     * 文档内容
     */
    private String content;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 密级等级（1-公开 2-内部 3-敏感 4-重要 5-核心）
     */
    private Integer secretLevel;

    /**
     * 数据分类ID（合规维度 - GB/T 43697）
     */
    private Long dataCategoryId;

    /**
     * 文件路径
     */
    private String filePath;

    /**
     * 原始文件名
     */
    private String fileName;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件类型（pdf/docx/txt等）
     */
    private String fileType;

    /**
     * 当前版本号
     */
    private Integer version;

    /**
     * 状态
     * 0-草稿 1-已发布 2-已归档
     */
    private Integer status;

    /**
     * 浏览次数
     */
    private Integer viewCount;

    /**
     * 下载次数
     */
    private Integer downloadCount;

    /**
     * 发布时间
     */
    private LocalDateTime publishTime;

}
