import { ref, onMounted, onUnmounted } from 'vue'
export function useDevice() {
    const isMobile = ref(false)
    const isPC = ref(false)

    const checkDevice = () => {
        // 方案1：媒体查询（最推荐）
        const mobileQuery = window.matchMedia('(max-width: 768px)') // 或 '(pointer: coarse) and (max-width: 1024px)'
        isMobile.value = mobileQuery.matches
        isPC.value = !mobileQuery.matches
        //const rect = document.body.getBoundingClientRect();
        //isMobile.value = rect.width - 1 < 768;
    }

    onMounted(() => {
        checkDevice()

        // 监听窗口大小变化（旋转屏幕、调整窗口等）
        window.addEventListener('resize', checkDevice)

        // 可选：更精确的触屏判断
        // isMobile.value = 'ontouchstart' in window || navigator.maxTouchPoints > 0
    })

    onUnmounted(() => {
        window.removeEventListener('resize', checkDevice)
    })

    return {
        isMobile,
        isPC,
        isTablet: ref(false), // 如需区分平板，可再加逻辑
    }
}
