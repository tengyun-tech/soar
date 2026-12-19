import eIconPicker from './e-icon-picker.vue';
import {App} from "vue";
interface IconPickerComponent {
    install(app: App): void
    name: string
}
const _eIconPicker = eIconPicker as unknown as IconPickerComponent
_eIconPicker.install = function (app:any) {
    app.component(_eIconPicker.name, _eIconPicker);
};

export default _eIconPicker;
