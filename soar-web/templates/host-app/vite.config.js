import vue from "@vitejs/plugin-vue";
import ElementPlus from "unplugin-element-plus/vite";
import Components from "unplugin-vue-components/vite";
import { ElementPlusResolver } from "unplugin-vue-components/resolvers";
import { createHostViteConfig } from "@soar/build/vite";
import { createTemplateRemotes } from "./remotes.js";

export default ({ mode }) =>
  createHostViteConfig({
    mode,
    appDir: __dirname,
    remotes: createTemplateRemotes(process.env.NODE_ENV === "production"),
    basePlugins: [vue()],
    extraPlugins: [
      ElementPlus(),
      Components({
        dirs: ["@soar/components"],
        resolvers: [ElementPlusResolver()],
      }),
    ],
  });
