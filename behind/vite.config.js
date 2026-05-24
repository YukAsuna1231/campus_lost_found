import { fileURLToPath, URL } from 'node:url'

import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import tailwindcss from '@tailwindcss/vite'

import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { AntDesignVueResolver } from 'unplugin-vue-components/resolvers'

const env = loadEnv(process.env.NODE_ENV, process.cwd())

const renameHtmlPlugin = () => {
    return {
        name: 'rename-index-html',
        enforce: 'post',
        generateBundle(_, bundle) {
            const newFileName = 'behind.html'
            bundle['index.html'].fileName = newFileName
        },
    }
}

export default defineConfig({
    plugins: [
        vue(),
        renameHtmlPlugin(),
        tailwindcss(),
        AutoImport({
            imports: [
                'vue',
                'vue-router',
                'pinia',
                {
                    '@/utils': ['formatDate', 'deepClone'],
                },
            ],
            dts: 'src/auto-imports.d.ts',
        }),
        Components({
            resolvers: [
                AntDesignVueResolver({
                    importStyle: false,
                }),
            ],
            dirs: ['src/components'],
            dts: 'src/components.d.ts',
            directoryAsNamespace: false,
            globalNamespaces: ['components'],
        }),
    ],
    css: {
        preprocessorOptions: {
            scss: {
                api: 'modern-compiler',
                additionalData: `@use "@/assets/styles/index.scss" as all;`,
            },
        },
    },
    server: {
        port: 8889,
        host: true,
        open: true,
        proxy: {
            '/api': {
                target: env.VITE_APP_BASE_URL,
                changeOrigin: true,
                rewrite: (path) => path.replace(/^\/api/, ''),
            },
        },
    },
    build: {
        outDir: 'dist',
        assetsDir: 'assets',
        chunkSizeWarningLimit: 2000,
        minify: 'terser',
        terserOptions: {
            compress: {
                drop_console: false,
                drop_debugger: true,
                pure_funcs: ['console.log'],
            },
            format: {
                comments: false,
            },
        },
        rollupOptions: {
            output: {
                chunkFileNames: 'js/[name]-[hash].js',
                entryFileNames: 'js/[name]-[hash].js',
                assetFileNames: '[ext]/[name]-[hash].[ext]',
            },
        },
    },
    resolve: {
        alias: {
            '@': fileURLToPath(new URL('./src', import.meta.url)),
        },
        dedupe: ['vue'],
    },
})
