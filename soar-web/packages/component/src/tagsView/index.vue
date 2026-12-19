<script setup lang='ts'>
import ScrollPane from './ScrollPane.vue'
import {onMounted, provide, inject, ref, watch, nextTick, onBeforeUnmount} from 'vue'
import {storeToRefs} from 'pinia'
import {useAppStore, useNavStore, useUserStore} from '@soar/core/stores'
import {useRoute, useRouter} from 'vue-router'
import EventBus from '@soar/core/event/eventBus'
import EventName from '@soar/core/event/eventName'
import {resolve} from "@soar/shared/utils/path";

const emit = defineEmits(['onFavorite'])
const props = defineProps<{ indexMenu?: any }>()
let visible = ref(false)
let top = 0
let left = 0
let selectedTag: any = {}
let affixTags: Array<any> = []

provide('visible', visible)
provide('top', top)
provide('left', left)
provide('selectedTag', selectedTag)
provide('affixTags', affixTags)

const appStore = useAppStore()
const userStore = useUserStore()
const navStore = useNavStore()
const route = useRoute()
const router = useRouter()

const {visitedViews} = storeToRefs(appStore)
const {routers} = storeToRefs(userStore)

const scrollPane = ref(null)
const tags = ref(null)
const containerRef = ref(null)

const reload: Function | undefined = inject('reload')

watch(route, () => {
    addTags()
    moveToCurrentTag()
})

watch(visible, (value) => {
    if (value) {
        document.body.addEventListener('click', closeMenu, {passive: false})
    } else {
        document.body.removeEventListener('click', closeMenu)
    }
})

onMounted(() => {
    initTags()
    addTags()
    EventBus.on(EventName.CLOSE_TAG, param => {
        for (let i = 0; i < visitedViews.value.length; i++) {
            let tag = visitedViews.value[i]
            if (!!param) {
                if (tag.name == param) {
                    closeSelectedTag(tag)
                    break
                }
            } else {
                if (isActive(tag)) {
                    closeSelectedTag(tag)
                    break
                }
            }
        }
    })
})

onBeforeUnmount(() => {
    EventBus.off(EventName.CLOSE_TAG)
})


function isActive(_route: any) {
    return _route.path === route.path
}

function filterAffixTags(routes: any, basePath = '/') {
    let tags: any = []
    routes.forEach((route: any) => {
        if (route.meta && route.meta.affix && !route.meta.index) {
            const tagPath = resolve(basePath, route.path)
            tags.push({
                fullPath: tagPath,
                path: tagPath,
                name: route.name,
                meta: {...route.meta}
            })
        }
        if (route.children) {
            const subTags = filterAffixTags(route.children, route.path)
            if (subTags.length >= 1) {
                tags = [...tags, ...subTags]
            }
        }
    })
    return tags
}

function initTags() {
    if (props.indexMenu) {
        appStore.addVisitedView({
            fullPath: props.indexMenu.path,
            path: props.indexMenu.path,
            name: props.indexMenu.name,
            meta: {...props.indexMenu.meta}
        })
    }
    affixTags = filterAffixTags(routers.value)
    for (const tag of affixTags) {
        if (tag.name) {
            appStore.addVisitedView(tag)
        }
    }
}

function addTags() {
    const {name} = route
    if (name) {
        appStore.addView(route)
    }
}


function moveToCurrentTag() {
    nextTick(() => {
        if (!!tags.value) {
            const _tags: any = tags.value
            for (const tag of _tags) {
                if (tag.to.path === route.path) {
                    (scrollPane.value as any).moveToTarget(tag)
                    if (tag.to.fullPath !== route.fullPath) {
                        appStore.updateVisitedView(route)
                    }
                    break
                }
            }
        }
    })
}


function refreshSelectedTag(view: any) {
    appStore.delCachedView(view).then(() => {
        nextTick(() => {
            reload && reload()
        })
    })

}

function favoriteSelectedTag(view: any) {
    if (view.meta && view.meta.menuId) {
        emit("onFavorite", view);
    }
}

function closeSelectedTag(view: any) {
    appStore.delView(view).then((value: any) => {
        if (isActive(view)) {
            toLastView(value.visitedViews, view)
        }
    }).catch((e: any) => {
        console.error(e)
    })
}


function closeOthersTags() {
    router.push(selectedTag).catch(reason => console.log(reason))
    appStore.delOthersViews(selectedTag).then(() => {
        moveToCurrentTag()
    }).catch((e: any) => {
        console.error(e)
    })
}


function closeAllTags(view: any) {
    appStore.delAllViews().then((value: any) => {
        toLastView(value.visitedViews, view)
    }).catch((e: any) => {
        console.error(e)
    })
}


function toLastView(visitedViews: any, view: any) {
    const latestView = visitedViews.slice(-1)[0]
    if (latestView) {
        router.push(latestView).catch((e) => {
            console.error(e)
        })
    } else {
        if (view.name === 'Dashboard') {
            router.replace({path: '/redirect' + view.fullPath}).catch(reason => console.log(reason))
        } else {
            router.push('/').catch(reason => console.log(reason))
        }
    }
}


function openMenu(tag: any, e: any) {
    const menuMinWidth = 105
    let $el: any = containerRef.value
    if (!$el) {
        return
    }
    const offsetLeft = $el.getBoundingClientRect().left// container margin left
    const offsetWidth = $el.offsetWidth // container width
    const maxLeft = offsetWidth - menuMinWidth + offsetLeft // left boundary
    const _left = e.clientX + 15 // 15: margin right

    if (left > maxLeft) {
        left = maxLeft
    } else {
        left = _left
    }

    top = e.clientY + 10
    visible.value = true
    selectedTag = tag
}

function closeMenu() {
    visible.value = false
}
</script>
<template>
    <div id='tags-view-container' class='tags-view-container' ref='containerRef'>
        <scroll-pane ref='scrollPane' class='tags-view-wrapper'>
            <router-link
                v-for='tag in visitedViews'
                ref='tags'
                :key='tag.path'
                :to='{ path: tag.fullPath, query: tag.query }'
                v-slot='{navigate}'
                class='tags-view-item' :class="isActive(tag)?'active':''"
                @click.middle='closeSelectedTag(tag)'
                @contextmenu.prevent='openMenu(tag,$event)'
            >
                <span @click='navigate' role='link'>
                  <span>{{ tag.title }}</span>
                  <span v-if='!tag.meta.affix' class='el-icon-close' @click.prevent.stop='closeSelectedTag(tag)'/>
                </span>
            </router-link>
        </scroll-pane>
        <ul v-show='visible' :style="{left:left+'px',top:top+'px'}" class='contextmenu'>
            <li @click='refreshSelectedTag(selectedTag)'>刷新页面</li>
            <li @click='favoriteSelectedTag(selectedTag)'>收藏页面</li>
            <li v-if='!(selectedTag.meta&&selectedTag.meta.affix)' @click='closeSelectedTag(selectedTag)'>关闭当前</li>
            <li @click='closeOthersTags'>关闭其他</li>
            <li @click='closeAllTags(selectedTag)'>关闭所有</li>
        </ul>
    </div>
</template>
<style scoped lang='scss'>
.tags-view-container {
    height: 40px;
    width: 100%;
    background: #fff;
    border-bottom: 1px solid #d8dce5;
    box-shadow: 0 1px 3px 0 rgba(0, 0, 0, .12), 0 0 3px 0 rgba(0, 0, 0, .04);

    .tags-view-wrapper {
        .tags-view-item {
            display: inline-block;
            position: relative;
            cursor: pointer;
            height: 32px;
            line-height: 30px;
            border: 1px solid #d8dce5;
            color: #495060;
            background: #fff;
            padding: 0 8px;
            font-size: 12px;
            margin-left: 5px;
            margin-top: 4px;
            vertical-align: bottom;
            border-radius: 3px;

            &:first-of-type {
                margin-left: 15px;
            }

            &:last-of-type {
                margin-right: 15px;
            }

            &.active {
                background-color: #42b983;
                color: #fff;
                border-color: #42b983;

                &::before {
                    content: '';
                    background: #5bef4d;
                    display: inline-block;
                    width: 8px;
                    height: 8px;
                    border-radius: 50%;
                    position: relative;
                    margin-right: 2px;
                }
            }
        }
    }

    .contextmenu {
        margin: 0;
        background: #fff;
        z-index: 3000;
        position: absolute;
        list-style-type: none;
        padding: 5px 0;
        border-radius: 4px;
        font-size: 12px;
        font-weight: 400;
        color: #333;
        box-shadow: 2px 2px 3px 0 rgba(0, 0, 0, .3);

        li {
            margin: 0;
            padding: 7px 16px;
            cursor: pointer;

            &:hover {
                background: #eee;
            }
        }
    }
}
</style>

