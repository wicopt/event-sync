import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'
import { fileURLToPath, URL} from 'node:url'
import svgr from 'vite-plugin-svgr';
// https://vite.dev/config/
export default defineConfig({
  plugins: [react(),svgr()],
  resolve: {
    alias:{
      '@':fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    proxy: {
      "/api": {
        target: "http://192.168.1.139:8090",
        changeOrigin: true,
      },
    },
  },
  
})
