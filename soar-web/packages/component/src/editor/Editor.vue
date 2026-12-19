<script setup lang="ts">
import "@vueup/vue-quill/dist/vue-quill.snow.css";
import {computed, defineAsyncComponent, ref} from "vue";

const QuillEditor = defineAsyncComponent(() => import("@vueup/vue-quill").then((module) => module.QuillEditor));
type QuillEditorOptions = {
    placeholder?: string;
    modules?: {
        toolbar?: unknown[];
        [key: string]: unknown;
    };
    [key: string]: unknown;
};

type QuillEditorRef = {
    quill?: unknown;
};

const props = withDefaults(defineProps<{
    options?: QuillEditorOptions;
    readonly?: boolean;
    placeholder?: string;
    modelValue: string;
}>(), {
    options: () => ({}),
    readonly: false,
    placeholder: "",
});
const emit = defineEmits(["change", "update:modelValue"]);
const content = ref(props.modelValue || "");
const myQuillEditor = ref<QuillEditorRef | null>(null);
const editorOption = Object.assign({
    placeholder: props.placeholder || "请在这里输入",
    modules: {
        toolbar: [
            ["bold", "italic", "underline", "strike"], // 加粗，斜体，下划线，删除线
            ["blockquote", "code-block"], // 引用，代码块
            [{"header": 1}, {"header": 2}], // 标题，键值对的形式；1、2表示字体大小
            [{"list": "ordered"}, {"list": "bullet"}], // 列表
            [{"script": "sub"}, {"script": "super"}], // 上下标
            [{"indent": "-1"}, {"indent": "+1"}], // 缩进
            [{"direction": "rtl"}], // 文本方向
            [{"size": ["small", false, "large", "huge"]}], // 字体大小
            [{"header": [1, 2, 3, 4, 5, 6, false]}], // 几级标题
            [{"color": [] as unknown[]}, {"background": [] as unknown[]}], // 字体颜色，字体背景颜色
            [{"font": [false, "heiti", "songti", "kaiti", "lishu", "arial", "monospace"]}], // 字体
            [{"align": [] as unknown[]}], // 对齐方式
            ["clean"], // 清除字体样式
            ["image", "video"] // 上传图片、上传视频
        ]
    }
} satisfies QuillEditorOptions, props.options);

const editor = computed(() => {
    return myQuillEditor.value?.quill;
});

function onEditorReady(editor: unknown) {
}

function onEditorBlur() {
} // 失去焦点事件
function onEditorFocus() {
} // 获得焦点事件
function onEditorChange() {
    emit("change", content.value);
    emit("update:modelValue", content.value);
} // 内容改变事件
// 转码
function escapeStringHTML(str: string) {
    if (!str) {
        return "";
    }
    str = str.replace(/&lt;/g, "<");
    str = str.replace(/&gt;/g, ">");
    return str;
}
</script>
<template>
    <!--  新增时输入 -->
    <QuillEditor
        v-model:content="content"
        content-type="html"
        ref="myQuillEditor"
        :options="editorOption"
        theme="snow"
        toolbar="full"
        :read-only='props.readonly'
        @blur="onEditorBlur"
        @focus="onEditorFocus"
        @update:content="onEditorChange"
        @ready="onEditorReady"
    >
    </QuillEditor>
</template>
<style>
.editor {
    line-height: normal !important;
    height: 500px;
}

.ql-snow.ql-toolbar {
    width: 100%;
}

.ql-snow .ql-tooltip[data-mode=link]::before {
    content: "请输入链接地址:";
}

.ql-snow .ql-tooltip.ql-editing a.ql-action::after {
    border-right: 0px;
    content: '保存';
    padding-right: 0px;
}

.ql-snow .ql-tooltip[data-mode=video]::before {
    content: "请输入视频地址:";
}

.ql-snow .ql-picker.ql-size .ql-picker-label::before,
.ql-snow .ql-picker.ql-size .ql-picker-item::before {
    content: '14px';
}

.ql-snow .ql-picker.ql-size .ql-picker-label[data-value=small]::before,
.ql-snow .ql-picker.ql-size .ql-picker-item[data-value=small]::before {
    content: '10px';
}

.ql-snow .ql-picker.ql-size .ql-picker-label[data-value=large]::before,
.ql-snow .ql-picker.ql-size .ql-picker-item[data-value=large]::before {
    content: '18px';
}

.ql-snow .ql-picker.ql-size .ql-picker-label[data-value=huge]::before,
.ql-snow .ql-picker.ql-size .ql-picker-item[data-value=huge]::before {
    content: '32px';
}

.ql-snow .ql-picker.ql-header .ql-picker-label::before,
.ql-snow .ql-picker.ql-header .ql-picker-item::before {
    content: '文本';
}

.ql-snow .ql-picker.ql-header .ql-picker-label[data-value="1"]::before,
.ql-snow .ql-picker.ql-header .ql-picker-item[data-value="1"]::before {
    content: '标题1';
}

.ql-snow .ql-picker.ql-header .ql-picker-label[data-value="2"]::before,
.ql-snow .ql-picker.ql-header .ql-picker-item[data-value="2"]::before {
    content: '标题2';
}

.ql-snow .ql-picker.ql-header .ql-picker-label[data-value="3"]::before,
.ql-snow .ql-picker.ql-header .ql-picker-item[data-value="3"]::before {
    content: '标题3';
}

.ql-snow .ql-picker.ql-header .ql-picker-label[data-value="4"]::before,
.ql-snow .ql-picker.ql-header .ql-picker-item[data-value="4"]::before {
    content: '标题4';
}

.ql-snow .ql-picker.ql-header .ql-picker-label[data-value="5"]::before,
.ql-snow .ql-picker.ql-header .ql-picker-item[data-value="5"]::before {
    content: '标题5';
}

.ql-snow .ql-picker.ql-header .ql-picker-label[data-value="6"]::before,
.ql-snow .ql-picker.ql-header .ql-picker-item[data-value="6"]::before {
    content: '标题6';
}

.ql-snow .ql-picker.ql-font .ql-picker-label::before,
.ql-snow .ql-picker.ql-font .ql-picker-item::before {
    content: '标准字体';
}

.ql-snow .ql-picker.ql-font .ql-picker-label[data-value=serif]::before,
.ql-snow .ql-picker.ql-font .ql-picker-item[data-value=serif]::before {
    content: '衬线字体';
}

.ql-snow .ql-picker.ql-font .ql-picker-label[data-value=monospace]::before,
.ql-snow .ql-picker.ql-font .ql-picker-item[data-value=monospace]::before {
    content: '等宽字体';
}
</style>
