<script setup lang="ts">
import { Bookmark, CheckCircle2, X } from 'lucide-vue-next'
import { useOpportunityStore } from '@/stores/opportunities'

const store = useOpportunityStore()
</script>

<template>
  <Teleport to="body">
    <div
      aria-live="polite"
      aria-atomic="true"
      class="toast-region toast-region--bottom-end !z-[2000] !bottom-5 !end-5"
    >
      <Transition
        enter-active-class="transition duration-200 ease-out"
        enter-from-class="translate-y-2 opacity-0"
        enter-to-class="translate-y-0 opacity-100"
        leave-active-class="transition duration-150 ease-in"
        leave-from-class="translate-y-0 opacity-100"
        leave-to-class="translate-y-2 opacity-0"
      >
        <div
          v-if="store.toast"
          :key="store.toast.id"
          role="status"
          data-frontmost="true"
          data-expanded="true"
          style="--offset-expanded: 0px; --toast-height: auto; box-shadow: var(--mui-elevation-8);"
          class="toast !relative !flex !h-auto !flex-row !flex-nowrap !items-center !gap-2.5 border border-white/15 bg-[#151526] text-white"
          :class="store.toast.tone === 'emerald' ? 'toast--success' : 'toast--accent'"
        >
          <span class="toast__indicator">
            <CheckCircle2 v-if="store.toast.tone === 'emerald'" class="size-4 text-emerald-400" />
            <Bookmark v-else class="size-4 text-violet-400" />
          </span>
          <div class="toast__content min-w-0 flex-1">
            <span class="toast__title text-xs text-slate-100">{{ store.toast.text }}</span>
          </div>
          <button
            type="button"
            class="button button--ghost button--icon-only button--sm toast__action shrink-0 text-slate-400 hover:text-white"
            aria-label="Dismiss notification"
            @click="store.dismissToast"
          >
            <X class="size-3.5" />
          </button>
        </div>
      </Transition>
    </div>
  </Teleport>
</template>
