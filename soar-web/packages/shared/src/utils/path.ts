export function resolve(...args: string[]) {
    let full = args.join('/')
    full = full.replaceAll('//', '/');
    full = full.replaceAll(":/", '://');
    return full;
}

export function isExternal(path: string) {
    return /^(https?:|data:|\/\/?)/.test(path)
}

export function isUrl(path: string) {
    return isExternal(path) || path.startsWith('/');
}
