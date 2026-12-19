<script setup lang="ts">
defineProps({
  copyrightCompany:{type:String, default: ''},
  copyrightYear:{type:String, default: ''}
})
</script>
<template>
  <div class="footer">
    <div v-if="copyrightCompany || copyrightYear" class="pull-right">
      © {{ copyrightYear }} {{ copyrightCompany }} Copyright
    </div>
  </div>
</template>
<style scoped lang="scss">
.pull-right {
  float: right !important;
  padding-right: 20px;
}

.footer {
  width: 100%;
  height: 38px;
  color: #333;
  line-height: 38px;
  font-size: 13px;
  background: none repeat scroll 0 0 white;
  border-top: 1px solid #e7eaec;
  overflow: hidden;
}
</style>
