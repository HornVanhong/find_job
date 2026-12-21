/// <reference types="vite/client" />
import type { vRipple } from '@/directives/ripple'

declare module 'vue' {
  export interface GlobalDirectives {
    vRipple: typeof vRipple
  }
}
