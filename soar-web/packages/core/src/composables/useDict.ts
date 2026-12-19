import {computed} from 'vue'
import {useAppStore} from '@soar/core/stores/index' // 你的 Pinia store
import type {DictCode, DictEntryMap, DictOption, DictStoreMap} from "@soar/shared";

export default function useDict() {
    const appStore = useAppStore()

    // 合并本地静态字典 + store 中的动态字典
    const dictMap = computed<DictStoreMap>(() => (Object.assign({
        reportTypes: {1: 'UReport', 2: 'JasperReport'},
        userTypes: {'10': '普通用户'},
        yesNo: {0: '否', 1: '是'},
        onOff: {0: '禁用', 1: '启用'},
        idCardType: {1: '身份证', 2: '港澳通行证', 3: '护照', 4: '法人主体资格证书'},
        areaUnit: {1: "亩"},//, 2: "平方米", 3: "公顷"
    }, appStore.dictData)))

    // 获取字典值的函数
    const dictValue = (codeType: string, code: DictCode): string => {
        const dict = dictMap.value[codeType]
        if (dict && dict[code] !== undefined) {
            return dict[code]
        }
        return String(code || "")  // 默认返回原值（避免 undefined）
    }

    // 获取下拉选项的函数
    const dictOptions = (
        codeType: string,
        needEmpty = false,
        convert?: (value: string) => DictCode
    ): DictOption[] => {
        const dict: DictEntryMap = dictMap.value[codeType] || {}
        const options: DictOption[] = []

        if (needEmpty) {
            options.push({value: '', label: ''})
        }

        for (const key in dict) {
            options.push({
                value: convert ? convert(key) : key,
                label: dict[key] as string
            })
        }

        return options
    }

    return {
        dictMap,
        dictValue,
        dictOptions
    }
}
