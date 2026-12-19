package com.soar.system.domain;

import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 用户和岗位关联 sys_user_post
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
@Builder
@ToString
@EqualsAndHashCode(callSuper = false)
@Schema(description = "用户和岗位关联 sys_user_post")
public class SysUserPost extends BaseModel<Long> {
    private static final long serialVersionUID = 1L;
    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Long userId;

    /**
     * 岗位ID
     */
    @Schema(description = "岗位ID")
    private Long postId;
}
