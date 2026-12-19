import {createI18n} from 'vue-i18n'

import en from './locales/en.json';
import zh from './locales/zh.json';

const messages: any = {
    "en": en,
    "en-US": en,
    "zh": zh,
    "zh-CN": zh,
}

const i18n = createI18n({
    legacy: false,            // 使用 Composition API 模式（推荐）
    locale: "en",             // 默认语言
    fallbackLocale: 'en',     // 回退语言
    messages,                 // 语言资源
    globalInjection: true,    // 全局注入 $t
})

export function systemLang() {
    return navigator.language;
}

export default i18n
