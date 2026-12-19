import type { UserConfigExport, PluginOption } from "vite";

export interface RemoteViteConfigOptions {
  appDir: string;
  name: string;
  filename?: string;
  manifest?: boolean;
  basePlugins?: PluginOption[];
  extraPlugins?: PluginOption[];
  sharedOverrides?: Record<string, unknown>;
  logExposes?: boolean;
}

export interface HostViteConfigOptions {
  mode: string;
  appDir: string;
  basePlugins?: PluginOption[];
  extraPlugins?: PluginOption[];
  remotes: Record<string, string>;
  name?: string;
  manifest?: boolean;
}

export function createRemoteViteConfig(
  options: RemoteViteConfigOptions,
): UserConfigExport;

export function createHostViteConfig(
  options: HostViteConfigOptions,
): UserConfigExport;
