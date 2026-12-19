<script setup lang='ts'>
import { HostLayoutShell } from '@soar/host-core'
import Header from '@/components/Header.vue'
import logoSmall from "@soar/assets/logo/logo_small.png";
import { useAppStore } from '@soar/core/stores'
import { StoreGeneric, storeToRefs } from 'pinia'

const appStore = useAppStore()
const { logoSrc, logoTitle } = storeToRefs(<StoreGeneric>appStore)
</script>

<template>
    <HostLayoutShell>
        <template #header>
            <Header
                :logoSrc='logoSrc||logoSmall'
                :title='logoTitle'
            />
        </template>
    </HostLayoutShell>
</template>
