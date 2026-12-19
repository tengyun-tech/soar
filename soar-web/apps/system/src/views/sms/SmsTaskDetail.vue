<template>
  <div class="sms-task-detail">
    <el-page-header @back="goBack">
      <el-tabs v-model="activeTab" type="border-card">
        <el-tab-pane label="任务信息" name="first">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="任务名称">{{smsTask.taskName}}</el-descriptions-item>
            <el-descriptions-item label="任务状态">{{smsTask.status == '1' ? '执行成功' : '待执行' }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{smsTask.createdAt}}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
        <el-tab-pane label="模板信息" name="second">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="短信模板">{{smsTemplate.templateName}}</el-descriptions-item>
            <el-descriptions-item label="模板编号">{{smsTemplate.templateSn}}</el-descriptions-item>
            <el-descriptions-item label="模板内容">{{smsTemplate.content}}</el-descriptions-item>
            <el-descriptions-item label="模板描述">{{smsTemplate.description}}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
        <el-tab-pane label="发送记录" name="third">
          <el-table :data="smsRecord" stripe style="width: 100%">
            <el-table-column prop="recipientPhone" label="接收手机号码" width="120" align="center">
              <template #default="scope">
                {{ maskPhoneNumber(scope.row.recipientPhone || "") }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="发送状态" width="120" align="center">
              <template #default="scope">
                <el-tag type="success" v-if="scope.row.status == '10'">发送成功</el-tag>
                <el-tag type="warning"  v-if="scope.row.status == '00'">发送中</el-tag>
                <el-tag type="danger" v-if="scope.row.status == '-1'" >发送失败</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="发送时间" width="160" align="center"/>
            <el-table-column prop="content" label="短信内容"/>
          </el-table>
          <el-pagination
            background
            layout="prev, pager, next"
            :default-page-size="20"
            :total="recordCount"
            style="margin-top: 16px;"
            @change="pageChange"
          >
          </el-pagination>
        </el-tab-pane>
      </el-tabs>
    </el-page-header>
  </div>
</template>
<script setup lang="ts">
  import { ref, reactive, onMounted, onBeforeUnmount} from 'vue';
  import { useRoute, useRouter } from 'vue-router';
  import { getSmsTaskDetail, getSmsTemplateDetail, getSmsRecordsList, type SmsRecordItem, type SmsRecordsQueryParams, type SmsTaskRecord, type SmsTemplateRecord } from '@soar/system-api/system/sms';
  import { maskPhoneNumber } from '@soar/shared/utils/mask';
  import { getPagedItems, getPagedTotal } from '@soar/shared/utils/page';
  import type { ApiResult, FlexiblePageResult } from '@soar/shared/protocols';

  const route = useRoute();
  const router = useRouter();

  const activeTab = ref('first')

  const smsTask = ref<SmsTaskRecord>({});
  const smsTemplate = ref<SmsTemplateRecord>({});
  const smsRecord = ref<SmsRecordItem[]>([]);

  const recordCount = ref(0);
  const params = reactive<SmsRecordsQueryParams>({
    pageNum: 1,
    pageSize: 20,
    templateId: ''
  })

  const goBack = () => {
    router.go(-1)
  }

  const pageChange = (currentPage: number, pageSize: number) => {
    params.pageNum = currentPage;
    params.pageSize = pageSize;
    loadRecordsList();
  }

  const loadTemplate = () => {
    getSmsTemplateDetail(params.templateId || "").then((response: ApiResult<SmsTemplateRecord>) => {
      smsTemplate.value = response.data;
    })
  }

  const loadRecordsList = () => {
    getSmsRecordsList(params).then((response: ApiResult<FlexiblePageResult<SmsRecordItem>>) => {
      recordCount.value = getPagedTotal(response.data);
      smsRecord.value = getPagedItems(response.data);
    })
  }

  onMounted(() => {
    const taskId = route.params.id;
    if (taskId) {
      getSmsTaskDetail(taskId).then((response: ApiResult<SmsTaskRecord>) => {
        smsTask.value = response.data;
        params.templateId = smsTask.value.templateId || '';
        loadTemplate();
        loadRecordsList();
      })
    }
  })

  onBeforeUnmount(() => {
    smsTask.value = {};
    smsTemplate.value = {};
    smsRecord.value = [];
  })
</script>
<style scoped lang="scss">
  .sms-task-detail {
    padding: 16px;
  }
</style>
