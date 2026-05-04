package cn.iocoder.aios.module.document.controller.admin.classify.vo;

import cn.iocoder.aios.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 分类规则分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ClassifyRulePageReqVO extends PageParam {

    @Schema(description = "规则名称")
    private String name;

    @Schema(description = "规则类型")
    private Integer type;

    @Schema(description = "是否启用")
    private Boolean enabled;

}
