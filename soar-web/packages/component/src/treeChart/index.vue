<template>
  <NodeBox :nodeObj="data" @choose="handleChoose"></NodeBox>
</template>

<script setup lang="ts">
import NodeBox from "./NodeBox.vue";
const emit = defineEmits(["choose"]);
interface NodeItem {
  name: string,
  children: NodeItem[],
  isRoot?: boolean,
  click:string
}

const props = defineProps<{
  data: NodeItem;
}>();

const { data } = props;
data.isRoot = true;

function handleChoose(nodeObj: any, broNodeArr: any){
  emit('choose', nodeObj, broNodeArr);
}
</script>

<style></style>
