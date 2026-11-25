import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// Vite 配置文件
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src') // 路径别名，@ 指向 src 目录
    }
  },
  server: {
    port: 5176, // 开发服务器端口
    open: true  // 启动时自动打开浏览器
  }
})
