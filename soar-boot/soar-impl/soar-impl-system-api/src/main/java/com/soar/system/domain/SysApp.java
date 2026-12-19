package com.soar.system.domain;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 应用程序表 sys_app
 * 
 * @author Tengyun Tech
 * @date 2022-06-29
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "应用程序表 sys_app")
public class SysApp extends BaseModel<Long> {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 名称
	 */
    @Schema(description = "名称")
	private String name;
	/**
	 * 应用ID
	 */
    @Schema(description = "应用ID，，为空时自动生成")
	private String appid;
	/**
	 * 应用密钥
	 */
    @Schema(description = "应用密钥，为空时自动生成")
	private String appkey;
	/**
	 * 应用私钥
	 */
    @Schema(description = "应用私钥，为空时自动生成")
	private String prikey;
	/**
	 * 应用公钥
	 */
    @Schema(description = "应用公钥，为空时自动生成")
	private String pubkey;
	/**
	 * 平台私钥
	 */
    @Schema(description = "平台私钥，为空时自动生成")
	private String platprikey;
	/**
	 * 平台公钥
	 */
    @Schema(description = "平台公钥，为空时自动生成")
	private String platpubkey;
	/**
	* 登陆失败几次后开启图形验证码,-1-一直关闭,0-一直开启,1-失败一次后开启
	*/
	private Integer validCode;
	/**
	 * 类型：android,ios,web,microapp
	 */
    @Schema(description = "类型：android,ios,web,microapp")
	private String type;
	/**
	 * 联系人
	 */
    @Schema(description = "联系人")
	private String contactUser;
	/**
	* 二维码
	*/
	@Schema(description = "二维码")
	private String qrcode;
	/**
	* 关于我们
	*/
	@Schema(description = "关于我们")
	private String aboutUs;
	/**
	* 注册协议
	*/
	@Schema(description = "注册协议")
	private String registerProtocol;
	/**
	* 隐私协议
	*/
	@Schema(description = "隐私协议")
	private String privacyProtocol;
	/**
	 * 联系电话
	 */
    @Schema(description = "联系电话")
	private String contactPhone;
	/**
	 * 应用描述
	 */
    @Schema(description = "应用描述")
	private String desp;
	/**
	* 版本
	*/
	@Schema(description = "版本")
	private String version;
}
