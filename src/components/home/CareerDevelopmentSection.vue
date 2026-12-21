<script setup lang="ts">
import { computed, ref } from 'vue'
import {
  ArrowRight,
  Check,
  CheckCircle2,
  Compass,
  FileCheck2,
  Layers,
  Rocket,
  Send,
} from 'lucide-vue-next'
import BaseBadge from '@/components/common/BaseBadge.vue'
import SpotlightCard from '@/components/aceternity/SpotlightCard.vue'
import { CAREER_JOURNEY_STAGES } from '@/data/opportunities'
import { useOpportunityStore } from '@/stores/opportunities'
import type { CareerJourneyStage } from '@/types/opportunity'

interface Props {
  showFullPageLink?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  showFullPageLink: true,
})

const store = useOpportunityStore()
const activeStageId = ref<CareerJourneyStage['id']>('discover')

const activeStage = computed(
  () =>
    CAREER_JOURNEY_STAGES.find((stage) => stage.id === activeStageId.value) ??
    CAREER_JOURNEY_STAGES[0],
)

const activeStageIndex = computed(() =>
  CAREER_JOURNEY_STAGES.findIndex((stage) => stage.id === activeStageId.value),
)

const progressPercent = computed(() =>
  Math.round(((activeStageIndex.value + 1) / CAREER_JOURNEY_STAGES.length) * 100),
)

const totalMilestones = computed(() =>
  CAREER_JOURNEY_STAGES.reduce((sum, stage) => sum + stage.highlights.length, 0),
)

const completedCount = computed(() => store.completedMilestones.length)

const stageIcons: Record<CareerJourneyStage['id'], typeof Compass> = {
  discover: Compass,
  prepare: Layers,
  apply: Send,
  track: FileCheck2,
  hired: Rocket,
}
</script>

<template>
  <section id="journey" class="scroll-mt-20 border-b border-white/10 bg-[#080810] py-16 lg:py-20">
    <div class="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
      <div class="flex flex-col gap-5 lg:flex-row lg:items-end lg:justify-between">
        <div class="max-w-2xl">
          <div class="flex items-center gap-2.5">
            <span class="h-5 w-1 rounded-full bg-[#734bff]" aria-hidden="true"></span>
            <p class="text-[11px] font-bold tracking-[0.16em] text-violet-400 uppercase">
              More than a job board
            </p>
          </div>
          <h2 class="mt-2.5 text-3xl font-extrabold tracking-[-0.045em] text-white sm:text-4xl">
            One structured journey: Discover to Get Hired
          </h2>
          <p class="mt-3 text-base leading-7 text-slate-400">
            Track milestones, verify your readiness checklist, and move purposefully from campus
            learning to your next role.
          </p>
        </div>

        <div class="flex flex-wrap items-center gap-3">
          <div
            class="rounded-xl border border-white/10 bg-[#11111d] px-3.5 py-2 text-xs font-semibold text-slate-200"
          >
            Readiness checklist:
            <span class="text-violet-400 tabular-nums">
              {{ completedCount }}/{{ totalMilestones }} completed
            </span>
          </div>

          <RouterLink
            v-if="props.showFullPageLink"
            to="/journey"
            class="button button--outline button--sm border-white/15 bg-[#121220] text-slate-200 hover:bg-white/10 hover:text-white"
          >
            <span>Open Journey workspace</span>
            <ArrowRight class="size-3.5" />
          </RouterLink>
        </div>
      </div>

      <!-- Visual Stage Progress Bar -->
      <div class="mt-8 rounded-2xl border border-violet-500/25 bg-[linear-gradient(120deg,#121024,#0d0d18)] p-5 text-white shadow-[0_18px_45px_rgba(0,0,0,0.45)] sm:p-6">
        <div class="flex items-center justify-between gap-2 text-xs font-semibold text-slate-300">
          <span>Journey Progress · Stage {{ activeStage.step }} ({{ activeStage.title }})</span>
          <span class="text-violet-300 tabular-nums">{{ progressPercent }}%</span>
        </div>
        <div class="mt-3 h-2.5 overflow-hidden rounded-full bg-white/10">
          <div
            class="h-full rounded-full bg-gradient-to-r from-[#734bff] to-violet-400 transition-all duration-300"
            :style="{ width: `${progressPercent}%` }"
          ></div>
        </div>
      </div>

      <!-- Five Stage Selector Tabs -->
      <div
        class="mt-6 grid gap-2.5 sm:grid-cols-2 lg:grid-cols-5"
        role="tablist"
        aria-label="NextStep career journey stages"
      >
        <button
          v-for="stage in CAREER_JOURNEY_STAGES"
          :key="stage.id"
          v-ripple
          type="button"
          role="tab"
          :aria-selected="activeStageId === stage.id"
          class="flex items-center gap-3 rounded-2xl border p-3.5 text-left transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#734bff]"
          :class="
            activeStageId === stage.id
              ? 'border-[#734bff]/60 bg-[#141226] shadow-[0_10px_28px_rgba(115,75,255,0.18)] ring-1 ring-[#734bff]/25'
              : 'border-white/10 bg-[#10101b] hover:border-white/20 hover:bg-[#141424]'
          "
          @click="activeStageId = stage.id"
        >
          <div
            class="grid size-9 shrink-0 place-items-center rounded-xl border text-xs font-bold transition"
            :class="
              activeStageId === stage.id
                ? 'border-[#734bff] bg-[#734bff] text-white'
                : 'border-white/10 bg-white/5 text-slate-400'
            "
          >
            <component :is="stageIcons[stage.id]" class="size-4" />
          </div>
          <div class="min-w-0">
            <p class="text-[11px] font-semibold text-slate-500 tabular-nums">
              Step {{ stage.step }}
            </p>
            <p
              class="truncate text-sm font-bold"
              :class="activeStageId === stage.id ? 'text-violet-300' : 'text-slate-100'"
            >
              {{ stage.title }}
            </p>
          </div>
        </button>
      </div>

      <!-- Stage Details + Interactive Milestones -->
      <SpotlightCard
        v-if="activeStage"
        class="card card--default mt-6 border border-white/12 bg-[#10101b] p-6 lg:p-8"
      >
        <Transition
          mode="out-in"
          enter-active-class="transition duration-200 ease-out"
          enter-from-class="translate-y-1.5 opacity-0"
          enter-to-class="translate-y-0 opacity-100"
          leave-active-class="transition duration-150 ease-in"
          leave-from-class="translate-y-0 opacity-100"
          leave-to-class="-translate-y-1 opacity-0"
        >
          <div
            :key="activeStage.id"
            role="tabpanel"
            class="grid gap-6 lg:grid-cols-[1.15fr_0.85fr]"
          >
        <div class="flex flex-col justify-between">
          <div>
            <div class="flex items-center gap-2">
              <BaseBadge tone="indigo" size="md">Stage {{ activeStage.step }}</BaseBadge>
              <span class="text-xs font-semibold text-slate-400">{{ activeStage.title }}</span>
            </div>
            <h3 class="mt-4 text-2xl font-bold tracking-tight text-white">
              {{ activeStage.headline }}
            </h3>
            <p class="mt-3 max-w-xl text-sm leading-6 text-slate-300 sm:text-base sm:leading-7">
              {{ activeStage.description }}
            </p>

            <div class="mt-6">
              <p class="text-xs font-semibold tracking-wider text-slate-400 uppercase">
                Interactive stage milestones (click to check off)
              </p>
              <ul class="mt-3 space-y-2.5">
                <li v-for="(point, index) in activeStage.highlights" :key="point">
                  <button
                    v-ripple
                    type="button"
                    class="flex w-full items-start gap-3 rounded-xl border px-3.5 py-2.5 text-left text-sm transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#734bff]"
                    :class="
                      store.isMilestoneCompleted(`${activeStage.id}-${index}`)
                        ? 'border-emerald-500/35 bg-emerald-500/10 text-emerald-100'
                        : 'border-white/10 bg-[#0a0a13] text-slate-300 hover:border-violet-400/40 hover:bg-violet-500/10'
                    "
                    :aria-pressed="store.isMilestoneCompleted(`${activeStage.id}-${index}`)"
                    @click="store.toggleMilestone(`${activeStage.id}-${index}`)"
                  >
                    <span
                      class="mt-0.5 grid size-4 shrink-0 place-items-center rounded border transition"
                      :class="
                        store.isMilestoneCompleted(`${activeStage.id}-${index}`)
                          ? 'border-emerald-500 bg-emerald-500 text-white'
                          : 'border-white/20 bg-white/5'
                      "
                    >
                      <Check
                        v-if="store.isMilestoneCompleted(`${activeStage.id}-${index}`)"
                        class="size-3"
                      />
                    </span>
                    <span>{{ point }}</span>
                  </button>
                </li>
              </ul>
            </div>
          </div>

          <div class="mt-8 flex flex-wrap items-center gap-3 border-t border-white/10 pt-5">
            <RouterLink
              to="/jobs"
              class="button button--primary button--sm shadow-[0_6px_18px_rgba(115,75,255,0.35)]"
            >
              <span>Explore sample opportunities</span>
              <ArrowRight class="size-3.5" />
            </RouterLink>
            <button
              v-if="activeStageIndex < CAREER_JOURNEY_STAGES.length - 1"
              type="button"
              class="button button--outline button--sm border-white/15 bg-white/5 text-slate-200 hover:bg-white/10 hover:text-white"
              @click="activeStageId = CAREER_JOURNEY_STAGES[activeStageIndex + 1].id"
            >
              <span>Next: {{ CAREER_JOURNEY_STAGES[activeStageIndex + 1].title }}</span>
              <ArrowRight class="size-3.5" />
            </button>
          </div>
        </div>

        <div class="rounded-2xl border border-white/10 bg-[#0a0a13] p-5">
          <div class="flex items-center justify-between gap-2 border-b border-white/10 pb-3.5">
            <div>
              <p class="text-[11px] font-medium text-slate-400">Sample workflow preview</p>
              <p class="mt-0.5 text-sm font-bold text-white">
                {{ activeStage.previewTitle }}
              </p>
            </div>
            <div class="text-right">
              <p class="text-[11px] text-slate-400">{{ activeStage.previewMetricLabel }}</p>
              <p class="text-xs font-bold text-violet-400">{{ activeStage.previewMetricValue }}</p>
            </div>
          </div>

          <div class="mt-4 space-y-2.5">
            <div
              v-for="item in activeStage.previewItems"
              :key="item.label"
              class="flex items-center justify-between gap-3 rounded-xl border border-white/10 bg-[#121220] px-3.5 py-3"
            >
              <span class="flex items-center gap-2 text-xs font-medium text-slate-200">
                <CheckCircle2 class="size-3.5 shrink-0 text-violet-400" />
                {{ item.label }}
              </span>
              <BaseBadge :tone="item.tone">{{ item.status }}</BaseBadge>
            </div>
          </div>

          <p class="mt-4 text-[11px] leading-5 text-slate-400">
            Accounts, CV uploads, and live application timelines arrive in Phase 2 while maintaining
            private document security.
          </p>
        </div>
          </div>
        </Transition>
      </SpotlightCard>
    </div>
  </section>
</template>
