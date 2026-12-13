import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
// GitHub Pages project path. Change if the site moves to a custom domain.
export default defineConfig({ base: '/ZyNova/', plugins: [react()] })
