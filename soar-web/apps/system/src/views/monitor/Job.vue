<script setup lang='ts'>
import Toolbar from "@soar/component/Toolbar.vue";
import {
  addJob,
  checkCronExpressionIsValid,
  exportJob,
  getJobList,
  removeJob,
  runJob,
  updateJob,
  type JobQueryParams,
  type JobRecord
} from '@soar/system-api/monitor/job'
import DataTable from '@soar/component/dataTable/DataTable.vue'
import {download, validateForm} from "@soar/core/common/utils"
import { h, nextTick, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Download, List, Search, Refresh, Plus, Edit, Delete, VideoPlay, Reading } from '@element-plus/icons-vue'
import { ElForm, ElTag, type FormInstance, type FormRules } from 'element-plus'
import toast from "@soar/core/common/toast";
import type {ApiResult} from '@soar/shared'
import type {DataTableColumnType, DataTableOptionsType} from "@soar/component/dataTable/DataTableType";

const router = useRouter()

type RefreshableTableRef = {
  refresh: () => void;
}

type RequestError = {
  done?: boolean;
  data?: unknown;
}

type ValidationCallback = (error?: Error) => void;

const dataTable = ref<RefreshableTableRef | null>(null)
const selectForm = ref<FormInstance | null>(null)
const jobForm = ref<FormInstance | null>(null)


const selectFormModel = reactive<JobQueryParams>({
  jobName: '',
  jobGroup: '',
  status: '',
  pageNum: null,
  pageSize: null,
  orderByColumn: '',
  isAsc: ''
})

const dialog = reactive<{
  dialogFormVisible: boolean,
  title: string,
  isEdit: boolean,
  isBatchEditDisabled: boolean,
  isBatchRemoveDisabled: boolean,
  formData: JobRecord[],
  logVisible: boolean,
  row: JobRecord | Record<string, never>
}>({
  dialogFormVisible: false,
  title: '对话框',
  isEdit: false,
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
  logVisible: false,
  row: {}
})

const jobModel = reactive<JobRecord>({
  jobName: '',
  jobGroup: 'DEFAULT',
  invokeTarget: '',
  cronExpression: '',
  misfirePolicy: '1',
  concurrent: '1',
  status: '1',
  remark: ''
})

const jobFormRules: FormRules<typeof jobModel> = {
  jobName: [
    { required: true, message: '任务名称不能为空', trigger: ['blur', 'change'] }
  ],
  jobGroup: [
    { required: true, message: '任务分组不能为空', trigger: ['blur', 'change'] }
  ],
  invokeTarget: [
    { required: true, message: '调用目标字符串不能为空', trigger: ['blur', 'change'] }
  ],
  cronExpression: [
    { required: true, message: 'cron表达式不能为空', trigger: ['blur', 'change'] },
    { validator: validateCronExpressionIsValid, trigger: 'blur' }
  ]
}

const columns: DataTableColumnType[] = [
  { label: 'ID', prop: 'id', sortable: false, width: 80, align: 'center' },
  { label: '任务名称', prop: 'jobName', sortable: false },
  {
    label: '任务分组', prop: 'jobGroup', sortable: false, render: function(createElement: typeof h, row: { row: JobRecord }) {
      if (row && row.row && row.row.jobGroup === 'DEFAULT') {
        return createElement(ElTag, {
          type: 'success'
          }, ['默认']
        )
      } else if (row && row.row && row.row.jobGroup === 'SYSTEM') {
        return createElement(ElTag, {
          type: 'warning'
          }, ['系统']
        )
      } else {
        return createElement(ElTag, {
          type: 'danger'
          }, ['未知']
        )
      }
    }
  },
  { label: '调用串', prop: 'invokeTarget', sortable: false, showOverflowTooltip: true },
  { label: '执行表达式', prop: 'cronExpression', sortable: false, showOverflowTooltip: true },
  { label: '任务状态', prop: 'status', sortable: 'custom' },
  { label: '创建时间', prop: 'createdAt', sortable: 'custom', width: 160, showOverflowTooltip: true }
]

/*table 的参数*/
const options = reactive<DataTableOptionsType>({
  stripe: true, // 是否为斑马纹 table
  loading: false, // 是否添加表格loading加载动画
  highlightCurrentRow: true, // 是否支持当前行高亮显示
  multipleSelect: true // 是否支持列表项选中功能
})


/*操作栏*/
const operates = {
  width: 'auto',
  fixed: 'right',
  list: [
    {
      label: '编辑',
      type: 'warning',
      icon: Edit,
      plain: true,
      disabled: (index: number, row: JobRecord) => {
        return false
      },
      permission: 'monitor:job:edit',
      method: (index: number, row: JobRecord) => {
        handleEdit(index, row)
      }
    },
    {
      label: '删除',
      type: 'danger',
      icon: Delete,
      plain: true,
      disabled: (index: number, row: JobRecord) => {
        return false
      },
      permission: 'monitor:job:remove',
      method: (index: number, row: JobRecord) => {
        handleDelete(index, row)
      }
    },
    {
      label: '执行一次',
      type: 'success',
      icon: VideoPlay,
      plain: true,
      disabled: (index: number, row: JobRecord) => {
        return false
      },
      permission: 'monitor:job:changeStatus',
      method: (index: number, row: JobRecord) => {
        handleExec(index, row)
      }
    },
    {
      label: '详细',
      type: 'info',
      icon: Reading,
      plain: true,
      disabled: (index: number, row: JobRecord) => {
        return false
      },
      permission: 'monitor:job:detail',
      method: (index: number, row: JobRecord) => {
        handleLog(index, row)
      }
    }
  ]
}

/*校验cron表达式是否有效*/
function validateCronExpressionIsValid(rule: unknown, value: string, callback: ValidationCallback): void {
  checkCronExpressionIsValid({
    cronExpression: value
  }).then((res: ApiResult<boolean>) => {
    if (res.data === true) {
      callback()
    } else {
      callback(new Error('cron表达式不合法'))
    }
  }).catch((err: RequestError) => {
    console.log(err)
    callback(new Error('cron表达式不合法'))
  })
}

/*新增*/
function handleAdd(): void {
  dialog.title = '新增调度任务'
  dialog.isEdit = false
  dialog.dialogFormVisible = true
  dialog.logVisible = false
}

/*编辑*/
function handleEdit(index: number, row: JobRecord | null) {
  Object.assign(jobModel, row || dialog.formData[0])
  dialog.title = '编辑调度任务'
  dialog.isEdit = true
  dialog.dialogFormVisible = true
  dialog.logVisible = false
}

/*批量删除*/
function handleBatchDelete(): void {
  //删除
  toast.confirm('确定要删除选定调度任务吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const ids = dialog.formData
      .map((item: JobRecord) => item.id)
      .filter((id: JobRecord["id"]): id is number => typeof id === "number")
    return removeJob({ 'ids': ids })
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh()
    toast.success(response.msg||"删除成功")
  }).catch((e: RequestError | "cancel") => {
    if (e !== "cancel") {
      console.error(e)
      if (!e.done) toast.error("删除失败")
    }
  })
}

/*任务日志*/
function handleJobLogsInfo(): void {
  router.push('/sys/monitor/job/log').catch((e: RequestError) => {
    console.error(e)
  })
}

/*删除*/
function handleDelete(index: number, row: JobRecord): void {
  toast.confirm('确定要删除该调度任务吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    return removeJob({ 'ids': [Number(row.id)] })
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh()
    toast.success(response.msg||"删除成功")
  }).catch((e: RequestError | "cancel") => {
    if (e !== "cancel") {
      console.error(e)
      if (!e.done) toast.error("删除失败")
    }
  })
}

/*调用执行一次*/
function handleExec(index: number, row: JobRecord): void {
  toast.confirm('确定要立即执行一次吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    return runJob({ 'id': row.id ?? null, 'jobGroup': row.jobGroup })
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh()
    toast.success(response.msg||"执行成功")
  }).catch((e: RequestError | "cancel") => {
    if (e !== "cancel") {
      console.error(e)
      if (!e.done) toast.error("执行失败")
    }
  })
}

/*任务详情*/
function handleLog(index: number, row: JobRecord): void {
  dialog.logVisible = true
  dialog.dialogFormVisible = false
  dialog.row = row
  dialog.title = '任务详细'
}

/*导出excel*/
function handleExport(): void {
  toast.confirm('确定要导出当前查询的所有调度任务信息吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    selectFormModel.pageNum = null
    selectFormModel.pageSize = null
    selectFormModel.orderByColumn = 'id'
    selectFormModel.isAsc = 'asc'

    return exportJob(selectFormModel)
  }).then((response: ApiResult<{fileName?: string}>) => {
    if (response.data?.fileName) {
      download(response.data.fileName)
    }
  }).catch((e: RequestError | "cancel") => {
    if (e !== "cancel") {
      console.error(e)
      if (!e.done) toast.error("导出失败")
    }
  })
}

function submitForm(): void {
  jobForm.value?.validate((valid: boolean) => {
    if (valid) {
      if (dialog.isEdit) {
        //编辑
        updateJob(jobModel).then((response: ApiResult<null>) => {
          dataTable.value?.refresh()
          reset()
          dialog.dialogFormVisible = false
          toast.success(response.msg||"保存成功")
        }).catch((e: RequestError) => {
          console.error(e)
          validateForm(e.data as any, jobForm.value as unknown as typeof ElForm, jobFormRules)
        })
      } else {
        //新增
        addJob(jobModel).then((response: ApiResult<null>) => {
          dataTable.value?.refresh()
          reset()
          dialog.dialogFormVisible = false
          toast.success(response.msg)
        }).catch((e: RequestError) => {
          console.error(e)
          validateForm(e.data as any, jobForm.value as unknown as typeof ElForm, jobFormRules)
        })
      }
    }
  })
}


/*搜索*/
function onSearch(): void {
  dataTable.value?.refresh()
}

/*重置*/
function onRefreshSelectForm(): void {
  //恢复搜索默认信息
  selectForm.value?.resetFields()
  onSearch()
}


/*选中事件*/
function handleSelectionChange(val: JobRecord[]): void {
  if (val) {
    dialog.isBatchRemoveDisabled = val.length <= 0
    dialog.isBatchEditDisabled = val.length !== 1
  }
  dialog.formData = val
}

/*重置表单*/
function reset(): void {
  Object.assign(jobModel, {
    jobName: '',
    jobGroup: 'DEFAULT',
    invokeTarget: '',
    cronExpression: '',
    misfirePolicy: '1',
    concurrent: '1',
    status: '1',
    remark: ''
  })
}

/*关闭对话框*/
function closeDialog(): void {
  nextTick(() => {
    reset()
  })
}
</script>
<template>
  <div class='tableRow'>
    <el-row class='select-list' v-permission="'monitor:job:list'">
      <el-form :inline='true' ref='selectForm' :model='selectFormModel' :label-position="'right'"
               label-width='80px'>
        <el-form-item label='任务名称' prop='jobName'>
          <el-input v-model='selectFormModel.jobName' placeholder='任务名称' style='width: 200px' clearable
                    @keyup.enter='onSearch' />
        </el-form-item>
        <el-form-item label='任务分组' prop='jobGroup'>
          <el-select value='' v-model='selectFormModel.jobGroup' placeholder='任务分组'
                     @keyup.enter='onSearch'>
            <el-option label='默认' value='DEFAULT' />
            <el-option label='系统' value='SYSTEM' />
          </el-select>
        </el-form-item>
        <el-form-item label='任务状态' prop='status'>
          <el-select value='' v-model='selectFormModel.status' placeholder='任务状态' style='width: 200px'>
            <el-option label='正常' value='0' />
            <el-option label='停止' value='1' />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type='primary' :icon='Search' @click='onSearch'>搜索
          </el-button>
          <el-button type='warning' :icon='Refresh'
                     @click='onRefreshSelectForm'>重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-row>
    <Toolbar>
      <el-button type='primary' :icon='Plus' plain @click='handleAdd' size='small'
                 v-permission="'monitor:job:add'">
        新增
      </el-button>
      <el-button type='info' :icon='Edit' :disabled='dialog.isBatchEditDisabled' plain size='small'
                 @click='()=>{handleEdit(0,null)}' v-permission="'monitor:job:edit'"> 编辑
      </el-button>
      <el-button type='danger' :icon='Delete' :disabled='dialog.isBatchRemoveDisabled' plain size='small'
                 @click='handleBatchDelete' v-permission="'monitor:job:remove'"> 删除
      </el-button>
      <el-button type='warning' :icon='Download' plain @click='handleExport' size='small'
                 v-permission="'monitor:job:export'"> 导出
      </el-button>

      <el-button type='success' :icon='List' plain size='small'
                 @click='handleJobLogsInfo' v-permission="'monitor:job:log'"> 日志
      </el-button>
    </Toolbar>
    <data-table ref='dataTable'
                :api='getJobList'
                :options='options'
                :columns='columns'
                :operates='operates'
                :query='selectFormModel'
                @handle-selection-change='handleSelectionChange'
    />

    <el-dialog :title='dialog.title'
               v-model='dialog.dialogFormVisible'
               @close='closeDialog'
               :destroy-on-close='false'
               align-center
               width='600px'>
      <el-form :model='jobModel' ref='jobForm' label-width='100px' :rules='jobFormRules' size='small'>
        <el-form-item label='任务名称' prop='jobName'>
          <el-input v-model='jobModel.jobName' placeholder='任务名称' />
        </el-form-item>
        <el-form-item label='任务分组' prop='jobGroup'>
          <el-select value='' v-model='jobModel.jobGroup' placeholder='任务分组'>
            <el-option label='默认' value='DEFAULT' />
            <el-option label='系统' value='SYSTEM' />
          </el-select>
        </el-form-item>
        <el-form-item label='调用串' prop='invokeTarget'>
          <el-input v-model='jobModel.invokeTarget' placeholder='调用字符串' />
        </el-form-item>
        <el-form-item label='cron表达式' prop='cronExpression'>
          <el-input v-model='jobModel.cronExpression' placeholder='cron表达式' />
        </el-form-item>
        <el-form-item label='执行策略'>
          <el-radio-group v-model='jobModel.misfirePolicy'>
            <el-radio value='1'>立即执行</el-radio>
            <el-radio value='2'>执行一次</el-radio>
            <el-radio value='3'>放弃执行</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label='并发执行'>
          <el-switch v-model='jobModel.concurrent' active-color='#13ce66' inactive-color='#ff4949'
                     active-text='允许'
                     inactive-text='禁止'
                     active-value='0'
                     inactive-value='1' />
        </el-form-item>
        <el-form-item label='状态'>
          <el-switch v-model='jobModel.status' active-color='#13ce66' inactive-color='#ff4949'
                     active-text='正常'
                     inactive-text='停止'
                     active-value='0'
                     inactive-value='1' />
        </el-form-item>
        <el-form-item label='备注' prop='remark'>
          <el-input v-model='jobModel.remark' placeholder='备注' maxlength='100' />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class='dialog-footer'>
          <el-button type='primary' @click='submitForm'>确 定</el-button><el-button @click='dialog.dialogFormVisible=false'>取 消</el-button>
          
        </div>
      </template>
    </el-dialog>

    <el-dialog :title='dialog.title' v-model='dialog.logVisible'
               :destroy-on-close='false'
               align-center
               width='800px'>
      <el-row class='item'>
        <el-col :span='12'>
          <el-row>
            <el-col :span='8'>
              任务编号：
            </el-col>
            <el-col :span='16'>
              <span> {{ dialog.row.id }}</span>
            </el-col>
          </el-row>
        </el-col>
        <el-col :span='12'>
          <el-row>
            <el-col :span='8'>
              任务分组：
            </el-col>
            <el-col :span='16'>
              <span v-if="dialog.row.jobGroup==='DEFAULT'"> 默认 </span>
              <span v-else-if="dialog.row.jobGroup==='SYSTEM'"> 系统 </span>
            </el-col>
          </el-row>
        </el-col>
      </el-row>
      <el-row class='item'>
        <el-col :span='12'>
          <el-row>
            <el-col :span='8'>
              任务名称：
            </el-col>
            <el-col :span='16'>
              <span>{{ dialog.row.jobName }}</span>
            </el-col>
          </el-row>
        </el-col>
        <el-col :span='12'>
          <el-row>
            <el-col :span='8'>
              创建时间：
            </el-col>
            <el-col :span='16'>
              <span> {{ dialog.row.createdAt }}</span>
            </el-col>
          </el-row>
        </el-col>
      </el-row>
      <el-row class='item'>
        <el-col :span='12'>
          <el-row>
            <el-col :span='8'>
              任务状态：
            </el-col>
            <el-col :span='16'>
              <span v-if="dialog.row.status==='0'"> 正常 </span>
              <span v-else-if="dialog.row.status==='1'"> 停止 </span>
            </el-col>
          </el-row>
        </el-col>
        <el-col :span='12'>
          <el-row>
            <el-col :span='8'>
              下次执行时间：
            </el-col>
            <el-col :span='16'>
              <span> {{ dialog.row.nextValidTime }}</span>
            </el-col>
          </el-row>
        </el-col>
      </el-row>

      <el-row class='item'>
        <el-col :span='4'>
          cron表达式：
        </el-col>
        <el-col :span='20'>
          <span> {{ dialog.row.cronExpression }}</span>
        </el-col>
      </el-row>
      <el-row class='item'>
        <el-col :span='4'>
          调用字符串：
        </el-col>
        <el-col :span='20'>
          <span> {{ dialog.row.invokeTarget }}</span>
        </el-col>
      </el-row>

      <el-row class='item'>
        <el-col :span='12'>
          <el-row>
            <el-col :span='8'>
              是否并发：
            </el-col>
            <el-col :span='16'>
              <span v-if="dialog.row.concurrent==='0'"> 允许 </span>
              <span v-else-if="dialog.row.concurrent==='1'"> 禁止 </span>
            </el-col>
          </el-row>
        </el-col>
        <el-col :span='12'>
          <el-row>
            <el-col :span='8'>
              执行策略：
            </el-col>
            <el-col :span='16'>
              <span v-if="dialog.row.misfirePolicy==='0'"> 默认 </span>
              <span v-else-if="dialog.row.misfirePolicy==='1'"> 立即执行 </span>
              <span v-else-if="dialog.row.misfirePolicy==='2'"> 执行一次 </span>
              <span v-else-if="dialog.row.misfirePolicy==='3'"> 放弃执行 </span>
            </el-col>
          </el-row>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span='4'>
          备注：
        </el-col>
        <el-col :span='20'>
          {{ dialog.row.remark }}
        </el-col>
      </el-row>
      <template #footer>
        <div class='dialog-footer'>
          <el-button @click='dialog.logVisible = false'>取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang='scss'>
.tableRow {
  .el-dialog__body {
    .item {
      margin-bottom: 18px;
    }
  }
}
</style>
