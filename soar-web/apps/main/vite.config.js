import vue from "@vitejs/plugin-vue";
// @ts-ignore
import ElementPlus from "unplugin-element-plus/vite";
import Components from "unplugin-vue-components/vite";
import { ElementPlusResolver } from "unplugin-vue-components/resolvers";
import copy from "rollup-plugin-copy";
import { createHostViteConfig } from "@soar/build/vite";
import { createMainRemotes } from "./remotes.js";

const isProd = process.env.NODE_ENV === "production";

export default ({ mode }) =>
    createHostViteConfig({
        mode,
        appDir: __dirname,
        remotes: createMainRemotes(isProd),
        basePlugins: [vue()],
        extraPlugins: [
            ElementPlus(),
            copy({
                targets: [
                    { src: "public/favicon.ico", dest: "dist" },
                    { src: "public/js/**/*", dest: "dist/js" },
                    { src: "public/images/**/*", dest: "dist/images" },
                ],
            }),
            Components({
                dirs: ["@soar/components"],
                resolvers: [ElementPlusResolver()],
            }),
        ],
    });
