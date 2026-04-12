import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import Components from 'unplugin-vue-components/vite'
import { VantResolver } from 'unplugin-vue-components/resolvers'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    Components({
      resolvers: [],
    }),
  ],
  server: {
    host: '0.0.0.0',
    port: 8888,
    allowedHosts: true,
    cors: true,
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
      },
      // 语音识别 API 代理
      '/api/asr': {
        target: 'https://openspeech.bytedance.com/api/v2',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api\/asr/, ''),
        configure: (proxy, options) => {
          proxy.on('proxyReq', (proxyReq) => {
            // 确保 CORS headers 正确处理
            proxyReq.setHeader('Origin', 'https://openspeech.bytedance.com')
          })
        }
      }
    }
  }
})
