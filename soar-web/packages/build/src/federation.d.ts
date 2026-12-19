import type {
    FederationRemoteDefinition,
    FederationRuntimeRemote,
} from "@soar/shared/protocols";

export interface FederationRemoteUrlOptions {
    isProd?: boolean;
    useSameOrigin?: boolean;
    devHost?: string;
    devProtocol?: "http" | "https";
}

export interface FederationHostRemoteConfig extends FederationRuntimeRemote {
    entryGlobalName: string;
    shareScope: string;
}

export declare function createFederationHostRemotes(
    remotes: FederationRemoteDefinition[],
    options?: FederationRemoteUrlOptions
): Record<string, FederationHostRemoteConfig>;

export declare function createFederationRuntimeRemotes(
    remotes: FederationRemoteDefinition[],
    options?: FederationRemoteUrlOptions
): FederationRuntimeRemote[];

export declare function createFederationRemoteRegistry(
    remotes: FederationRemoteDefinition[],
    options?: FederationRemoteUrlOptions
): Record<string, FederationRuntimeRemote>;

export declare function createFederationInitModulePath(
    remoteName: string,
    exposedPath?: string
): string;
