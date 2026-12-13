/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_MIRROR_SITE?: string
  readonly VITE_MIRROR_DOWNLOAD?: string
}
interface ImportMeta {
  readonly env: ImportMetaEnv
}
