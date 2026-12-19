package com.soar.core.base;

import com.github.pagehelper.Page;
import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BaseControllerTest {

    private final TestableBaseController controller = new TestableBaseController();

    @Test
    void listAndSuccessHelpersUseTypedResponses() {
        Page<String> page = new Page<>(1, 10);
        page.setTotal(3);
        page.add("a");
        page.add("b");

        TypedResult<TypedListData<String>> list = controller.toList(page);
        TypedResult<String> success = controller.success("ok");
        TypedResult<String> successWithMsg = controller.success("done", "payload");

        assertThat(list.getCode()).isZero();
        assertThat(list.getData().getRows()).containsExactly("a", "b");
        assertThat(list.getData().getTotal()).isEqualTo(3);

        assertThat(success.getCode()).isZero();
        assertThat(success.getData()).isEqualTo("ok");

        assertThat(successWithMsg.getCode()).isZero();
        assertThat(successWithMsg.getMsg()).isEqualTo("done");
        assertThat(successWithMsg.getData()).isEqualTo("payload");
    }

    @Test
    void ajaxAndErrorHelpersUseTypedResponses() {
        TypedResult<Boolean> ajaxSuccess = controller.toAjax(true, Boolean.TRUE, "saved", "failed");
        TypedResult<Boolean> ajaxFailed = controller.toAjax(false, Boolean.FALSE, "saved", "failed");
        TypedResult<Void> defaultError = controller.error();
        TypedResult<Void> customError = controller.error(ErrorCode.ERROR_NO_AUTH, null);

        assertThat(ajaxSuccess.getCode()).isZero();
        assertThat(ajaxSuccess.getMsg()).isEqualTo("saved");
        assertThat(ajaxSuccess.getData()).isTrue();

        assertThat(ajaxFailed.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(ajaxFailed.getMsg()).isEqualTo("failed");
        assertThat(ajaxFailed.getData()).isFalse();

        assertThat(defaultError.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(defaultError.getMsg()).isEqualTo(ErrorCode.ERROR.getName());

        assertThat(customError.getCode()).isEqualTo(ErrorCode.ERROR_NO_AUTH.getCode());
        assertThat(customError.getMsg()).isEqualTo(ErrorCode.ERROR_NO_AUTH.getName());
    }

    static class TestableBaseController extends BaseController {
    }
}
