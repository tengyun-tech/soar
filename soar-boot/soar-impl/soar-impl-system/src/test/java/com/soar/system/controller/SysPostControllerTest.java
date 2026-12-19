package com.soar.system.controller;

import com.github.pagehelper.Page;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.core.exception.business.BusinessException;
import com.soar.core.utils.excel.ExcelUtils;
import com.soar.system.domain.SysPost;
import com.soar.system.service.ISysPostService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class SysPostControllerTest {

    private final ISysPostService postService = mock(ISysPostService.class);
    private final TestableSysPostController controller = new TestableSysPostController(postService);

    @BeforeEach
    void setUpRequestContext() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setParameter("pageNum", "1");
        request.setParameter("pageSize", "10");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void clearRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void listWrapsPagedRowsIntoTypedListData() {
        SysPost query = new SysPost();
        query.setStatus("0");

        Page<SysPost> posts = new Page<>(1, 10);
        posts.setTotal(3);
        posts.add(post("DEV", "开发"));
        when(postService.selectList(query)).thenReturn(posts);

        TypedResult<TypedListData<SysPost>> response = controller.list(query);

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData().getTotal()).isEqualTo(3);
        assertThat(response.getData().getRows()).hasSize(1);
        assertThat(response.getData().getRows().get(0).getPostCode()).isEqualTo("DEV");
    }

    @Test
    void removeAndUniquenessChecksUseTypedBridgeResponses() {
        when(postService.deleteByIds("1,2")).thenReturn(true);
        when(postService.checkPostNameUnique(1L, "开发")).thenReturn(true);
        when(postService.checkPostCodeUnique(1L, "DEV")).thenReturn(false);

        TypedResult<Boolean> remove = controller.remove("1,2");
        TypedResult<Boolean> nameUnique = controller.checkPostNameUnique(1L, "开发");
        TypedResult<Boolean> codeUnique = controller.checkPostCodeUnique(1L, "DEV");

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEmpty();
        assertThat(remove.getData()).isTrue();

        assertThat(nameUnique.getCode()).isZero();
        assertThat(nameUnique.getData()).isTrue();

        assertThat(codeUnique.getCode()).isZero();
        assertThat(codeUnique.getData()).isFalse();
    }

    @Test
    void addAndEditReturnTypedBooleanPayloads() {
        SysPost post = post("DEV", "开发");

        when(postService.checkPostNameUnique(null, "开发")).thenReturn(true);
        when(postService.checkPostCodeUnique(null, "DEV")).thenReturn(true);
        when(postService.insert(post)).thenReturn(true);

        when(postService.checkPostNameUnique(1L, "开发")).thenReturn(true);
        when(postService.checkPostCodeUnique(1L, "DEV")).thenReturn(true);
        when(postService.update(post)).thenReturn(false);

        TypedResult<Boolean> add = controller.addSave(post);
        post.setId(1L);
        TypedResult<Boolean> edit = controller.editSave(post);

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEmpty();
        assertThat(add.getData()).isTrue();
        assertThat(post.getCreatedBy()).isEqualTo(99L);

        assertThat(edit.getCode()).isZero();
        assertThat(edit.getMsg()).isEmpty();
        assertThat(edit.getData()).isFalse();
        assertThat(post.getUpdatedBy()).isEqualTo(99L);
    }

    @Test
    void addAndEditRejectDuplicateConstraints() {
        SysPost add = post("DEV", "开发");
        SysPost edit = post("OPS", "运维");
        edit.setId(1L);

        when(postService.checkPostNameUnique(null, "开发")).thenReturn(false);
        when(postService.checkPostNameUnique(1L, "运维")).thenReturn(true);
        when(postService.checkPostCodeUnique(1L, "OPS")).thenReturn(false);

        assertThatThrownBy(() -> controller.addSave(add))
                .isInstanceOf(BusinessException.class)
                .hasMessage("新增岗位'开发'失败，岗位名称已存在");

        assertThatThrownBy(() -> controller.editSave(edit))
                .isInstanceOf(BusinessException.class)
                .hasMessage("新增岗位'运维'失败，岗位编码已存在");
    }

    @Test
    void exportReturnsTypedFileNamePayload() {
        SysPost query = new SysPost();
        query.setStatus("0");

        Page<SysPost> posts = new Page<>(1, 10);
        posts.setTotal(2);
        posts.add(post("DEV", "开发"));
        when(postService.selectList(query)).thenReturn(posts);

        try (MockedStatic<ExcelUtils> excelUtils = mockStatic(ExcelUtils.class)) {
            excelUtils.when(() -> ExcelUtils.exportExcelToFile(List.of(posts.get(0)), "岗位管理", SysPost.class))
                    .thenReturn("posts.xlsx");

            TypedResult<Map<String, Object>> response = controller.export(query);

            assertThat(response.getCode()).isZero();
            assertThat(response.getMsg()).isEmpty();
            assertThat(response.getData()).containsEntry("fileName", "posts.xlsx");
        }
    }

    private SysPost post(String code, String name) {
        SysPost post = new SysPost();
        post.setPostCode(code);
        post.setPostName(name);
        post.setPostSort("1");
        post.setStatus("0");
        return post;
    }

    static class TestableSysPostController extends SysPostController {
        TestableSysPostController(ISysPostService postService) {
            super(postService);
        }

        @Override
        public Long getUserId() {
            return 99L;
        }
    }
}
