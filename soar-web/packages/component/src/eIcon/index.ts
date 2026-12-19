import eIcon from './e-icon.vue';
import {App} from "vue";

interface EIconComponent {
    install(app: App): void
    __name: string
}

const _eIcon = eIcon as unknown as EIconComponent
_eIcon.install = function (app: any) {
    app.component(_eIcon.__name, _eIcon);
};

export default _eIcon;
