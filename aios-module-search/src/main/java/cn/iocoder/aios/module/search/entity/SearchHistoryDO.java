package cn.iocoder.aios.module.search.entity;

import cn.iocoder.aios.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 搜索历史 DO
 *
 * @author AI Knowledge Team
 */
@TableName("ak_search_history")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchHistoryDO extends BaseDO {

    /**
     * 搜索历史ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 搜索关键词
     */
    private String keyword;

    /**
     * 搜索类型（keyword、semantic、mixed）
     */
    private String searchType;

    /**
     * 结果数量
     */
    private Integer resultCount;

    /**
     * 搜索时间
     */
    private LocalDateTime searchTime;

}
