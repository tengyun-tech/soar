import {createPinia} from 'pinia'
import type {App} from "vue";

const pinia = createPinia()

export function setupPinia(app: App, router: any) {
    pinia.use(({store}: { store: any }) => {
        store.$router = router
    })
    app.use(pinia)
}

export * from './modules/nav.store';
export * from './modules/user.store';
export * from './modules/app.store';
