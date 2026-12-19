<template>
  <i v-if="fontClass" :class="iconName" @click="click(iconName,$event)"></i>
  <svg v-else-if="svg" :class="svgClass" aria-hidden="true" @click="click(iconName,$event)">
    <use :xlink:href="iconName"></use>
  </svg>
  <div v-else-if="isIconExternal" :style="styleExternalIcon" :class="className" class="icon external-icon"
       @click="click(iconName,$event)"/>
</template>

<script setup lang="ts">

import { computed, toRefs } from "vue";
import {isExternal} from "@soar/shared/utils/path";
const name = "eIcon";
const props = defineProps({
  iconName: {
    type: String,
    required: true
  },
  className: {
    type: String,
    default: ''
  }
});
const {iconName, className} = toRefs(props);
const emit = defineEmits(['click']);

const fontClass = computed(()=>{
  return iconName?.value && iconName?.value.trim().length > 2 && (!isExternal(iconName?.value) && !iconName?.value.startsWith("#"));
});
const svg = computed(()=>{
  return iconName?.value && iconName?.value.trim().length > 2 && (!isExternal(iconName?.value) && iconName?.value.startsWith("#"));
});
const isIconExternal = computed(()=>{
  return isExternal(iconName?.value)
});
const svgClass = computed(()=>{
    if (className?.value) {
      return 'icon ' + className.value
    } else {
      return 'icon'
    }
  })
const styleExternalIcon = computed(()=>{
  return {
    'background-image': `url(${iconName?.value})`,
    'background-repeat': 'no-repeat',
    'background-size': '100% 100%',
    '-moz-background-size': '100% 100%'
  }
});

const click = (iconName: any, event: any)=>{
  if (event) event.preventDefault();
  emit('click', iconName)
}
</script>

<style scoped>
.icon {
  width: 1em;
  height: 1em;
  vertical-align: -0.15em;
  fill: currentColor;
  overflow: hidden;
}

.external-icon {
  display: inline-block;
}
</style>
