import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// changeOrigin을 켜면 Host가 8080으로 바뀌어 로그인 뒤 백엔드 주소로 돌아간다.
const backend = { target: 'http://localhost:8080', changeOrigin: false }

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    // Google에 등록한 리디렉션 URI와 포트가 같아야 한다.
    port: 5173,
    strictPort: true,
    proxy: {
      '/api': backend,
      '/oauth2': backend,
      '/login/oauth2': backend,
    },
  },
})
