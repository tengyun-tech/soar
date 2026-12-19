<script setup lang="ts">
import {defineAsyncComponent, onMounted, reactive, ref} from "vue";
import {ChatRound, ChatSquare, View} from "@element-plus/icons-vue";
import {getHomeNews, getHomeNotices} from "@soar/core/api/home";

const NoticeView = defineAsyncComponent(()=>import("system/views/system/NoticeView"));
const NewsView = defineAsyncComponent(()=>import("system/views/system/NewsView"));

onMounted(() => {
    loadData();
});
const dataTable = ref(null);
const news: any = reactive([]);
const notices: any = reactive([]);
const noticeView: any = ref(null);
const newsView: any = ref(null);


function loadData() {
    getHomeNews(3).then((ret: any) => {
        let len = 0;
        if (ret.code == 0) {
            news.length = 0;
            news.push(...ret.data.rows);
            len = ret.data.rows.length;
        }
        for (let i = 0; i < 3 - len; i++) {
            news.push({id: "no" + i, blank: true});
        }
    });
    getHomeNotices(3).then((ret: any) => {
        let len = 0;
        if (ret.code == 0) {
            notices.length = 0;
            notices.push(...ret.data.rows);
            len = ret.data.rows.length;
        }
        for (let i = 0; i < 3 - len; i++) {
            notices.push({id: "no" + i, blank: true});
        }
    });
}

function viewNotice(item: any) {
    (noticeView.value as any).show(item);
}

function viewNews(item: any) {
    (newsView.value as any).show(item);
}

</script>

<template>
    <div class="home">
        <el-row :gutter="10">
            <el-col :span="6">

            </el-col>
            <el-col :span="6">

            </el-col>
            <el-col :span="6">

            </el-col>
            <el-col :span="6">

            </el-col>
        </el-row>
    </div>
    <div class="home">
        <el-row :gutter="20">
            <el-col :sm="24" :lg="12">
                <el-card v-for="i in 1" :key="i" class="box-cards">
                    <template #header>
                        <el-icon style="vertical-align: middle;font-size: 18px">
                            <ChatSquare/>
                        </el-icon>
                        <span style="font-size: 16px;margin-left: 10px">最新公告</span>
                        <el-link href="#/sys/system/notice" class="button">更多</el-link>
                    </template>
                    <div v-for="o in notices" :key="o.id" class="data-item item">
                        <div style="display: flex;">
                            <div style="width: 90%">
                                <el-link @click="()=>viewNotice(o)">{{ o.title }}</el-link>
                            </div>
                            <div style="width: 10%;text-align:right;">
                                <el-icon style="vertical-align: text-bottom;font-size: 14px">
                                    <View/>
                                </el-icon>&nbsp;{{ o.readCnt || 0 }}
                            </div>
                        </div>
                        <el-row>
                            <el-col :span="24" style="text-align: left;">
                <span v-if="!o.blank" class="text-tip">
                  <span class="name">{{ o.author || "管理员" }}</span> 发布于 {{ o.updatedAt || o.createdAt }}&nbsp;&nbsp;
                </span>
                            </el-col>
                        </el-row>
                    </div>
                </el-card>
            </el-col>
            <el-col :sm="24" :lg="12">
                <el-card v-for="i in 1" :key="i" class="box-cards">
                    <template #header>
                        <el-icon style="vertical-align: middle;font-size: 18px">
                            <ChatRound/>
                        </el-icon>
                        <span style="font-size: 16px;margin-left: 10px">最新新闻</span>
                        <el-link href="#/sys/system/news" class="button">更多</el-link>
                    </template>
                    <div v-for="o in news" :key="o.id" class="data-item item">
                        <div style="display: flex;">
                            <div style="width: 90%">
                                <el-link @click="()=>viewNews(o)">{{ o.title }}</el-link>
                            </div>
                            <div style="width: 10%;text-align:right;">
                                <el-icon style="vertical-align: text-bottom;font-size: 14px">
                                    <View/>
                                </el-icon>&nbsp;{{ o.viewCnt || 0 }}
                            </div>
                        </div>
                        <el-row>
                            <el-col :span="24" style="text-align: left">
                <span v-if="!o.blank" class="text-tip">
                  <span class="name">{{ o.author || "无名氏" }}</span> 发布于 {{ o.updatedAt || o.createdAt }}&nbsp;&nbsp;
                </span>
                            </el-col>
                        </el-row>
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
    <NoticeView ref="noticeView"/>
    <NewsView ref="newsView"/>
</template>
<style scoped lang="scss">
.home {
    padding: 10px;

    .col-item {
        margin-bottom: 20px;
    }

    font-family: "open sans", "Helvetica Neue", Helvetica, Arial, sans-serif;
    font-size: 13px;
    color: #676a6c;
    overflow-x: hidden;

    ul {
        list-style-type: none;
    }


    h4 {
        margin-top: 10px;
    }


    h2 {
        margin-top: 0;
        font-size: 26px;
        font-weight: 100;
    }

    p {
        margin-top: 10px;

        b {
            font-weight: 700;
        }
    }

    .update-log {
        ol {
            display: block;
            list-style-type: decimal;
            margin-block-start: 1em;
            margin-block-end: 1em;
            margin-inline-start: 0;
            margin-inline-end: 0;
            padding-inline-start: 40px;
        }
    }

    /* 横线 */
    .line {
        float: right;
        width: 100%;
        height: 1px;
        margin-top: 0.8em;
        margin-bottom: 0.8em;
        background: #d9d9d9;
        position: relative;
        text-align: center;
    }
}

.box-cards {
    .item {
        color: #606266;
        font-size: 14px;
        padding: 10px 10px;

        .floatLeft {
            float: left;

            .fa {
                margin-right: 5px;
                width: 15px;
                height: 15px;
            }
        }

        .floatRight {
            float: right;
        }
    }
}
</style>
