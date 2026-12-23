import react from '@vitejs/plugin-react';
import { defineConfig } from 'vitest/config';

// La web y la API se ven como un solo sitio: el navegador pide /api a la web, y esta lo reenvía al servidor.
const api = { '/api': process.env.API_URL ?? 'http://localhost:8080' };

export default defineConfig({
  plugins: [react()],
  server: { port: 5173, strictPort: true, proxy: api },
  preview: { port: 5173, strictPort: true, proxy: api },
  test: {
    environment: 'jsdom',
    setupFiles: './src/test/setup.ts',
    restoreMocks: true,
  },
});
