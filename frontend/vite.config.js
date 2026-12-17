import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // /api 요청은 Spring Boot(8080)로 넘긴다
    proxy: { '/api': 'http://localhost:8080' },
  },
});
