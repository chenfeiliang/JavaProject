import { createApp } from 'vue'
import App from './App.vue'
import Vant from 'vant'
import { injectVantCSS } from './vant-css'

// 注入Vant完整CSS（内联，不请求文件）
injectVantCSS()

// 内联基础CSS，避免nginx MIME类型错误
const style = document.createElement('style')
style.textContent = `
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  width: 100%;
  height: 100%;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}
`
document.head.appendChild(style)

const app = createApp(App)
app.use(Vant)
app.mount('#app')
