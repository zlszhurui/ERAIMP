import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [
    vue(),
    AutoImport({
      resolvers: [ElementPlusResolver()],
      imports: ['vue', 'vue-router', 'pinia'],
      dts: 'src/auto-imports.d.ts'
    }),
    Components({
      resolvers: [ElementPlusResolver()],
      dts: 'src/components.d.ts'
    })
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 3000,
    proxy: {
      '/api/v1/tasks': {
        target: 'http://localhost:8085',
        changeOrigin: true
      },
      '/api/v1/simulations': {
        target: 'http://localhost:8085',
        changeOrigin: true
      },
      '/api/v1/maps': {
        target: 'http://localhost:8092',
        changeOrigin: true
      },
      '/api/v1/resource': {
        target: 'http://localhost:8093',
        changeOrigin: true
      },
      '/api/v1/scheduling': {
        target: 'http://localhost:8087',
        changeOrigin: true
      },
      '/api/v1/alarms': {
        target: 'http://localhost:8097',
        changeOrigin: true
      },
      '/api/v1/alarm-rules': {
        target: 'http://localhost:8097',
        changeOrigin: true
      },
      '/api/v1/notification': {
        target: 'http://localhost:8097',
        changeOrigin: true
      },
      '/api/v1/auth': {
        target: 'http://localhost:8081',
        changeOrigin: true
      },
      '/api/v1/devices': {
        target: 'http://localhost:8090',
        changeOrigin: true
      },
      '/api/v1/adapters': {
        target: 'http://localhost:8090',
        changeOrigin: true
      },
      '/api/v1/telemetry': {
        target: 'http://localhost:8090',
        changeOrigin: true
      },
      '/api/v1/robots': {
        target: 'http://localhost:8090',
        changeOrigin: true
      }
    }
  }
})
