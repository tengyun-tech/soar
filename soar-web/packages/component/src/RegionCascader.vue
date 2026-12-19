<template>
    <el-cascader
        class="area-cascader"
        v-model="cascaderValue"
        :options="areaOptions"
        :props="areaProps"
        :placeholder="placeholder"
        :clearable="clearable"
        :filterable="filterable"
        :loading="loadingRoot"
        :style="{width: props.width}"
        @change="handleChange"
        ref="cascaderRef"
    />
</template>

<script setup lang="ts">
import { nextTick, onMounted, ref, watch } from "vue";

type AreaNode = {
    id: string | number;
    name: string;
    label?: string;
    parentId?: string | number | null;
    children?: AreaNode[];
    leaf?: boolean;
};

const props = withDefaults(defineProps<{
    modelValue?: string[];
    fetchAreaList: (params?: any) => Promise<any>;
    placeholder?: string;
    clearable?: boolean;
    filterable?: boolean;
    rootParentId?: string | number;
    width?: string;
}>(), {
    modelValue: () => [],
    placeholder: "请选择省/市/县/乡镇/村",
    clearable: true,
    filterable: true,
    rootParentId: 0,
    width: "100%"
});

const emit = defineEmits<{
    (e: "update:modelValue", val: string[]): void;
    (e: "change", payload: { labels: string[]; values: (string | number)[]; nodes: AreaNode[] }): void;
}>();

const cascaderRef = ref();
const areaOptions = ref<AreaNode[]>([]);
const cascaderValue = ref<(string | number)[]>([]);
const pendingNames = ref<string[]>([...props.modelValue]);
const loadingRoot = ref(false);

const areaProps = {
    value: "id",
    label: "name",
    children: "children",
    emitPath: true,
    lazy: true,
    lazyLoad: loadChildren
};

watch(() => props.modelValue, (val) => {
    pendingNames.value = [...(val || [])];
    syncCascaderFromNames();
});

onMounted(() => {
    loadRoot();
});

function loadRoot() {
    loadingRoot.value = true;
    loadChildren({ level: 0, value: props.rootParentId } as any, (nodes: any[]) => {
        areaOptions.value = nodes;
        loadingRoot.value = false;
        syncCascaderFromNames();
    });
}

function handleChange(value: any[]) {
    const node = cascaderRef.value?.getCheckedNodes?.()?.[0];
    const labels = node?.pathLabels ?? [];
    const nodes = node ? node.path ?? [] : [];
    emit("update:modelValue", labels);
    emit("change", { labels, values: value, nodes });
}

function mapList(list: any[]): AreaNode[] {
    return (Array.isArray(list) ? list : []).map((item: any) => ({
        id: item.id ?? item.code ?? item.value,
        name: item.name ?? item.label ?? "",
        label: item.name ?? item.label ?? "",
        parentId: item.parentId ?? item.pid ?? item.parent_id ?? null,
        leaf: item.leaf ?? item.isLeaf ?? (Array.isArray(item.children) && item.children.length === 0) ?? false
    })).filter((i: AreaNode) => i.name);
}

function loadChildren(node: any, resolve: (nodes: AreaNode[]) => void) {
    if (node?.data?.leaf) {
        resolve([]);
        return;
    }
    if (!props.fetchAreaList) {
        resolve([]);
        return;
    }
    const parentId = node.level === 0 ? props.rootParentId : node.value;
    props.fetchAreaList({ parentId, loading: false }).then((response: any) => {
        const list = response?.data?.rows || response?.rows || response?.data || [];
        const nodes = mapList(list).map((item) => ({
            ...item,
            leaf: item.leaf ?? false
        }));
        if (!nodes.length && node?.data) {
            node.data.leaf = true;
            node.leaf = true;
        }
        resolve(nodes);
        if (!nodes.length && node?.level > 0) {
            selectEmptyLeafNode(node);
        }
    }).catch((e: any) => {
        console.error("加载地区数据失败", e);
        resolve([]);
    });
}

function syncCascaderFromNames() {
    if (!pendingNames.value.length) return;
    // Sequentially load each level based on name match
    let chain = Promise.resolve({ parentId: props.rootParentId, nodes: areaOptions.value } as any);
    const idPath: (string | number)[] = [];

    pendingNames.value.forEach((name) => {
        chain = chain.then(async ({ parentId, nodes }: any) => {
            let currentNodes = nodes;
            if (!currentNodes || !currentNodes.length) {
                const resp = await props.fetchAreaList({ parentId });
                const list = resp?.data?.rows || resp?.rows || resp?.data || [];
                currentNodes = mapList(list);
                if (parentId === props.rootParentId) {
                    areaOptions.value = currentNodes;
                }
            }
            const matched = currentNodes.find((n: any) => n.name === name || n.label === name);
            if (!matched) throw new Error("no-match");
            idPath.push(matched.id);
            return { parentId: matched.id, nodes: null };
        });
    });

    chain.then(() => {
        cascaderValue.value = [...idPath];
    }).catch(() => {
        cascaderValue.value = [];
    });
}

function selectEmptyLeafNode(node: any) {
    nextTick(() => {
        const pathNodes = node.pathNodes || [];
        const values = nonEmpty(node.pathValues, pathNodes.map((item: any) => item.value), [node.value]);
        const labels = nonEmpty(node.pathLabels, pathNodes.map((item: any) => item.label), [node.label || node.text || node.data?.name])
            .filter(Boolean)
            .map(String);
        const nodes = nonEmpty(node.path, pathNodes.map((item: any) => item.data || item), [node.data]).filter(Boolean);
        cascaderValue.value = [...values];
        emit("update:modelValue", labels);
        emit("change", {labels, values, nodes});
        cascaderRef.value?.togglePopperVisible?.(false);
    });
}

function nonEmpty<T>(...values: T[][]) {
    return values.find((item) => Array.isArray(item) && item.length) || [];
}

</script>

<style scoped lang="scss">

</style>
