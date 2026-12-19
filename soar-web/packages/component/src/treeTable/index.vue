<script setup lang='ts'>
import { storeToRefs } from 'pinia'
import { useAppStore } from '@soar/core/stores/index'
import ExpandDom from '@soar/component/common/ExpandDom';
import { ref } from 'vue'
import type { DataTableColumnType } from '@soar/component/dataTable/DataTableType'

const emit = defineEmits(['handleSelectionChange'])
const { columns, data, operates } = defineProps<{
  columns: DataTableColumnType[], // 这是相应的字段展示
  data: any[], //这是数据源
  operates: any//width:按钮列宽，fixed：是否固定（left,right）,按钮集合 === label: 文本，type :类型（primary / success / warning / danger / info / text），show：是否显示，icon：按钮图标，plain：是否朴素按钮，disabled：是否禁用，method：回调方法
}>()
const appStore = useAppStore()
const { device } = storeToRefs(appStore)

const multipleSelection = ref([])// 多行选中
// 多行选中
const handleSelectionChange = function(val: any) {
  multipleSelection.value = val
  emit('handleSelectionChange', val)
}
</script>
<template>
  <el-table
    :data='data'
    style='width: 100%'
    @selection-change='handleSelectionChange'
    id='zTreeTable'
    ref='zTreeTable'
    row-key='id'
    class='tree-table'
  >
    <el-table-column type='selection' width='40'>
    </el-table-column>
    <template v-for='(column, index) in columns'>
      <el-table-column v-if="column.show!==false&&column.type!=='checkbox'"
                       :prop='column.prop'
                       :label='column.label'
                       :align='column.align'
                       :width='column.width'
                       :border=true
                       :show-overflow-tooltip='column.showOverflowTooltip'
                       :key='column.prop'>
        <template #default='scope'>
          <template v-if='!column.render'>
            <template v-if='column.formatter'>
              <span v-html='column.formatter(scope.row, column)' />
            </template>
            <template v-else>
              <span>{{ scope.row[column.prop] }}</span>
            </template>
          </template>
          <template v-else>
            <expand-dom :column='column' :row='scope.row' :render='column.render' :index='index' />
          </template>
        </template>
      </el-table-column>
    </template>
    <el-table-column :label="operates.title===undefined?'操作':operates.title" align='center'
                     :width="(operates.width===undefined||operates.width==='auto')?operates.list.length*100:operates.width"
                     :fixed="(device==='desktop')&&(operates.fixed===undefined?'right':operates.fixed)"
                     v-if='(operates.list.length > 0)'
    >
      <template #default='scope'>
        <div>
          <template v-for='(btn, key) in operates.list' :key='key'>
            <template v-if='!btn.show || btn.show(scope.$index,scope.row)'>
              <el-button v-if='btn.owner' :type='btn.type' size='small' :icon='btn.icon'
                         v-permission='btn.permission'
                         v-owner='btn.owner(scope.$index,scope.row)'
                         :disabled='btn.disabled(scope.$index,scope.row)'
                         :plain='btn.plain' @click.prevent='btn.method(key,scope.row)'>{{
                  btn.label
                }}
              </el-button>
              <el-button v-else :type='btn.type' size='small' :icon='btn.icon'
                         v-permission='btn.permission'
                         :disabled='btn.disabled(scope.$index,scope.row)'
                         :plain='btn.plain' @click.prevent='btn.method(key,scope.row)'>{{
                  btn.label
                }}
              </el-button>
            </template>
          </template>
        </div>
      </template>
    </el-table-column>
  </el-table>
</template>
<style scoped>

</style>
