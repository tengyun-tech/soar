import {isServer} from "./index";

export const on = (function () {
    if (!isServer) {
        // @ts-ignore
        if (document && document.removeEventListener) {
            return function (element: any, event: string, handler: any) {
                if (element && event && handler) {
                    element.addEventListener(event, handler, false);
                }
            };
        } else {
            return function (element: any, event: string, handler: any) {
                if (element && event && handler) {
                    element.attachEvent('on' + event, handler);
                }
            };
        }
    }
})();
export const off = (function () {
    if (!isServer) {
        // @ts-ignore
        if (document && document.removeEventListener) {
            return function (element: any, event: string, handler: any) {
                if (element && event) {
                    element.removeEventListener(event, handler, false);
                }
            };
        } else {
            return function (element: any, event: string, handler: any) {
                if (element && event) {
                    element.detachEvent('on' + event, handler);
                }
            };
        }
    }
})();
