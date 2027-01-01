import { fileURLToPath } from 'node:url'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) },
  },
  server: {
    // 운영과 같이 화면과 API를 같은 도메인으로 둔다 (ADR-004). CORS를 켜지 않는다.
    proxy: { '/api': 'http://localhost:8080' },
  },
})
