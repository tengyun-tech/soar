import {decrypt, encrypt} from "./crypto";

const isProduction = window.__APP_ENV__ === "production";

const localStorageRef = window.localStorage;
const sessionStorageRef = window.sessionStorage;

function toStr(val: any) {
    if (typeof val === "undefined" || val == null) {
        return "";
    }
    if (typeof val === "string") {
        return val;
    }
    return JSON.stringify(val);
}

function toJson(val: string) {
    if (
        (val.startsWith("{") && val.endsWith("}")) ||
        (val.startsWith("[") && val.endsWith("]"))
    ) {
        return JSON.parse(val);
    }
    return val;
}

export function setStorageL(key: string, value: any) {
    let data = toStr(value);
    if (isProduction) {
        const enc = encrypt(data);
        data = !enc ? value : enc;
    }
    localStorageRef.setItem(key, data);
}

export function getStorageL(key: string) {
    let item: any = localStorageRef.getItem(key);
    if (item) {
        if (isProduction) {
            const dec = decrypt(item);
            item = !dec ? item : dec;
        }
        return toJson(item);
    }
    return "";
}

export function removeStorageL(key: string) {
    localStorageRef.removeItem(key);
}

export function setStorageS(key: string, value: any) {
    let data: any = toStr(value);
    if (isProduction) {
        const enc = encrypt(data);
        data = !enc ? data : enc;
    }
    sessionStorageRef.setItem(key, data);
}

export function getStorageS(key: string) {
    let item: any = sessionStorageRef.getItem(key);
    if (item != null) {
        if (isProduction) {
            item = decrypt(item);
            if (!item) {
                return "";
            }
        }
        return toJson(item);
    }
    return "";
}

export function removeStorageS(key: string) {
    sessionStorageRef.removeItem(key);
}

export function clearStore() {
    sessionStorageRef.clear();
    localStorageRef.clear();
}

export const StorageKeys = !isProduction
    ? {
          token: "token",
          router: "router",
          avatar: "avatar",
          collapse: "collapse",
          projectInfo: "projectInfo",
          addRoutes: "addRoutes",
          userInfo: "userInfo",
          name: "name",
          userId: "userId",
          username: "username",
          logoSrc: "logoSrc",
          permission: "permission",
          roles: "roles",
          business: "business",
          sex: "sex",
          http_appid: "http_appid",
          http_api: "http_api",
          logoTitle: "logoTitle",
          desktopView: "desktopView",
      }
    : {
          token: "a",
          router: "b",
          avatar: "c",
          collapse: "d",
          projectInfo: "e",
          addRoutes: "f",
          userInfo: "g",
          name: "h",
          userId: "i",
          username: "j",
          logoSrc: "k",
          permission: "l",
          roles: "n",
          business: "o",
          sex: "p",
          http_appid: "q",
          http_api: "r",
          logoTitle: "s",
          desktopView: "t",
      };
