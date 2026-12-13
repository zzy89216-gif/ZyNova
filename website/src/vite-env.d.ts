/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_MIRROR_SITE?: string
  readonly VITE_DEFAULT_LANG?: string
}
interface ImportMeta {
  readonly env: ImportMetaEnv
}
