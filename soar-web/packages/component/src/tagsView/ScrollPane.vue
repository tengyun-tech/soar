<script setup lang="ts">
import { onMounted, provide, ref } from "vue";

const tagAndTagSpacing = 4;
const left = 0;
provide("tagAndTagSpacing", tagAndTagSpacing);
provide("left", left);

const scrollContainer = ref(null);

const scrollWrapper = function(): any {
  //@ts-ignore
  return scrollContainer.value?.wrapRef;
};

const myHandleScroll = function(e: any) {
  const eventDelta = e.wheelDelta || -e.deltaY * 40;
  const wrap = scrollWrapper();
  const val = eventDelta / 4;
  wrap.scrollLeft += eventDelta;
  e.preventDefault();
};


const moveToTarget = function(currentTag: any, tagList: any) {
  const $container: any = scrollContainer.value;
  const $containerWidth = $container!.offsetWidth;
  const $scrollWrapper: any = scrollWrapper();
  if (!tagList) return;
  let firstTag = null;
  let lastTag = null;

  // find first tag and last tag
  if (tagList.length > 0) {
    firstTag = tagList[0];
    lastTag = tagList[tagList.length - 1];
  }

  if (firstTag === currentTag) {
    $scrollWrapper.scrollLeft = 0;
  } else if (lastTag === currentTag) {
    $scrollWrapper.scrollLeft = $scrollWrapper.scrollWidth - $containerWidth;
  } else {
    // find preTag and nextTag
    const currentIndex = tagList.findIndex((item: any) => item === currentTag);
    const prevTag = tagList[currentIndex - 1];
    const nextTag = tagList[currentIndex + 1];

    // the tag's offsetLeft after of nextTag
    const afterNextTagOffsetLeft = nextTag.$el.offsetLeft + nextTag.$el.offsetWidth + tagAndTagSpacing;

    // the tag's offsetLeft before of prevTag
    const beforePrevTagOffsetLeft = prevTag.$el.offsetLeft - tagAndTagSpacing;

    if (afterNextTagOffsetLeft > $scrollWrapper.scrollLeft + $containerWidth) {
      $scrollWrapper.scrollLeft = afterNextTagOffsetLeft - $containerWidth;
    } else if (beforePrevTagOffsetLeft < $scrollWrapper.scrollLeft) {
      $scrollWrapper.scrollLeft = beforePrevTagOffsetLeft;
    }
  }
};

onMounted(() => {
  scrollWrapper();
});

defineExpose({moveToTarget});
</script>
<template>
  <el-scrollbar ref="scrollContainer" :vertical="false" class="scroll-container"
                @wheel.passive="myHandleScroll">
    <slot />
  </el-scrollbar>
</template>
<style scoped lang="scss">
.scroll-container {
  white-space: nowrap;
  position: relative;
  overflow: hidden;
  width: 100%;

  .el-scrollbar__bar {
    bottom: 0;
  }

  .el-scrollbar__wrap {
    height: 49px;
  }

}
</style>

