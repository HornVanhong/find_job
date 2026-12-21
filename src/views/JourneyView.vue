<script setup lang="ts">
import { computed } from 'vue'
import { ArrowLeft, ArrowRight, CheckCircle2, Compass, RotateCcw } from 'lucide-vue-next'
import AppFooter from '@/components/common/AppFooter.vue'
import AppNavbar from '@/components/common/AppNavbar.vue'
import BackgroundBeams from '@/components/aceternity/BackgroundBeams.vue'
import CareerDevelopmentSection from '@/components/home/CareerDevelopmentSection.vue'
import { CAREER_JOURNEY_STAGES } from '@/data/opportunities'
import { useOpportunityStore } from '@/stores/opportunities'

const store = useOpportunityStore()

const totalMilestones = computed(() =>
  CAREER_JOURNEY_STAGES.reduce((sum, stage) => sum + stage.highlights.length, 0),
)

const completedPercent = computed(() =>
  Math.round((store.completedMilestones.length / totalMilestones.value) * 100),
)

function resetChecklist(): void {
  store.completedMilestones = []
  store.showToast('Career readiness checklist reset', 'indigo')
}
</script>

<template>
  <div class="flex min-h-screen flex-col bg-[#07070d] text-slate-100">
    <AppNavbar />

    <main class="flex-1">
      <section class="bg-hero-lavender relative overflow-hidden border-b border-white/10 py-12 sm:py-16">
        <BackgroundBeams />
        <div class="relative mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <RouterLink
            to="/"
            class="inline-flex items-center gap-1.5 text-xs font-semibold text-violet-400 transition hover:text-violet-300"
          >
            <ArrowLeft class="size-3.5" />
            <span>Back to homepage</span>
          </RouterLink>

          <div class="mt-4 flex flex-col gap-6 lg:flex-row lg:items-end lg:justify-between">
            <div class="max-w-2xl">
              <div
                class="inline-flex items-center gap-2 rounded-full border border-violet-500/30 bg-[#121222]/90 px-3 py-1 text-xs font-semibold text-violet-300"
              >
                <Compass class="size-3.5" />
                <span>Career Development Workspace</span>
              </div>
              <h1 class="mt-4 text-4xl font-extrabold tracking-[-0.05em] text-white sm:text-5xl">
                Your 5-stage career readiness path
              </h1>
              <p class="mt-2.5 text-sm leading-6 text-slate-300 sm:text-base">
                Move systematically through Discover, Prepare, Apply, Track, and Get Hired with
                transparent milestones designed for Cambodian students and graduates.
              </p>
            </div>

            <div
              class="card card--default flex-col gap-3 border border-white/12 bg-[#10101c]/95 p-5 shadow-[0_24px_60px_rgba(0,0,0,0.55)] ring-1 ring-white/5 sm:min-w-72"
            >
              <div class="flex items-center justify-between gap-2 text-xs font-semibold">
                <span class="text-slate-300">Overall readiness progress</span>
                <span class="text-violet-300 tabular-nums">{{ completedPercent }}%</span>
              </div>
              <div class="h-2 overflow-hidden rounded-full bg-white/10">
                <div
                  class="h-full rounded-full bg-gradient-to-r from-[#734bff] to-violet-400 transition-all duration-300"
                  :style="{ width: `${completedPercent}%` }"
                ></div>
              </div>
              <div class="flex items-center justify-between gap-2 text-[11px] text-slate-400">
                <span class="inline-flex items-center gap-1 font-medium text-emerald-400">
                  <CheckCircle2 class="size-3.5" />
                  {{ store.completedMilestones.length }} of {{ totalMilestones }} milestones
                </span>
                <button
                  v-if="store.completedMilestones.length > 0"
                  type="button"
                  class="inline-flex items-center gap-1 font-semibold text-slate-300 hover:text-violet-300"
                  @click="resetChecklist"
                >
                  <RotateCcw class="size-3" />
                  Reset
                </button>
              </div>
            </div>
          </div>
        </div>
      </section>

      <CareerDevelopmentSection :show-full-page-link="false" />

      <section class="bg-[#07070d] py-14">
        <div class="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div
            class="relative flex flex-col items-start justify-between gap-5 overflow-hidden rounded-[1.5rem] border border-violet-500/25 bg-[radial-gradient(circle_at_90%_10%,rgba(115,75,255,.22),transparent_40%),linear-gradient(125deg,#121024,#0d0d17_70%)] p-7 shadow-[0_20px_50px_rgba(0,0,0,0.45)] sm:flex-row sm:items-center sm:p-9"
          >
            <div>
              <h2 class="text-lg font-bold text-white">
                Ready to match your skills with sample roles?
              </h2>
              <p class="mt-1 text-sm text-slate-300">
                Browse internships and entry-level opportunities with transparent readiness
                checklists.
              </p>
            </div>
            <RouterLink
              to="/jobs"
              class="button button--primary shrink-0 shadow-[0_8px_24px_rgba(115,75,255,0.4)]"
            >
              <span>Browse opportunities</span>
              <ArrowRight class="size-4" />
            </RouterLink>
          </div>
        </div>
      </section>
    </main>

    <AppFooter />
  </div>
</template>
