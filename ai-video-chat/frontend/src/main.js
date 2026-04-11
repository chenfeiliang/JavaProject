import { createApp } from 'vue'
import App from './App.vue'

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

createApp(App).mount('#app')
