<template>
  <section class="panel">
    <div class="panel-head">
      <div>
        <p class="section-kicker">Observability Skeleton</p>
        <h2>HTTP 审计轨迹</h2>
      </div>
      <button class="ghost-button" type="button" :disabled="loading" @click="loadAudits">
        {{ loading ? "刷新中..." : "刷新" }}
      </button>
    </div>

    <div class="summary-grid">
      <article class="summary-card">
        <span>轨迹总数</span>
        <strong>{{ total }}</strong>
        <p>来自后端 `SoarAuditCatalogFactory` 的统一分页查询结果。</p>
      </article>
      <article class="summary-card">
        <span>慢请求阈值</span>
        <strong>{{ slowCount }}</strong>
        <p>当前列表中 `durationMs >= 100` 的请求数量，用于后续告警基线示例。</p>
      </article>
      <article class="summary-card">
        <span>筛选协议</span>
        <strong>{{ query.method || "ALL" }}</strong>
        <p>可直接复用 `keyword`、`method`、`status`、`sortBy`、`sortOrder`。</p>
      </article>
    </div>

    <form class="filters" @submit.prevent="applyFilters">
      <label>
        关键字
        <input v-model.trim="draft.keyword" type="text" placeholder="traceId / path / clientIp" />
      </label>
      <label>
        请求方法
        <select v-model="draft.method">
          <option value="">全部</option>
          <option value="GET">GET</option>
          <option value="POST">POST</option>
          <option value="PUT">PUT</option>
          <option value="PATCH">PATCH</option>
          <option value="DELETE">DELETE</option>
        </select>
      </label>
      <label>
        状态码
        <input v-model.number="draft.status" type="number" min="100" max="599" placeholder="200" />
      </label>
      <label>
        排序字段
        <select v-model="draft.sortBy">
          <option value="occurredAt">occurredAt</option>
          <option value="durationMs">durationMs</option>
          <option value="status">status</option>
          <option value="path">path</option>
          <option value="method">method</option>
        </select>
      </label>
      <div class="filter-actions">
        <button class="primary-button" type="submit">应用筛选</button>
        <button class="ghost-button" type="button" @click="resetFilters">重置</button>
      </div>
    </form>

    <p v-if="errorMessage" class="error-banner">{{ errorMessage }}</p>

    <div class="table-wrap">
      <table class="capability-table">
        <thead>
          <tr>
            <th>TraceId</th>
            <th>Method</th>
            <th>Path</th>
            <th>Status</th>
            <th>Duration</th>
            <th>Client IP</th>
            <th>Occurred At</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in items" :key="`${item.traceId}-${item.occurredAt}`">
            <td class="trace-cell">{{ item.traceId }}</td>
            <td>{{ item.method }}</td>
            <td>{{ item.path }}</td>
            <td>{{ item.status }}</td>
            <td>{{ item.durationMs }} ms</td>
            <td>{{ item.clientIp }}</td>
            <td>{{ formatOccurredAt(item.occurredAt) }}</td>
          </tr>
          <tr v-if="!loading && items.length === 0">
            <td colspan="7" class="empty-row">当前条件下没有返回审计轨迹。</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup lang="ts">
import {computed, onMounted, reactive, ref} from "vue";
import {
    getFrameworkAudits,
    type FrameworkAuditQueryParams,
    type FrameworkAuditRecord,
} from "@soar/core/api/framework";

const props = defineProps<{
    frameworkBasePath: string;
}>();

const loading = ref(false);
const errorMessage = ref("");
const items = ref<FrameworkAuditRecord[]>([]);
const total = ref(0);
const query = reactive<FrameworkAuditQueryParams>({
    pageNum: 1,
    pageSize: 20,
    sortBy: "occurredAt",
    sortOrder: "desc",
    keyword: "",
});

const draft = reactive({
    keyword: "",
    method: "",
    status: undefined as number | undefined,
    sortBy: "occurredAt" as NonNullable<FrameworkAuditQueryParams["sortBy"]>,
});

const slowCount = computed(
    () => items.value.filter((item) => item.durationMs >= 100).length,
);

async function loadAudits() {
    loading.value = true;
    errorMessage.value = "";
    try {
        const response = await getFrameworkAudits(props.frameworkBasePath, query);
        items.value = response.data.items;
        total.value = response.data.total;
    } catch (error) {
        errorMessage.value =
            error instanceof Error
                ? error.message
                : "审计轨迹加载失败，请检查后端示例应用或接口地址配置。";
        items.value = [];
        total.value = 0;
    } finally {
        loading.value = false;
    }
}

function applyFilters() {
    query.keyword = draft.keyword || undefined;
    query.method = (draft.method || undefined) as FrameworkAuditQueryParams["method"];
    query.status = draft.status || undefined;
    query.sortBy = draft.sortBy;
    query.pageNum = 1;
    void loadAudits();
}

function resetFilters() {
    draft.keyword = "";
    draft.method = "";
    draft.status = undefined;
    draft.sortBy = "occurredAt";
    applyFilters();
}

function formatOccurredAt(value: string) {
    if (!value) {
        return "-";
    }
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? value : date.toLocaleString();
}

onMounted(() => {
    void loadAudits();
});
</script>
