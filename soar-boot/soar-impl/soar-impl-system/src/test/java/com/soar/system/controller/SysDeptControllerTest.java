package com.soar.system.controller;

import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.model.TreeData;
import com.soar.core.exception.business.BusinessException;
import com.soar.system.domain.SysDept;
import com.soar.system.domain.SysUser;
import com.soar.system.service.ISysDeptService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysDeptControllerTest {

    private final ISysDeptService sysDeptService = mock(ISysDeptService.class);

    @Test
    void listAndReadEndpointsUseTypedResponses() {
        SysDept dept = dept(1L, 10L, "1001", "研发中心");
        SysDept child = dept(2L, 1L, "100101", "后端组");
        TreeData treeData = new TreeData();
        treeData.setLabel("研发中心");
        treeData.setValue("1001");

        when(sysDeptService.selectList(1L, 10L, "1001", "", 0, 1)).thenReturn(List.of(dept));
        when(sysDeptService.deptTreeTableData(1L, 10L, "1001", "研发", 0, null)).thenReturn(List.of(dept));
        when(sysDeptService.children(10L, 0)).thenReturn(new ArrayList<>(List.of(child)));
        when(sysDeptService.buildTreeTableData(List.of(child))).thenReturn(List.of(child));
        when(sysDeptService.deptTreeSelectData()).thenReturn(List.of(treeData));
        when(sysDeptService.getTreeData(List.of(child, dept), "label", "value")).thenReturn(List.of(treeData));
        when(sysDeptService.selectById(1L)).thenReturn(dept);
        when(sysDeptService.children(1L, 2)).thenReturn(List.of(child));
        when(sysDeptService.selectByCode("1001")).thenReturn(List.of(dept, child));

        TestableSysDeptController controller = new TestableSysDeptController(sysDeptService, user(99L, 10L, dept));

        TypedResult<TypedListData<SysDept>> list = controller.list(1L, 10L, null, "1001", 1);
        TypedResult<List<SysDept>> treeTable = controller.deptTreeTableData(1L, 10L, "1001", "研发");
        TypedResult<List<SysDept>> treeTableByUser = controller.deptTreeTableDataByUser();
        TypedResult<List<TreeData>> tree = controller.treeData();
        TypedResult<List<TreeData>> treeByUser = controller.treeDataByUser("label", "value");
        TypedResult<SysDept> detail = controller.getById(1L);
        TypedResult<List<SysDept>> children = controller.children(1L, 2);
        TypedResult<List<SysDept>> missingChildren = controller.children(9L, 2);
        TypedResult<List<SysDept>> byCode = controller.bycode("1001");

        assertThat(list.getCode()).isZero();
        assertThat(list.getData().getRows()).containsExactly(dept);
        assertThat(list.getData().getTotal()).isEqualTo(1);

        assertThat(treeTable.getCode()).isZero();
        assertThat(treeTable.getData()).containsExactly(dept);

        assertThat(treeTableByUser.getCode()).isZero();
        assertThat(treeTableByUser.getData()).containsExactly(child);

        assertThat(tree.getCode()).isZero();
        assertThat(tree.getData()).containsExactly(treeData);

        assertThat(treeByUser.getCode()).isZero();
        assertThat(treeByUser.getData()).containsExactly(treeData);

        assertThat(detail.getCode()).isZero();
        assertThat(detail.getData()).isEqualTo(dept);

        assertThat(children.getCode()).isZero();
        assertThat(children.getData()).containsExactly(child);

        assertThat(missingChildren.getCode()).isZero();
        assertThat(missingChildren.getData()).isNull();

        assertThat(byCode.getCode()).isZero();
        assertThat(byCode.getData()).containsExactly(dept, child);
    }

    @Test
    void writeAndValidationEndpointsUseTypedResponses() {
        SysDept dept = dept(1L, 10L, "1001", "研发中心");

        when(sysDeptService.checkDeptNameUnique(1L, 10L, "研发中心")).thenReturn(true, true);
        when(sysDeptService.insert(dept)).thenReturn(true);
        when(sysDeptService.update(dept)).thenReturn(false);
        when(sysDeptService.deleteByIds(new Long[]{1L, 2L}, true)).thenReturn(true);
        when(sysDeptService.checkDeptNameUnique(1L, 10L, "新名称")).thenReturn(false);
        when(sysDeptService.checkDeptCodeUnique(1L, "1001")).thenReturn(true);

        TestableSysDeptController controller = new TestableSysDeptController(sysDeptService, user(99L, 10L, dept));

        TypedResult<Boolean> add = controller.addSave(dept);
        TypedResult<Boolean> edit = controller.editSave(dept);
        TypedResult<Boolean> remove = controller.remove(new Long[]{1L, 2L});
        TypedResult<Boolean> nameUnique = controller.checkDeptNameUnique(1L, 10L, "新名称");
        TypedResult<Boolean> codeUnique = controller.checkDeptCodeUnique(1L, "1001");

        assertThat(add.getCode()).isZero();
        assertThat(add.getData()).isTrue();

        assertThat(edit.getCode()).isZero();
        assertThat(edit.getData()).isFalse();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getData()).isTrue();

        assertThat(nameUnique.getCode()).isZero();
        assertThat(nameUnique.getData()).isFalse();

        assertThat(codeUnique.getCode()).isZero();
        assertThat(codeUnique.getData()).isTrue();
    }

    @Test
    void addAndEditStillEnforceBusinessValidation() {
        SysDept dept = dept(1L, 1L, "1001", "研发中心");
        when(sysDeptService.checkDeptNameUnique(1L, 1L, "研发中心")).thenReturn(false);

        TestableSysDeptController controller = new TestableSysDeptController(sysDeptService, user(99L, 10L, dept));

        assertThatThrownBy(() -> controller.addSave(dept))
                .isInstanceOf(BusinessException.class)
                .hasMessage("新增部门'研发中心'失败，部门名称已存在");

        when(sysDeptService.checkDeptNameUnique(1L, 1L, "研发中心")).thenReturn(true);

        assertThatThrownBy(() -> controller.editSave(dept))
                .isInstanceOf(BusinessException.class)
                .hasMessage("修改部门'研发中心'失败，上级部门不能是自己");
    }

    private SysDept dept(Long id, Long parentId, String code, String name) {
        SysDept dept = new SysDept();
        dept.setId(id);
        dept.setParentId(parentId);
        dept.setDeptCode(code);
        dept.setDeptName(name);
        dept.setStatus(1);
        dept.setOrderNum(1);
        return dept;
    }

    private SysUser user(Long id, Long deptId, SysDept dept) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setDeptId(deptId);
        user.setDept(dept);
        return user;
    }

    static class TestableSysDeptController extends SysDeptController {
        private final SysUser user;

        TestableSysDeptController(ISysDeptService deptService, SysUser user) {
            super(deptService);
            this.user = user;
        }

        @Override
        public SysUser getUser() {
            return user;
        }

        @Override
        protected void startPage() {
        }
    }
}
