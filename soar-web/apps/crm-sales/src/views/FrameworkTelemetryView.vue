<template>
  <section class="panel">
    <div class="panel-head">
      <div>
        <p class="section-kicker">Frontend Telemetry Skeleton</p>
        <h2>前端观测事件</h2>
      </div>
      <button class="ghost-button" type="button" :disabled="loading" @click="loadTelemetry">
        {{ loading ? "刷新中..." : "刷新" }}
      </button>
    </div>

    <div class="summary-grid">
      <article class="summary-card">
        <span>事件总数</span>
        <strong>{{ total }}</strong>
        <p>来自后端 `SoarFrontendTelemetryCatalogFactory` 的统一分页查询结果。</p>
      </article>
      <article class="summary-card">
        <span>错误事件</span>
        <strong>{{ errorCount }}</strong>
        <p>当前列表中 `kind = error` 的事件数量，用于后续错误告警样板演示。</p>
      </article>
      <article class="summary-card">
        <span>事件类型</span>
        <strong>{{ query.kind || "ALL" }}</strong>
        <p>可直接复用 `keyword`、`kind`、`appName`、`sortBy`、`sortOrder`。</p>
      </article>
    </div>

    <form class="filters" @submit.prevent="applyFilters">
      <label>
        关键字
        <input
          v-model.trim="draft.keyword"
          type="text"
          placeholder="path / routeName / payload"
        />
      </label>
      <label>
        事件类型
        <select v-model="draft.kind">
          <option value="">全部</option>
          <option value="page_view">page_view</option>
          <option value="error">error</option>
          <option value="performance">performance</option>
        </select>
      </label>
      <label>
        应用名
        <input v-model.trim="draft.appName" type="text" placeholder="CRM Sales App" />
      </label>
      <label>
        排序字段
        <select v-model="draft.sortBy">
          <option value="timestamp">timestamp</option>
          <option value="kind">kind</option>
          <option value="appName">appName</option>
          <option value="path">path</option>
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
            <th>Kind</th>
            <th>App</th>
            <th>Path</th>
            <th>Route</th>
            <th>Payload</th>
            <th>Timestamp</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in items" :key="`${item.kind}-${item.timestamp}-${item.page.path}`">
            <td>{{ item.kind }}</td>
            <td>{{ item.appName }}</td>
            <td class="trace-cell">{{ item.page.path }}</td>
            <td>{{ item.page.routeName || "-" }}</td>
            <td>{{ formatPayload(item.payload) }}</td>
            <td>{{ formatOccurredAt(item.timestamp) }}</td>
          </tr>
          <tr v-if="!loading && items.length === 0">
            <td colspan="6" class="empty-row">当前条件下没有返回前端观测事件。</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup lang="ts">
import {computed, onMounted, reactive, ref} from "vue";
import {
    getFrameworkTelemetry,
    type FrameworkTelemetryQueryParams,
    type FrameworkTelemetryRecord,
} from "@soar/core/api/framework";

const props = defineProps<{
    frameworkBasePath: string;
}>();

const loading = ref(false);
const errorMessage = ref("");
const items = ref<FrameworkTelemetryRecord[]>([]);
const total = ref(0);
const query = reactive<FrameworkTelemetryQueryParams>({
    pageNum: 1,
    pageSize: 20,
    sortBy: "timestamp",
    sortOrder: "desc",
    keyword: "",
});

const draft = reactive({
    keyword: "",
    kind: "",
    appName: "",
    sortBy: "timestamp" as NonNullable<FrameworkTelemetryQueryParams["sortBy"]>,
});

const errorCount = computed(
    () => items.value.filter((item) => item.kind === "error").length,
);

async function loadTelemetry() {
    loading.value = true;
    errorMessage.value = "";
    try {
        const response = await getFrameworkTelemetry(props.frameworkBasePath, query);
        items.value = response.data.items;
        total.value = response.data.total;
    } catch (error) {
        errorMessage.value =
            error instanceof Error
                ? error.message
                : "前端观测事件加载失败，请检查后端示例应用或接口地址配置。";
        items.value = [];
        total.value = 0;
    } finally {
        loading.value = false;
    }
}

function applyFilters() {
    query.keyword = draft.keyword || undefined;
    query.kind = (draft.kind || undefined) as FrameworkTelemetryQueryParams["kind"];
    query.appName = draft.appName || undefined;
    query.sortBy = draft.sortBy;
    query.pageNum = 1;
    void loadTelemetry();
}

function resetFilters() {
    draft.keyword = "";
    draft.kind = "";
    draft.appName = "";
    draft.sortBy = "timestamp";
    applyFilters();
}

function formatPayload(payload: Record<string, unknown>) {
    return Object.entries(payload || {})
        .map(([key, value]) => `${key}=${String(value)}`)
        .join(", ");
}

function formatOccurredAt(value: string) {
    if (!value) {
        return "-";
    }
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? value : date.toLocaleString();
}

onMounted(() => {
    void loadTelemetry();
});
</script>
