package com.soar.system.domain;

import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 用户和角色关联 sys_user_role
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
@Builder
@ToString
@EqualsAndHashCode(callSuper = false)
@Schema(description = "用户和角色关联 sys_user_role")
public class SysUserRole extends BaseModel<Long> {
    private static final long serialVersionUID = 1L;
    /**
     * 用户Id
     */
    @Schema(description = "用户UID")
    private Long userId;

    /**
     * 角色Id
     */
    @Schema(description = "角色UID")
    private Long roleId;
}
