package cn.iocoder.aios.module.search.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 文档切片 DO（用于语义搜索）
 *
 * @author AI Knowledge Team
 */
@TableName("ak_doc_chunk")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocChunkDO {

    /**
     * 切片ID
     */
    @TableId
    private Long id;

    /**
     * 文档ID
     */
    private Long docId;

    /**
     * 切片序号
     */
    private Integer chunkIndex;

    /**
     * 切片内容
     */
    private String content;

    /**
     * 向量数据（JSON数组）
     */
    private String embedding;

    /**
     * 页码
     */
    private Integer pageNumber;

    /**
     * 租户编号（框架自动过滤需要）
     */
    private Long tenantId;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 更新时间
     */
    private String updateTime;

}
