import fs from 'fs';
let css = fs.readFileSync('node_modules/vant/lib/index.css', 'utf8');
// Escape backticks and backslashes for template string
css = css.replace(/\\/g, '\\\\');
css = css.replace(/`/g, '\\`');
const js = `export function injectVantCSS() {
  const style = document.createElement('style');
  style.textContent = \`${css}\`;
  document.head.appendChild(style);
}
`;
fs.writeFileSync('src/vant-css.js', js);
console.log('Done! Escaped and wrote vant-css.js, size:', js.length, 'bytes');
