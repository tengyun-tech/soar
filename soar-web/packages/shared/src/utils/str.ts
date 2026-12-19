export function formatBytes(value: string) {
    const bytes = parseFloat(value)
    if (bytes < 0) return '-'
    else if (bytes < 1024) return bytes + ' B'
    else if (bytes < 1048576) return (bytes / 1024).toFixed(0) + ' KB'
    else if (bytes < 1073741824) return (bytes / 1048576).toFixed(1) + ' MB'
    else return (bytes / 1073741824).toFixed(1) + ' GB'
}

export function toInt(value: string | number) {
    if (typeof value == "undefined" || value == null) return null;
    if (typeof value == 'string') {
        return parseInt(value)
    }
    return value
}

export function uuid() {
    return crypto.randomUUID();
}

export function generateUUID() {
    // 生成随机的UUID
    let d = new Date().getTime(); // 当前时间的时间戳
    let d2 = (performance && performance.now && performance.now() * 1000) || 0; // 性能时间戳
    return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function (c) {
        let r = Math.random() * 16; // 生成0-16的随机数
        if (d > 0) { // 使用时间戳的高位值
            r = (d + r) % 16 | 0;
            d = Math.floor(d / 16);
        } else { // 如果性能时间戳不存在，使用随机数
            r = (d2 + r) % 16 | 0;
            d2 = Math.floor(d2 / 16);
        }
        return (c === 'x' ? r : (r & 0x3 | 0x8)).toString(16);
    });
}

export function fnv1aHash(str: string) {
    let hash = 2166136261; // FNV 偏移基数
    for (let i = 0; i < str.length; i++) {
        hash ^= str.charCodeAt(i);
        hash = (hash * 16777619) >>> 0; // FNV 乘数，转换为无符号整数
    }
    return hash;
}

export function base64ToHex(base64:string) {
    const bytes = Uint8Array.from(atob(base64), c => c.charCodeAt(0));
    return Array.from(bytes)
        .map(b => b.toString(16).padStart(2, '0'))
        .join('');
}

export function toBytes(str: string) {
    const encoder = new TextEncoder();
    return encoder.encode(str);
}
export function bytesToBase64(bytes: number[]) {
    // 如果是 number[] 或其他数组，先转 Uint8Array
    const uint8 = bytes instanceof Uint8Array
        ? bytes
        : new Uint8Array(bytes);

    // 转成二进制字符串
    let binary = '';
    const len = uint8.length;
    for (let i = 0; i < len; i++) {
        binary += String.fromCharCode(uint8[i]);
    }

    // 用 btoa 转 Base64
    return btoa(binary);
}
