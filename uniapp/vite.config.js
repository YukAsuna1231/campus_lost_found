import {
	defineConfig
} from 'vite'
import AutoImport from 'unplugin-auto-import/vite';
import Components from '@uni-helper/vite-plugin-uni-components'
import uni from '@dcloudio/vite-plugin-uni'
import UniComponents from "@uni-helper/vite-plugin-uni-components";
import {
	NutResolver
} from "nutui-uniapp";
// https://vitejs.dev/config/
export default defineConfig({
	plugins: [
		Components({
			resolvers: [NutResolver()],
		}),
		AutoImport({
			imports: ['vue', 'vue-router', {
				"nutui-uniapp/composables": [
					// 在这里添加需要自动导入的API
					"useToast"
				]
			}], //自动引入vue的ref、toRefs、onmounted等，无需在页面中再次引入
			dts: "src/auto-import.d.js" // 生成在src路径下名为auto-import.d.ts的声明文件
		}),
		UniComponents({
			resolvers: [
				NutResolver()
			]
		}),
		uni(),
	],
	css: {
		preprocessorOptions: {
			scss: {
				additionalData: `@import "nutui-uniapp/styles/variables.scss";`
			}
		}
	}
})