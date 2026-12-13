import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  // GitHub Pages 部署在 /offer-pilot/ 子路径，本地开发用 /
  base: process.env.VITE_BASE || '/',
  plugins: [vue()],
  server: {
    // 前端开发服务器端口
    port: 5173,
    // 把 /api 请求代理到 Spring Boot，避免开发时跨域
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
