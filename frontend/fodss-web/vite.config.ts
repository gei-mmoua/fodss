import { UserConfig, defineConfig, loadEnv } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd())

  const config: UserConfig = {
    plugins: [react()],
    // don't pre-bundle the local webgis package during dev
    optimizeDeps: {
      exclude: ['@webgis/webgis-core'],
    },
    server: {
      proxy: {
        '/service': {
          target: process.env.VITE_API_URL || 'http://localhost:8080',
          changeOrigin: true,
        }
      },
      fs: { allow: ['./', 'C:/Code/devops-gei/Core-WebGis3'] },
    },
    base: env.VITE_CONTEXT || '/',
  }

  return config
})
