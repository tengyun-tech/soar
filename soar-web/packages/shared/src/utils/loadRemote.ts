import {getInstance, loadRemote} from '@module-federation/enhanced/runtime';

let mfInstance = getInstance();

function checkRemote(remote: string) {
    if (!mfInstance) {
        mfInstance = getInstance();
        if(!mfInstance) {
            return;
        }
    }
    let hasRemote = false;
    for (let i = 0; i < mfInstance.options.remotes.length; i++) {
        let item = mfInstance.options.remotes[i];
        if (item.name == remote) {
            hasRemote = true;
            break;
        }
    }
    if (!hasRemote && window.FEDERATION_REMOTES && window.FEDERATION_REMOTES[remote]) {
        mfInstance?.registerRemotes([window.FEDERATION_REMOTES[remote]]);
        console.info(`[FEDERATION_REMOTES] ${remote} loaded`);
    }
}

export async function loadRemoteView(exposedPath: string) {
    let i = exposedPath.indexOf("/");
    let moduleName = "system";
    let viewsPath = exposedPath;
    if (i > 0) {
        moduleName = exposedPath.substring(0, i);
        viewsPath = exposedPath.substring(i + 1);
    }
    if (!viewsPath.startsWith("views")) {
        viewsPath = `views/${viewsPath}`;
    }
    checkRemote(moduleName);
    const module: any = await loadRemote(`${moduleName}/${viewsPath}`)
    return module.default || module
}

export async function loadRemoteApi(exposedPath: string) {
    let i = exposedPath.indexOf("/");
    let moduleName = "system";
    let viewsPath = exposedPath;
    if (i > 0) {
        moduleName = exposedPath.substring(0, i);
        viewsPath = exposedPath.substring(i + 1);
    }
    if (!viewsPath.startsWith("api")) {
        viewsPath = `api/${viewsPath}`;
    }
    checkRemote(moduleName);
    const module: any = await loadRemote(`${moduleName}/${viewsPath}`)
    return module.default || module
}

export async function loadRemoteComponent(exposedPath: string) {
    let i = exposedPath.indexOf("/");
    let moduleName = "system";
    let viewsPath = exposedPath;
    if (i > 0) {
        moduleName = exposedPath.substring(0, i);
        viewsPath = exposedPath.substring(i + 1);
    }
    checkRemote(moduleName);
    const module: any = await loadRemote(`${moduleName}/${viewsPath}`)
    return module.default || module
}
