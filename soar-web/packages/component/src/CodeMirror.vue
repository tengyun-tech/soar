<template>
  <code-mirror
    basic
    :dark="false"
    :lang="lang"
    :extensions="extensions"
  />
</template>

<script setup lang="ts">
import type { LanguageSupport } from '@codemirror/language';
import { css } from '@codemirror/lang-css';
import { oneDark } from '@codemirror/theme-one-dark'
import { defineAsyncComponent } from "vue";
const CodeMirror = defineAsyncComponent(()=>import('vue-codemirror6'));
const lang: LanguageSupport = css();
const extensions = [oneDark];
</script>
<style lang="scss" scoped>
:deep(.cm-editor) {
  border-radius: 3px;
  outline: none;
  border: 1px solid transparent;
  height: 100%;
  .cm-scroller {
    border-radius: 3px;
  }
}
.vue-codemirror{
  height: 100%;
  display: block;
}
</style>
