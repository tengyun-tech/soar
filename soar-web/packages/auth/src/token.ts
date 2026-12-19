import {getStorageS, setStorageS, StorageKeys, removeStorageS} from "./storage";

export function getAuthToken() {
    return getStorageS(StorageKeys.token);
}

export function setAuthToken(token: string) {
    setStorageS(StorageKeys.token, token);
}

export function clearAuthToken() {
    removeStorageS(StorageKeys.token);
}
