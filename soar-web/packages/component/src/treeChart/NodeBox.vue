<template>
    <div :class="nodeObj.isRoot?'nodeBox node-root':'nodeBox'">
        <div class="labelName"
             :draggable="!nodeObj.isRoot"
             @dragstart="dragstart($event,nodeObj,broNodeArr)"
             @dragover="dragover($event)"
             @drop="drop($event,nodeObj)"
             @dragend="dragend($event,nodeObj,broNodeArr)"
             @click="handleClick(nodeObj, broNodeArr)"

        >
            {{ nodeObj.name }}
        </div>
        <div class="childBox" v-if="nodeObj.children.length !== 0">
            <node-box
                v-for="item in nodeObj.children"
                :key="item.index"
                :nodeObj="item"
                :broNodeArr="nodeObj.children"
                @choose="handleClick"

            ></node-box>
        </div>
    </div>
</template>

<script setup lang="ts">
import nodeState from "./NodeState";

const props = defineProps<{ nodeObj?: any, broNodeArr?: any[] }>();
const emit = defineEmits(["choose"]);

function handleClick(nodeObj: any, broNodeArr: any) {
    emit('choose', nodeObj, broNodeArr);
}

function dragstart(e: any, nodeObj: any, broNodeArr: any) {
    nodeState.dragNode = nodeObj; //保存拖曳点位信息
    let transData = JSON.stringify(nodeObj)
    e.dataTransfer.setData("node", transData)//要传的数据
    //寻找数组中的索引
    nodeState.dragNodeIndex = broNodeArr.findIndex((item: any) => JSON.stringify(item) === transData);//保存index
}

function dragover(e: any) {
    e.preventDefault()
}

function drop(e: any, nodeObj: any) {
    console.log('🐉drop到的点位', nodeObj.name);
    let getData = JSON.parse(e.dataTransfer.getData("node"))//获取drag的数据

    let fatherDragToSon = ifFatherDragToSon(nodeState.dragNode, nodeObj)//判断是否父到子
    nodeState.fatherToSonState = fatherDragToSon;//保存父到子的判断信息，给dragend使用
    if (fatherDragToSon) return//如果是父到子则取消

    let dragToSelf = nodeState.dragNode === nodeObj//判断是否自移动
    nodeState.moveToSelfState = dragToSelf;//保存自移动状态信息，给dragend使用
    if (dragToSelf) return//自移动，取消

    nodeObj.children.push(getData)//正常操作，在数组添加信息，突然发现参数也可以用nodeState.dragNode
}

function dragend(e: any, nodeObj: any, broNodeArr: any) {
    // 通过nodeState获取拖曳数组的index'
    console.log(e.dataTransfer.dropEffect, 'dragend拖放dropEffect操作效果');
    let dropEffect = e.dataTransfer.dropEffect
    if (dropEffect == "copy") {
        if (nodeState.fatherToSonState) {
            console.log('移动到子节点了,啥也不做');
            return
        }
        if (nodeState.moveToSelfState) {
            console.log("移动到自身了，啥也不做");
            return
        }
        let index = nodeState.dragNodeIndex
        console.log(index, '🐉dragend拿到了index');
        broNodeArr.splice(index, 1)
    }

}

function ifFatherDragToSon(dragObj: any, dropObj: any) {//判断是否父节点移动到了子节点
    if (dragObj.children.length === 0) return false;
    let newArr: any[] = [];

    function getAllName(dragObj: any) {
        newArr.push(...dragObj.children);
        if (dragObj.children.length === 0) {
            return;
        } else {
            for (let i = 0; i < dragObj.children.length; i++) {
                getAllName(dragObj.children[i]);
            }
        }
    }

    getAllName(dragObj);
    return newArr.includes(dropObj);
}
</script>

<style lang="scss">
.nodeBox {
    display: flex;
    flex-direction: column;
    justify-content: flex-start;
    align-items: center;
    position: relative;

    &::before,
    &::after {
        content: '';
        border-right: 1px solid #ddd;
        height: 20px;
        width: 50%;
        position: absolute;
        top: 0;
        left: 0;
    }

    &:not(:first-child):before {
        border-top: 1px solid #ddd;
    }

    &:not(:last-child):after {
        left: 50%;
        border-right: none;
        border-top: 1px solid #ddd;
    }

    .labelName {
        min-width: 120px;
        height: 40px;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        border-radius: 4px;
        color: white;
        background-color: #2196F3;
        margin: 20px 20px 0 20px;
        font-weight: 500;
        user-select: none;
        position: relative;
        padding: 0 15px;

    }

    .childBox {
        display: flex;
        position: relative;
        padding: 20px;
        font-size: 12px;

        &::after {
            content: '';
            position: absolute;
            border-left: 1px solid #ddd;
            width: 1px;
            height: 20px;
            left: calc(50% - 1px);
            top: 0;

        }
    }
}

.node-root {
    -webkit-font-smoothing: antialiased;
    -moz-osx-font-smoothing: grayscale;
    font-size: 16px;
    color: #fff;
    box-sizing: border-box;

}

.node-root:before,
.node-root:after {
    content: none;
}
</style>
