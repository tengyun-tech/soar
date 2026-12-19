<template>
  <section class="panel">
    <div class="panel-head">
      <div>
        <p class="section-kicker">Unified Page Protocol</p>
        <h2>框架能力清单</h2>
      </div>
      <button class="ghost-button" type="button" :disabled="loading" @click="loadCapabilities">
        {{ loading ? "刷新中..." : "刷新" }}
      </button>
    </div>

    <div class="summary-grid">
      <article class="summary-card">
        <span>分页查询</span>
        <strong>{{ query.pageNum }}/{{ query.pageSize }}</strong>
        <p>前端通过 `PageQuery`，后端通过 `SoarPageQuery` 对齐字段。</p>
      </article>
      <article class="summary-card">
        <span>Starter 数量</span>
        <strong>{{ starterCount }}</strong>
        <p>通过统一 `capabilities` 端点拉取，避免每个 app 重写描述接口。</p>
      </article>
      <article class="summary-card">
        <span>Module 数量</span>
        <strong>{{ moduleCount }}</strong>
        <p>可按 `keyword`、`sortBy`、`sortOrder` 复用统一列表查询协议。</p>
      </article>
    </div>

    <form class="filters" @submit.prevent="applyFilters">
      <label>
        关键字
        <input v-model.trim="draft.keyword" type="text" placeholder="例如 web / system" />
      </label>
      <label>
        类型
        <select v-model="draft.type">
          <option value="all">全部</option>
          <option value="starter">starter</option>
          <option value="module">module</option>
        </select>
      </label>
      <label>
        排序字段
        <select v-model="draft.sortBy">
          <option value="name">name</option>
          <option value="kind">kind</option>
          <option value="id">id</option>
        </select>
      </label>
      <label>
        排序方向
        <select v-model="draft.sortOrder">
          <option value="asc">asc</option>
          <option value="desc">desc</option>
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
            <th>ID</th>
            <th>名称</th>
            <th>类型</th>
            <th>来源</th>
            <th>说明</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in items" :key="item.id">
            <td>{{ item.id }}</td>
            <td>{{ item.name }}</td>
            <td>
              <span class="kind-pill" :data-kind="item.kind">{{ item.kind }}</span>
            </td>
            <td>{{ item.source }}</td>
            <td>{{ item.description || "暂未补充描述" }}</td>
          </tr>
          <tr v-if="!loading && items.length === 0">
            <td colspan="5" class="empty-row">当前条件下没有返回能力项。</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup lang="ts">
import {computed, onMounted, reactive, ref} from "vue";
import {
    getFrameworkCapabilities,
    type FrameworkCapabilityQueryParams,
    type FrameworkCapabilityRecord,
} from "@soar/core/api/framework";

const props = defineProps<{
    frameworkBasePath: string;
}>();

const loading = ref(false);
const errorMessage = ref("");
const items = ref<FrameworkCapabilityRecord[]>([]);
const query = reactive<FrameworkCapabilityQueryParams>({
    pageNum: 1,
    pageSize: 20,
    type: "all",
    sortBy: "name",
    sortOrder: "asc",
    keyword: "",
});

const draft = reactive({
    keyword: "",
    type: "all" as NonNullable<FrameworkCapabilityQueryParams["type"]>,
    sortBy: "name" as NonNullable<FrameworkCapabilityQueryParams["sortBy"]>,
    sortOrder: "asc" as NonNullable<FrameworkCapabilityQueryParams["sortOrder"]>,
});

const starterCount = computed(
    () => items.value.filter((item) => item.kind === "starter").length,
);
const moduleCount = computed(
    () => items.value.filter((item) => item.kind === "module").length,
);

async function loadCapabilities() {
    loading.value = true;
    errorMessage.value = "";
    try {
        const response = await getFrameworkCapabilities(props.frameworkBasePath, query);
        items.value = response.data.items;
    } catch (error) {
        errorMessage.value =
            error instanceof Error
                ? error.message
                : "能力清单加载失败，请检查后端示例应用或接口地址配置。";
        items.value = [];
    } finally {
        loading.value = false;
    }
}

function applyFilters() {
    query.keyword = draft.keyword || undefined;
    query.type = draft.type;
    query.sortBy = draft.sortBy;
    query.sortOrder = draft.sortOrder;
    query.pageNum = 1;
    void loadCapabilities();
}

function resetFilters() {
    draft.keyword = "";
    draft.type = "all";
    draft.sortBy = "name";
    draft.sortOrder = "asc";
    applyFilters();
}

onMounted(() => {
    void loadCapabilities();
});
</script>
