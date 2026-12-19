package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.github.pagehelper.PageInfo;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.soar.system.domain.SysArea;
import com.soar.system.service.ISysAreaService;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;

import java.util.List;
import java.util.Date;
/**
 * 地区 Controller
 * 
 * @author admin
 * @date 2025/01/12 20:27
 */
@RestController
@RequestMapping("/system/area")
@Tag(name = "地区")
public class SysAreaController extends SecurityController{

	private final ISysAreaService sysAreaService;

	public SysAreaController(ISysAreaService sysAreaService) {
		this.sysAreaService = sysAreaService;
	}

	/**
     * 查询地区列表

	 * @param code 地区编码
	 * @param name 地区名称
	 * @param level 地区等级 分省市区
	 * @param ancestors 祖籍ID列表
	 * @param ancestorsName 祖籍名列表
	 * @param parentId 父id
     * @return 操作结果
     * @author admin
     * @date 2025/01/12 20:27
     */
	@GetMapping("/list")
	@Operation(summary = "查询地区列表", parameters = {
			@Parameter(name = "code", description = "地区编码"),
			@Parameter(name = "name", description = "地区名称"),
			@Parameter(name = "level", description = "地区等级 分省市区"),
			@Parameter(name = "ancestors", description = "祖籍ID列表"),
			@Parameter(name = "ancestorsName", description = "祖籍名列表"),
			@Parameter(name = "parentId", description = "父id")})
	public TypedResult<TypedListData<SysArea>> list(
			@RequestParam(value = "code", required = false) Integer code,
			@RequestParam(value = "name", required = false) String name,
			@RequestParam(value = "level", required = false) Integer level,
			@RequestParam(value = "ancestors", required = false) String ancestors,
			@RequestParam(value = "ancestorsName", required = false) String ancestorsName,
			@RequestParam(value = "parentId", required = false) Integer parentId) {
		startPage();
		List<SysArea> list = sysAreaService.selectList(code, name, level, ancestors, ancestorsName, parentId);
		return TypedResult.list(list, new PageInfo<>(list).getTotal());
	}

	/**
	* 获取地区详情

	* @param id 地区ID
	* @return 响应结果
	* @author apple
	* @date 2023/5/27 18:36
	*/
	@PreAuthorize("hasAuthority('system:area:list')")
	@GetMapping("/byid")
	@Operation(summary = "获取地区详情", parameters = {
			@Parameter(name = "id", description = "地区ID")
	})
	public TypedResult<SysArea> byid(@RequestParam("id") Integer id) {
		return TypedResult.success(sysAreaService.selectById(id));
	}

	/**
	 * 新增地区

	 * @param sysArea 地区
	 * @return 操作结果
	 * @author admin
	 * @date 2025/01/12 20:27
	 */
	@Log(title = "地区", businessType = BusinessType.INSERT)
	@PreAuthorize("hasAuthority('system:area:add')")
	@PostMapping("/add")
	@Operation(summary = "新增地区")
	public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysArea sysArea) {
		sysArea.setCreatedBy(getUserId());
		sysArea.setCreatedAt(new Date());
		boolean success = sysAreaService.insert(sysArea);
		return success
				? TypedResult.success("新增地区成功", true)
				: TypedResult.error("新增地区失败", false);
	}

	/**
	 * 保存编辑地区

	 * @param sysArea 地区
	 * @return 操作结果
	 * @author admin
	 * @date 2025/01/12 20:27
	 */
	@Log(title = "地区", businessType = BusinessType.UPDATE)
	@PreAuthorize("hasAuthority('system:area:edit')")
	@PutMapping("/edit")
	@Operation(summary = "保存编辑地区")
	public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysArea sysArea) {
		sysArea.setUpdatedBy(getUserId());
		sysArea.setUpdatedAt(new Date());
		boolean success = sysAreaService.update(sysArea);
		return success
				? TypedResult.success("修改地区成功！", true)
				: TypedResult.error("修改地区失败", false);
	}

	/**
	 * 删除地区

	 * @param ids 地区ID
	 * @return 操作结果
	 * @author admin
	 * @date 2025/01/12 20:27
	 */
	@Log(title = "地区", businessType = BusinessType.DELETE)
	@PreAuthorize("hasAuthority('system:area:remove')")
	@DeleteMapping("/remove")
	@Operation(summary = "删除地区", parameters = {
			@Parameter(name = "ids", description = "id列表，逗号分隔", required = true)
	})
	public TypedResult<Boolean> remove(
			@RequestParam("ids") Integer[] ids) {
		boolean success = sysAreaService.deleteByIds(ids);
		return success
				? TypedResult.success("删除地区成功", true)
				: TypedResult.error("删除地区失败", false);
	}
}
