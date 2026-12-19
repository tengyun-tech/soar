<script setup lang='ts'>
import { ref } from 'vue'

defineProps({
  src: { type: String, default: '' }
})
const myIframe = ref(null)

const changeFrameHeight = function() {
  try {
    if (myIframe.value) {
      //@ts-ignore
      if (myIframe.value.contentDocument && myIframe.value.contentDocument.body) {
        //@ts-ignore
        myIframe.value.height = myIframe.value.contentDocument.body.clientHeight
      }
    }
  } catch (e) {
    console.error('调整高度失败', e)
  }
}
const iframeLoad = function(){
  setTimeout(()=>{
    changeFrameHeight();
  }, 1000);
}
</script>

<template>
  <iframe :src='src' ref='myIframe' @load='iframeLoad' frameborder='no' width='100%' style='min-height: calc(100vh - 130px)' scrolling='yes'
          allowtransparency='true' allowfullscreen='true' />
</template>


<style scoped lang='scss'>

</style>

