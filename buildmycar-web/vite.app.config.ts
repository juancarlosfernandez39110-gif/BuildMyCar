import react from '@vitejs/plugin-react';
import { defineConfig } from 'vite';

// El coche en 3D como un solo archivo para la app Android, que lo abre sin conexión en un WebView.
export default defineConfig({
  plugins: [react()],
  define: { 'process.env.NODE_ENV': '"production"' },
  build: {
    outDir: '../BuildMyCar/app/src/main/assets/car3d',
    emptyOutDir: false,
    copyPublicDir: false,
    target: 'chrome87',
    chunkSizeWarningLimit: 1000,
    lib: {
      entry: 'src/car3d/embedded.tsx',
      formats: ['iife'],
      name: 'car3d',
      fileName: () => 'car3d.js',
      cssFileName: 'car3d',
    },
  },
});
