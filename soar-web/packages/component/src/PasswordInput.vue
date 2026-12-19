<template>
    <el-form-item label='新密码' prop='password'>
        <el-input v-model='model.password' placeholder='请输入新密码'
                  show-password @keyup='passwordChanged'/>
    </el-form-item>
    <el-form-item label='确认密码' prop='confirmPassword'>
        <el-input v-model='model.confirmPassword' placeholder='请确认密码'
                  show-password @change='confirmPasswordChanged'/>
    </el-form-item>
    <el-form-item>
        <div :class="'password-level ' + passwordStatus">
            <div class='password-progress'>
                <el-progress :percentage='passwordPercentage' :format='passwordStrongLevelFormat'/>
            </div>
            <div>
                <span class='tip'>注意：{{ PassLevel.levelDesp(model.requirePasswordStrongLevel) }}</span>
            </div>
        </div>
    </el-form-item>
</template>

<script setup lang='ts'>
import PassLevel from '@soar/shared/utils/passLevel'
import {computed, onMounted, reactive} from 'vue'
import toast from "@soar/core/common/toast"

const emit = defineEmits(['update:modelValue'])

const props = defineProps({
    modelValue: String,
    confirmPassword: String,
    configApi: Function
})

const model = reactive({
    requirePasswordStrongLevel: 0,
    currentPasswordStrongLevel: 0,
    password: props.modelValue || '',
    confirmPassword: props.confirmPassword || ''
})

const passwordChanged = () => {
    model.currentPasswordStrongLevel = PassLevel.strongLevel(model.password)
    if (model.currentPasswordStrongLevel >= model.requirePasswordStrongLevel) {
        emit('update:modelValue', model.password)
    } else {
        emit('update:modelValue', '')
    }
}
const confirmPasswordChanged = () => {
    //判断两次密码是否一致
    if (model.password == model.confirmPassword) {
        emit('update:modelValue', model.password)
    } else {
        emit('update:modelValue', '')
        toast.warning('两次密码不一致，请重新输入')
    }
}
const passwordPercentage = computed(() => {
    return model.currentPasswordStrongLevel * 20
})
const passwordStrongLevelFormat = (passwordStrongLevel: number) => {
    return "强度：" + PassLevel.levelName(passwordStrongLevel / 20)
}
const passwordStatus = computed(() => {
    return 'password-level-' + model.currentPasswordStrongLevel
})
const init = () => {
    //获取要求的密码强度
    props.configApi && props.configApi({configKey: 'sys.password.strong.level'}).then((ret: any) => {
        if (ret.code == 0) {
            model.requirePasswordStrongLevel = parseInt(ret.data)
        } else {
            toast.error('获取密码强度配置失败')
        }
    })
}
onMounted(() => {
    init()
})
</script>

<style scoped lang='scss'>
.password-level {
    .tip {
        font-size: 12px;
        color: red;
    }

    &-0 {
        :deep(.el-progress) {
            .el-progress__text {
                font-size: 12px !important;
            }
        }
    }

    &-1 {
        :deep(.el-progress) {
            .el-progress-bar__inner {
                background-color: red;
            }

            .el-progress__text {
                color: red;
                font-size: 12px !important;
            }
        }
    }

    &-2 {
        :deep(.el-progress) {
            .el-progress-bar__inner {
                background-color: #fa9595;
            }

            .el-progress__text {
                color: #fa9595;
                font-size: 12px !important;;
            }
        }
    }

    &-3 {
        :deep(.el-progress) {
            .el-progress-bar__inner {
                background-color: #409eff;
            }

            .el-progress__text {
                color: #409eff;
                font-size: 12px !important;;
            }
        }
    }

    &-4 {
        :deep(.el-progress) {
            .el-progress-bar__inner {
                background-color: #76bb94;
            }

            .el-progress__text {
                color: #76bb94;
                font-size: 12px !important;;
            }
        }
    }

    &-5 {
        :deep(.el-progress) {
            .el-progress-bar__inner {
                background-color: #37b406;
            }

            .el-progress__text {
                color: #37b406;
                font-size: 12px !important;;
            }
        }
    }
}

</style>
