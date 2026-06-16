import { UserConfig, defineConfig, loadEnv } from 'vite'
import react from '@vitejs/plugin-react'
import { resolve } from 'path'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd())

  const config: UserConfig = {
    // keep React plugin (swap to plugin-react-swc if desired)
    plugins: [react()],
    // use context-aware base (set VITE_CONTEXT in env for non-root hosting)
    base: env.VITE_CONTEXT,
    // map the package name to the local Core-WebGis3 source for development
    resolve: {
      alias: {
        '@webgis/webgis-core': resolve('../../Core-WebGis3', 'src'),
      },
    },
    // don't pre-bundle the local webgis package during dev
    optimizeDeps: {
      exclude: ['@webgis/webgis-core'],
      include: ['@arcgis/core'],
      esbuildOptions: { target: 'es2020' },
    },
    server: {
      proxy: {},
      // allow access to the local Core-WebGis3 sources (adjust path if necessary)
      fs: { allow: ['./', '../../Core-WebGis3'] },
      hmr: { overlay: false },
    },
  }

  // Add proxy rules similar to lvdash-web: map <VITE_CONTEXT>api -> VITE_API_URL
  if (config.server?.proxy) {
    if (env.VITE_CONTEXT) {
      config.server.proxy[env.VITE_CONTEXT + 'api'] = {
        target: env.VITE_API_URL || 'http://localhost:8080',
        changeOrigin: false,
        secure: false,
      }

      // escape the context for use inside a regex
      const escapeForRegex = (s: string) => s.replace(/[/\-\\^$*+?.()|[\]{}]/g, '\\$&')

      // route all paths outside the context to the SSO server (if set)
      config.server.proxy[
        '^(?!' + escapeForRegex(env.VITE_CONTEXT) + ').*'
      ] = {
        target: env.VITE_SSO_URL || 'http://localhost:8081',
        changeOrigin: true,
        secure: false,
      }
    } else {
      // fallback for projects that don't set VITE_CONTEXT
      config.server.proxy['/service'] = {
        target: env.VITE_API_URL || 'http://localhost:8080',
        changeOrigin: true,
      }
    }
  }

  return config
})
