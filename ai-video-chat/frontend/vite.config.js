import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import Components from 'unplugin-vue-components/vite'
import { VantResolver } from 'unplugin-vue-components/resolvers'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    Components({
      resolvers: [VantResolver()],
    }),
  ],
  server: {
    port: 3000,
    proxy: {
      '/api/volcano': {
        target: 'https://ark.cn-beijing.volces.com/api/coding/v3',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api\/volcano/, ''),
        configure: (proxy, options) => {
          proxy.on('proxyReq', (proxyReq) => {
            // 确保 CORS headers 正确处理
            proxyReq.setHeader('Origin', 'https://ark.cn-beijing.volces.com')
          })
        }
      }
    }
  }
})
