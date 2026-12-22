import { createHash } from 'node:crypto'
import { globSync, readFileSync } from 'node:fs'
import { join, relative } from 'node:path'
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react(), {
    name: 'record-ui-inputs',
    apply: 'build',
    buildStart() {
      const files = globSync(['src/**/*', 'public/**/*', 'index.html', 'package*.json', '*.config.ts', 'tsconfig.json'],
        { withFileTypes: true }).filter(file => file.isFile())
      const inputs = files.map(file => {
        const path = relative(process.cwd(), join(file.parentPath, file.name)).replaceAll('\\', '/')
        return [path, createHash('sha256').update(readFileSync(path)).digest('hex')]
      })
      this.emitFile({ type: 'asset', fileName: '.build-inputs.json', source: JSON.stringify(Object.fromEntries(inputs)) })
    },
  }],
  server: { host: '127.0.0.1' },
  preview: { host: '127.0.0.1' },
})
