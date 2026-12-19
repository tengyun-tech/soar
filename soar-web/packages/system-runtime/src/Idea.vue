<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:idea:list'">
      <el-form :inline="true" ref="selectForm" :model="selectFormModel" :label-position="'right'" label-width="80px"
               class="query-form" @submit.prevent>
        <el-form-item label="类型" prop="type">
          <el-select v-model="selectFormModel.type" placeholder="请选择类型" clearable>
            <el-option
              v-for="option in optionData"
              :key="option.value"
              :label="option.label"
              :value="option.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="selectFormModel.status" placeholder="请选择状态" clearable>
            <el-option
              v-for="option in statusData"
              :key="option.value"
              :label="option.label"
              :value="option.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系方式" prop="contact">
          <el-input v-model="selectFormModel.contact" placeholder="请输入联系方式" style="width: 200px" clearable
                    @keyup.enter="onSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search"  @click="onSearch">搜索</el-button>
          <el-button type="warning" :icon="Refresh"  @click="onRefreshSelectForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-row>
    <Toolbar>
      <el-button type="primary" :icon="Plus" @click="handleAdd" v-permission="'system:idea:add'" size="small">
        新增
      </el-button>
      <el-button type="info" :icon="Edit" :disabled="pageData.isBatchEditDisabled" plain size="small"
                 @click="handleBatchEdit" v-permission="'system:idea:edit'">编辑
      </el-button>
      <el-button type="danger" :icon="Delete" :disabled="pageData.isBatchRemoveDisabled" plain size="small"
                 @click="handleBatchDelete" v-permission="'system:idea:remove'">删除
      </el-button>
    </Toolbar>
    <data-table ref="dataTable"
                :options="options"
                :operates="operates"
                :api="getIdeaList"
                :columns="columns"
                :query="selectFormModel"
                @handleSelectionChange="handleSelectionChange" />
    <IdeaEdit ref="editDlg" @refresh="onSearch"></IdeaEdit>
    <IdeaReply ref="replyDlg" @refresh="onSearch"></IdeaReply>
  </div>
</template>
<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import { getIdeaList, removeIdea, type IdeaQueryParams, type IdeaRecord } from "@soar/system-api/system/idea";
import { h, reactive, ref } from "vue";
import { resetForm } from "@soar/core/common/utils";
import { Plus, Delete, Edit, Refresh, Search } from "@element-plus/icons-vue";
import IdeaEdit from "./IdeaEdit.vue";
import IdeaReply from "./IdeaReply.vue";
import { ElTag } from "element-plus";
import type {FormInstance} from "element-plus";
import toast from "@soar/core/common/toast";
import type {ApiResult} from "@soar/shared";
import type {DataTableColumnType, DataTableOptionsType} from "@soar/component/dataTable/DataTableType";

type RefreshableTableRef = {
  refresh: () => void;
};

type IdeaEditDialogRef = {
  show: (title: string, isEdit: boolean, data?: IdeaRecord) => void;
};

type IdeaReplyDialogRef = {
  show: (data?: IdeaRecord) => void;
};

const dataTable = ref<RefreshableTableRef | null>(null);
const selectForm = ref<FormInstance>();
const editDlg = ref<IdeaEditDialogRef | null>(null);
const replyDlg = ref<IdeaReplyDialogRef | null>(null);

/*搜索框*/
const selectFormModel = reactive<IdeaQueryParams>({
  type: "", content: "", contact: "", status: undefined
});
/*列信息*/
const columns: DataTableColumnType[] = [
  {
    label: "类型", prop: "type", align: "center", formatter: function(item: { type?: "1" | "2" | "3" | string }) {
      const trans = { "1": "功能建议", "2": "BUG反馈", "3": "业务咨询" };
      const ideaType = item.type;
      if (!ideaType) {
        return "";
      }
      return trans[ideaType as keyof typeof trans] || ideaType;
    }
  },
  { label: "内容", prop: "content", align: "left" },
  { label: "联系方式", prop: "contact", align: "center" },
  {
    label: "状态", prop: "status", align: "center", render: function(createElement: typeof h, row: { row: IdeaRecord }) {
      let type: "success" | "danger" = "danger";
      let txt = "未回复";
      if (row.row.status == 1) {
        type = "success";
        txt = "已回复";
      }
      return createElement(ElTag, {type}, () => txt);
    }
  },
  { label: "时间", prop: "createdAt", align: "center" }
];
// const editorOption: any = {
//     placeholder: "请输入内容"
// };
const optionData: { value: string, label: string }[] = [{ value: "1", label: "功能建议" },
  { value: "2", label: "BUG反馈" }, { value: "3", label: "业务咨询" }];

const statusData = [{value:null, label: "全部"},{value:0, label:"未回复"},{value:1,label: "已回复"}];

// table 的参数
const options: DataTableOptionsType = {
  stripe: true, // 是否为斑马纹 table
  loading: false, // 是否添加表格loading加载动画
  highlightCurrentRow: true, // 是否支持当前行高亮显示
  multipleSelect: true, // 是否支持列表项选中功能
  defaultSort: {
    prop: "id",
    order: "desc"
  }
};
/*操作栏*/
const operates = {
  title: "操作",
  width: "auto",
  fixed: "right",
  list: [
    {
      label: "编辑",
      type: "warning",
      icon: Edit,
      plain: true,
      disabled: (index: number, row: IdeaRecord) => {
        return false;
      },
      permission: "system:idea:edit",
      method: (index: number, row: IdeaRecord) => {
        handleEdit(index, row);
      }
    },
    {
      label: "回复",
      type: "success",
      icon: Edit,
      plain: true,
      disabled: (index: number, row: IdeaRecord) => {
        return false;
      },
      permission: "system:idea:edit",
      method: (index: number, row: IdeaRecord) => {
        handleReply(index, row);
      }
    },
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: (index: number, row: IdeaRecord) => {
        return false;
      },
      permission: "system:idea:remove",
      method: (index: number, row: IdeaRecord) => {
        handleDelete(index, row);
      }
    }
  ]
};

const pageData = reactive<{
  isBatchEditDisabled: boolean,
  isBatchRemoveDisabled: boolean,
  formData: IdeaRecord[]
}
>({
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: []
});

/*新增*/
function handleAdd() {
  editDlg.value?.show("新增系统意见建议", false);
}

/*编辑*/
function handleEdit(index: number, row: IdeaRecord) {
  editDlg.value?.show("编辑系统意见建议", true, row);
}

/**
 * 回复
 * @param index
 * @param row
 */
function handleReply(index: number, row: IdeaRecord){
  replyDlg.value?.show(row);
}

/*编辑*/
function handleBatchEdit(evt: MouseEvent) {
  const currentIdea = pageData.formData[0];
  if (!currentIdea) {
    return;
  }
  editDlg.value?.show("编辑系统意见建议", true, currentIdea);
}

/*删除*/
function handleDelete(index: number, row: IdeaRecord) {
  toast.confirm("确定要删除该系统意见建议？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning"
  }).then(() => {
    return removeIdea(row.id ? [row.id] : []);
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh();
    toast.success(response.msg||"删除成功");
  }).catch((e) => {
      if(e!="cancel") {
          console.error(e);
          if(!e.done) toast.error("删除失败");
      }
  });
}

/*批量删除*/
function handleBatchDelete() {
  toast.confirm("确定要删除选定系统意见建议？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning"
  }).then(() => {
    const ids = pageData.formData
      .map((item) => item.id)
      .filter((id): id is number => typeof id === "number");
    return removeIdea(ids);
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh();
    toast.success(response.msg);
  }).catch((e) => {
      if(e!="cancel") {
          console.error(e);
          if(!e.done) toast.error("删除失败");
      }
  });
}

/*选中事件*/
function handleSelectionChange(val: IdeaRecord[]): void {
  if (val) {
    pageData.isBatchRemoveDisabled = val.length <= 0;
    pageData.isBatchEditDisabled = val.length !== 1;
  }
  pageData.formData = val;
}

/*搜索*/
function onSearch(): void {
  dataTable.value?.refresh();
}

/*重置*/
function onRefreshSelectForm(): void {
  //恢复搜索默认信息
  resetForm(selectForm);
  onSearch();
}
</script>
<style scoped lang="scss">

</style>
