import vue from "@vitejs/plugin-vue";
import { createHostViteConfig } from "@soar/build/vite";
import { createTemplateRemotes } from "./remotes.js";

export default ({ mode }) =>
    createHostViteConfig({
        mode,
        appDir: __dirname,
        remotes: createTemplateRemotes(process.env.NODE_ENV === "production"),
        basePlugins: [vue()],
    });
