import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Configuración de Vite: en desarrollo las peticiones a /api se envían a la API de Spring Boot (puerto 8080)
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: { '/api': 'http://127.0.0.1:8080' }
  },
  preview: {
    port: 4173,
    proxy: { '/api': 'http://127.0.0.1:8080' }
  },
  test: {
    environment: 'jsdom',
    setupFiles: './src/setupTests.js',
    coverage: {
      provider: 'v8',
      include: ['src/**/*.{js,jsx}'],
      exclude: ['src/__tests__/**', 'src/main.jsx', 'src/setupTests.js'],
      reporter: ['text', 'json-summary', 'html']
    }
  }
});
