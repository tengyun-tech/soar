import vue from "@vitejs/plugin-vue";
import { createRemoteViteConfig } from "@soar/build/vite";

export default createRemoteViteConfig({
  appDir: __dirname,
  name: "system",
  basePlugins: [vue()],
});
