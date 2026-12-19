/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_APP_USE_STATIC_MENUS?: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
