<script setup lang="ts">

import {useRouter} from "vue-router";

const props = defineProps({
  isCollapse:{type:Boolean, default: false},
  height:{type:String,default: '50'},
  src: {type:String,default:'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'},
  size:{type:String, default: '90%'},
  title:{type:String, default: 'TEYU'}
})
const router = useRouter();
function goHome(){
    router.push('/');
}
</script>
<template>
  <el-header :height="height" class="logo" @click="goHome">
    <template v-if="isCollapse">
      <el-image :style="{'height':size }" v-if="src" :src="src">
        <template #error>
          <div class="image-slot">
            <i class="el-icon-picture-outline"/>
          </div>
        </template>
      </el-image>
      <h3 v-else :style="{'height':size,'line-height':size}"> {{ title }} </h3>
    </template>
    <template v-else>
      <el-image :style="{'height':size }" v-if="src" :src="src">
        <template #error>
          <div class="image-slot">
            <i class="el-icon-picture-outline"/>
          </div>
        </template>
      </el-image>
      <h3 v-if="!!title" :style="{'height':size,'line-height':size, 'margin-left': '5px'}"> {{ title }} </h3>
    </template>
  </el-header>
</template>
<style scoped lang="scss">

.logo {
  overflow: hidden;
  display: flex;
  //justify-content: center;
  align-items: center;
  cursor: pointer;
  margin-left: 0 !important;
  padding: 0!important;

  h3 {
    overflow: hidden;
    white-space: nowrap;
    margin: 0;
    padding: 0 0 0 10px;
    font-size: 20px;
    color: white;
  }
}
</style>

