import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 后端地址：与 backend/src/main/resources/application.yml 的 server.port 保持一致（8081）
// 需要临时切换时，可用 VITE_API_TARGET=http://localhost:xxxx 覆盖
const target = process.env.VITE_API_TARGET || 'http://localhost:8081'

// 开发阶段把 /api 与 /upload 代理到后端，避免跨域
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target,
        changeOrigin: true
      },
      '/upload': {
        target,
        changeOrigin: true
      }
    }
  },
  // 构建产物直接写入后端静态目录，由 Spring Boot 托管（8081 直接就是网站入口）
  // emptyOutDir: false 是为了保留 static/upload 下的种子图片
  build: {
    outDir: '../backend/src/main/resources/static',
    emptyOutDir: false
  }
})
