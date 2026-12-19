<script setup lang="ts">
import { forceLogout, getOnlineList, type OnlineQueryParams, type OnlineUserRecord } from "@soar/system-api/monitor/online";
import { reactive, ref } from "vue";
import { Delete, Refresh, Search, MagicStick } from "@element-plus/icons-vue";
import { sendMsgToUser } from "@soar/core/api/user";
import toast from "@soar/core/common/toast";
import {getPagedItems, getPagedTotal} from "@soar/shared/utils/page";
import type {ApiResult, FlexiblePageResult} from "@soar/shared/protocols";
import type {FormInstance} from "element-plus";

type RequestError = {
    done?: boolean;
};

type PaginationState = {
    total: number;
    pageNum: number;
    pageSize: number;
    pageArray: number[];
};

const queryForm = ref<FormInstance | null>(null);
// 表格数据
const data = ref<OnlineUserRecord[]>([]);
// 查询参数
const queryParams = reactive<OnlineQueryParams>({
    ipaddr: undefined,
    userName: undefined,
});
// 分页参数
const page = reactive<PaginationState>({
    // 总条数
    total: 0,
    pageNum: 1,
    pageSize: 10,
    pageArray: [10, 20, 50, 100],
});

const dialog = reactive<{
    msgVisible: boolean;
    title: string;
    message: string;
    data: OnlineUserRecord | null;
}>({
    msgVisible: false,
    title: "发送消息",
    message: "",
    data: null,
});

// 切换每页显示的数量
function handleSizeChange(size: number): void {
    page.pageNum = 1;
    page.pageSize = size;
}

// 切换页码
function handleIndexChange(pageNum: number): void {
    page.pageNum = pageNum;
}

function handleMsg(row: OnlineUserRecord): void {
    dialog.data = row;
    dialog.msgVisible = true;
}

function handleSend(): void {
    dialog.msgVisible = false;
    if (dialog.data?.userId) {
        sendMsgToUser(dialog.data.userId, dialog.message);
    }
}

function getData(): void {
    getOnlineList(queryParams)
        .then((response: ApiResult<FlexiblePageResult<OnlineUserRecord>>) => {
            data.value = getPagedItems(response.data);
            page.total = getPagedTotal(response.data);
        })
        .catch((e: RequestError) => {
            console.error(e);
        });
}

/** 搜索按钮操作 */
function onSearch(): void {
    page.pageNum = 1;
    getData();
}

/** 重置按钮操作 */
function onRefreshSelectForm(): void {
    queryForm.value?.resetFields();
    onSearch();
}

/** 强退按钮操作 */
function handleForceLogout(row: OnlineUserRecord): void {
    toast.confirm(
            '是否确认强退名称为"' + row.loginName + '"的数据项?',
            "警告",
            {
                confirmButtonText: "确定",
                cancelButtonText: "取消",
                type: "warning",
            }
        )
        .then(function () {
            return forceLogout(row.sessionId);
        })
        .then((response: ApiResult<null>) => {
            getData();
            toast.success(response.msg || "强退成功");
        })
        .catch((e: RequestError | "cancel") => {
            if (e !== "cancel") {
                console.error(e);
                if (!e.done) toast.error("强退失败");
            }
        });
}

getData();
</script>
<template>
    <div class="tableRow">
        <el-row class="select-list" v-permission="'system:online:list'">
            <el-form
                :model="queryParams"
                ref="queryForm"
                :label-position="'right'"
                label-width="80px"
                :inline="true"
            >
                <el-form-item label="登录地址" prop="ipaddr">
                    <el-input
                        v-model="queryParams.ipaddr"
                        placeholder="请输入登录地址"
                        clearable
                        @keyup.enter="onSearch"
                        style="width: 200px"
                    />
                </el-form-item>
                <el-form-item label="用户名称" prop="userName">
                    <el-input
                        v-model="queryParams.userName"
                        placeholder="请输入用户名称"
                        clearable
                        @keyup.enter="onSearch"
                        style="width: 200px"
                    />
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" :icon="Search" @click="onSearch"
                        >搜索
                    </el-button>
                    <el-button
                        type="warning"
                        :icon="Refresh"
                        @click="onRefreshSelectForm"
                        >重置
                    </el-button>
                </el-form-item>
            </el-form>
        </el-row>
        <el-row>
            <el-table
                :data="
                    data.slice(
                        (page.pageNum - 1) * page.pageSize,
                        page.pageNum * page.pageSize
                    )
                "
                class="dataTable"
            >
                <el-table-column label="序号" type="index" align="center">
                    <template #default="scope">
                        <span>{{
                            (page.pageNum - 1) * page.pageSize +
                            scope.$index +
                            1
                        }}</span>
                    </template>
                </el-table-column>
                <el-table-column
                    label="会话编号"
                    align="center"
                    prop="sessionId"
                    :show-overflow-tooltip="true"
                />
                <el-table-column
                    label="登录名称"
                    align="center"
                    prop="loginName"
                    :show-overflow-tooltip="true"
                />
                <el-table-column
                    label="部门名称"
                    align="center"
                    prop="deptName"
                />
                <el-table-column
                    label="主机"
                    align="center"
                    prop="ipaddr"
                    :show-overflow-tooltip="true"
                />
                <el-table-column
                    label="登录地点"
                    align="center"
                    prop="loginLocation"
                />
                <el-table-column label="浏览器" align="center" prop="browser" />
                <el-table-column label="操作系统" align="center" prop="os" />
                <el-table-column
                    label="登录时间"
                    align="center"
                    prop="lastAccessTime"
                    width="180"
                    :show-overflow-tooltip="true"
                />
                <el-table-column
                    label="操作"
                    align="center"
                    class-name="small-padding"
                >
                    <template #default="scope">
                        <el-button
                            v-permission="'monitor:online:forceLogout'"
                            size="small"
                            plain
                            type="primary"
                            :icon="MagicStick"
                            @click="handleMsg(scope.row)"
                            >消息
                        </el-button>
                        <el-button
                            v-permission="'monitor:online:forceLogout'"
                            size="small"
                            plain
                            type="danger"
                            :icon="Delete"
                            @click="handleForceLogout(scope.row)"
                            >强退
                        </el-button>
                    </template>
                </el-table-column>
            </el-table>
            <!--region 分页-->
            <el-pagination
                class="pageRow"
                v-if="page && page.total > page.pageSize"
                @size-change="handleSizeChange"
                @current-change="handleIndexChange"
                background
                :page-size="page.pageSize"
                :page-sizes="page.pageArray"
                :current-page="page.pageNum"
                layout="total,sizes, prev, pager, next"
                :total="page.total"
            />
        </el-row>
    </div>
    <el-dialog
        :title="dialog.title"
        v-model="dialog.msgVisible"
        align-center
        destroy-on-close
        width="600px"
        height="400px"
    >
        <el-form>
            <el-form-item
                prop="dialog.message"
                label="消息内容"
                label-position="top"
            >
                <el-input v-model="dialog.message" type="textarea" rows="5" />
            </el-form-item>
        </el-form>
        <template #footer>
            <div class="dialog-footer">
                <el-button type="success" @click="handleSend"
                >发送消息</el-button
                >
            </div>
        </template>
    </el-dialog>
</template>
<style scoped lang="scss">
.pageRow {
    margin: 10px;
    text-align: right;
    overflow: hidden;
}
</style>
