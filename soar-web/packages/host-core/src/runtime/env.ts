import { initConfig } from "@soar/config";

const DEFAULT_BASE_API = "/api";
const DEFAULT_UREPORT = "/ureport/designer";
const DEFAULT_WEBSOCKET = "/ws";
const DEFAULT_OBSERVABILITY_APP_NAME = "Soar Main App";

type EnvSource = Record<string, string | undefined> & {
  MODE?: string;
  VITE_APP_BASE_API?: string;
  VITE_APP_SERVER?: string;
  VITE_APP_WEBSOCKET?: string;
  VITE_APP_UREPORT?: string;
  VITE_APP_OBSERVABILITY?: string;
  VITE_APP_TELEMETRY_ENDPOINT?: string;
  VITE_APP_OBSERVABILITY_APP_NAME?: string;
  VITE_APP_APPID?: string;
  VITE_APP_APPKEY?: string;
  VITE_APP_SM4KEY?: string;
  VITE_APP_PUBKEY?: string;
};

type BrowserLocationLike = {
  origin?: string;
  host?: string;
  protocol?: string;
};

function isAbsoluteHttpUrl(value?: string) {
  return /^https?:\/\//i.test(value || "");
}

function isAbsoluteWsUrl(value?: string) {
  return /^wss?:\/\//i.test(value || "");
}

function currentOrigin() {
  return typeof window !== "undefined" ? window.location.origin : "";
}

function currentHost() {
  return typeof window !== "undefined" ? window.location.host : "";
}

function currentProtocol() {
  return typeof window !== "undefined" ? window.location.protocol : "http:";
}

function joinWithOrigin(origin: string, path: string) {
  if (isAbsoluteHttpUrl(path)) {
    return path;
  }
  const normalizedPath = path.startsWith("/") ? path : `/${path}`;
  return `${origin}${normalizedPath}`;
}

function pickEnvValue(
  env: EnvSource,
  ...keys: Array<keyof EnvSource>
) {
  for (const key of keys) {
    const value = env[key];
    if (typeof value === "string" && value.trim() !== "") {
      return value.trim();
    }
  }
  return "";
}

export function buildRuntimeConfigInput(
  env: EnvSource,
  location: BrowserLocationLike = {
    origin: currentOrigin(),
    host: currentHost(),
    protocol: currentProtocol(),
  },
) {
  const apiServer = env.VITE_APP_BASE_API || DEFAULT_BASE_API;
  const origin = location.origin || "";
  const host = location.host || "";
  const protocol = location.protocol || "http:";
  const server = (env.VITE_APP_SERVER || "").trim();
  const ureport = (env.VITE_APP_UREPORT || "").trim();
  const websocket = (env.VITE_APP_WEBSOCKET || "").trim() || DEFAULT_WEBSOCKET;
  const observabilityAppName =
    env.VITE_APP_OBSERVABILITY_APP_NAME || DEFAULT_OBSERVABILITY_APP_NAME;
  const appid = pickEnvValue(env, "VITE_APP_APPID");
  const appkey = pickEnvValue(env, "VITE_APP_APPKEY");
  const sm4key = pickEnvValue(env, "VITE_APP_SM4KEY");
  const pubkey = pickEnvValue(env, "VITE_APP_PUBKEY");

  return {
    mode: env.MODE,
    appid,
    appkey,
    sm4key,
    pubkey,
    api: {
      apiServer,
    },
    app: {
      showAI: false,
      server: isAbsoluteHttpUrl(server)
        ? server
        : joinWithOrigin(origin, server || apiServer),
      websocket: isAbsoluteWsUrl(websocket)
        ? websocket
        : `${protocol === "https:" ? "wss:" : "ws:"}//${host}${
            websocket.startsWith("/") ? websocket : `/${websocket}`
          }`,
      ureport: isAbsoluteHttpUrl(ureport)
        ? ureport
        : joinWithOrigin(origin, ureport || DEFAULT_UREPORT),
    },
    observability: {
      enabled: env.VITE_APP_OBSERVABILITY !== "false",
      endpoint: env.VITE_APP_TELEMETRY_ENDPOINT || "",
      appName: observabilityAppName,
      consoleFallback: true,
    },
  };
}

export function setupRuntimeEnv(env: EnvSource) {
  const envData = buildRuntimeConfigInput(env);
  initConfig(envData);
}
