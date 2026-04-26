import { defineConfig } from 'vite'
import uniPlugin from '@dcloudio/vite-plugin-uni'
import tsconfigPaths from 'vite-tsconfig-paths'

const uni = (uniPlugin as any).default || uniPlugin

export default defineConfig({
  plugins: [uni(), tsconfigPaths()],
})
