
import { defineConfig } from 'vite'

export default defineConfig(({ command }) => ({
	server: {
		proxy: {
			'/api': {
				target: 'http://localhost:8080',
				changeOrigin: true,
				secure: false,
			},
		},
	},
	appType: 'spa',
}))

