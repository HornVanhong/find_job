<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight, CheckCircle2, Compass, Layers, Rocket, Send, FileCheck2, X } from 'lucide-vue-next'
import { CAREER_JOURNEY_STAGES } from '@/data/opportunities'
import { useOpportunityStore } from '@/stores/opportunities'

const router = useRouter()
const store = useOpportunityStore()
const activeIndex = ref(0)

const currentStage = computed(() => CAREER_JOURNEY_STAGES[activeIndex.value] ?? CAREER_JOURNEY_STAGES[0])

const stageIcons = [Compass, Layers, Send, FileCheck2, Rocket] as const

function handleEscape(event: KeyboardEvent): void {
  if (event.key === 'Escape' && store.demoModalOpen) {
    store.closeDemoModal()
  }
}

function goToOpportunities(): void {
  store.closeDemoModal()
  router.push('/jobs')
}

onMounted(() => {
  window.addEventListener('keydown', handleEscape)
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleEscape)
})
</script>

<template>
  <Teleport to="body">
    <div
      v-if="store.demoModalOpen"
      class="modal__backdrop modal__backdrop--blur p-4 sm:p-6"
      data-entering="true"
      role="dialog"
      aria-modal="true"
      aria-labelledby="demo-modal-title"
      @click.self="store.closeDemoModal"
    >
      <div
        class="modal__dialog flex max-h-[calc(100dvh-2rem)] w-full max-w-2xl flex-col overflow-hidden rounded-2xl border border-white/15 bg-[#11111d] p-0 shadow-[0_24px_80px_rgba(0,0,0,0.8)] sm:max-h-[calc(100dvh-4rem)]"
      >
        <div class="flex shrink-0 items-start justify-between gap-4 border-b border-white/10 bg-gradient-to-r from-[#1c1638] to-[#11111d] px-6 py-5">
          <div>
            <p class="text-[11px] font-bold tracking-wider text-violet-300 uppercase">
              Interactive Walkthrough
            </p>
            <h2 id="demo-modal-title" class="mt-1 text-xl font-bold tracking-tight text-white">
              How NextStep guides your career journey
            </h2>
          </div>

          <button
            type="button"
            class="button button--outline button--icon-only button--sm border-white/15 bg-white/5 text-slate-300"
            aria-label="Close walkthrough"
            @click="store.closeDemoModal"
          >
            <X class="size-4" />
          </button>
        </div>

        <div class="min-h-0 flex-1 overflow-y-auto p-6">
          <div class="grid grid-cols-5 gap-2">
            <button
              v-for="(stage, index) in CAREER_JOURNEY_STAGES"
              :key="stage.id"
              type="button"
              class="flex flex-col items-center gap-1.5 rounded-xl border p-2.5 text-center transition"
              :class="
                activeIndex === index
                  ? 'border-violet-400/50 bg-violet-500/15 text-violet-200'
                  : 'border-white/10 bg-white/[0.03] text-slate-400 hover:border-white/20 hover:text-white'
              "
              @click="activeIndex = index"
            >
              <span
                class="grid size-7 place-items-center rounded-full text-xs font-bold"
                :class="
                  activeIndex === index ? 'bg-[#734bff] text-white' : 'bg-white/10 text-slate-300'
                "
              >
                <component :is="stageIcons[index]" class="size-3.5" />
              </span>
              <span class="text-[11px] font-semibold">{{ stage.title }}</span>
            </button>
          </div>

          <div class="mt-5 rounded-xl border border-white/10 bg-[#0a0a13] p-5">
            <div class="flex items-center justify-between gap-2">
              <span class="text-xs font-bold text-violet-300">
                Stage {{ currentStage.step }} · {{ currentStage.title }}
              </span>
              <span class="text-xs font-medium text-slate-400">
                {{ activeIndex + 1 }} of {{ CAREER_JOURNEY_STAGES.length }}
              </span>
            </div>
            <h3 class="mt-2 text-lg font-bold text-white">{{ currentStage.headline }}</h3>
            <p class="mt-1.5 text-sm leading-6 text-slate-300">{{ currentStage.description }}</p>

            <ul class="mt-4 space-y-2">
              <li
                v-for="point in currentStage.highlights"
                :key="point"
                class="flex items-start gap-2 text-xs text-slate-200"
              >
                <CheckCircle2 class="mt-0.5 size-3.5 shrink-0 text-emerald-400" />
                <span>{{ point }}</span>
              </li>
            </ul>
          </div>

          <div class="mt-5 flex flex-wrap items-center justify-between gap-3">
            <div class="flex items-center gap-2">
              <button
                type="button"
                class="button button--outline button--sm border-white/15 bg-white/5 text-slate-200 disabled:opacity-40"
                :disabled="activeIndex === 0"
                @click="activeIndex = Math.max(0, activeIndex - 1)"
              >
                Previous
              </button>
              <button
                type="button"
                class="button button--outline button--sm border-white/15 bg-white/5 text-slate-200 disabled:opacity-40"
                :disabled="activeIndex === CAREER_JOURNEY_STAGES.length - 1"
                @click="activeIndex = Math.min(CAREER_JOURNEY_STAGES.length - 1, activeIndex + 1)"
              >
                Next stage
              </button>
            </div>

            <button
              v-ripple
              type="button"
              class="button button--primary button--sm shadow-md shadow-[#734bff]/30"
              @click="goToOpportunities"
            >
              <span>Explore sample opportunities</span>
              <ArrowRight class="size-3.5" />
            </button>
          </div>
        </div>
      </div>
    </div>
  </Teleport>
</template>
