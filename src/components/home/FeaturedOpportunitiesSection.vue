<script setup lang="ts">
import { computed, ref } from 'vue'
import { ArrowRight, Info, RotateCcw } from 'lucide-vue-next'
import OpportunityCard from '@/components/common/OpportunityCard.vue'
import OpportunityCardSkeleton from '@/components/common/OpportunityCardSkeleton.vue'
import { useOpportunityStore } from '@/stores/opportunities'
import type { OpportunityType } from '@/types/opportunity'

const store = useOpportunityStore()

const activeType = ref<'All' | OpportunityType>('All')
const typeOptions: readonly ('All' | OpportunityType)[] = [
  'All',
  'Full-time',
  'Internship',
  'Part-time',
  'Contract',
]

const visibleOpportunities = computed(() => {
  const list =
    activeType.value === 'All'
      ? store.opportunities
      : store.opportunities.filter((item) => item.type === activeType.value)
  return list.slice(0, 6)
})

function selectType(type: 'All' | OpportunityType): void {
  activeType.value = type
  store.triggerPreviewRefresh()
}
</script>

<template>
  <section id="featured" class="scroll-mt-20 border-b border-white/10 bg-[#080810] py-16 lg:py-20">
    <div class="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
      <div class="flex flex-col gap-5 lg:flex-row lg:items-end lg:justify-between">
        <div>
          <div class="flex items-center gap-2.5">
            <span class="h-5 w-1 rounded-full bg-[#734bff]" aria-hidden="true"></span>
            <p class="text-[11px] font-bold tracking-[0.16em] text-violet-400 uppercase">
              A considered place to begin
            </p>
          </div>
          <h2 class="mt-2 text-3xl font-extrabold tracking-[-0.04em] text-white sm:text-4xl">
            Find a role that moves you forward.
          </h2>
          <p class="mt-2 max-w-2xl text-sm leading-6 text-slate-400">
            Explore how NextStep presents role expectations, compensation ranges, and readiness
            checklists before candidates apply.
          </p>
        </div>

        <RouterLink
          v-ripple
          to="/jobs"
          class="button button--outline button--sm self-start border-white/15 bg-white/5 text-slate-200 hover:bg-white/10 lg:self-auto"
        >
          <span>View all {{ store.opportunities.length }} sample roles</span>
          <ArrowRight class="size-3.5" />
        </RouterLink>
      </div>

      <div class="alert alert--warning mt-6 border border-amber-500/25 bg-amber-500/10 py-3">
        <span class="alert__indicator text-amber-300">
          <Info class="size-4" />
        </span>
        <div class="alert__content sm:flex-row sm:items-center sm:justify-between">
          <span class="text-xs text-amber-100">
            <strong>Illustrative preview data:</strong> These sample opportunities and fictional
            companies demonstrate layout and filtering only.
          </span>
          <span class="mt-1 shrink-0 text-xs font-semibold text-amber-300 sm:mt-0">
            Not live vacancies
          </span>
        </div>
      </div>

      <div class="mt-6 flex flex-wrap items-center gap-2" role="group" aria-label="Filter by role type">
        <button
          v-for="option in typeOptions"
          :key="option"
          v-ripple
          type="button"
          class="button button--sm"
          :class="
            activeType === option
              ? 'button--primary shadow-md shadow-[#734bff]/30'
              : 'button--outline border-white/15 bg-white/5 text-slate-300 hover:bg-white/10'
          "
          :aria-pressed="activeType === option"
          @click="selectType(option)"
        >
          {{ option }}
        </button>
      </div>

      <div v-if="store.isLoading" class="mt-6 grid gap-5 md:grid-cols-2 lg:grid-cols-3">
        <OpportunityCardSkeleton v-for="n in 6" :key="n" />
      </div>

      <div
        v-else-if="visibleOpportunities.length > 0"
        class="mt-6 grid gap-5 md:grid-cols-2 lg:grid-cols-3"
      >
        <OpportunityCard
          v-for="job in visibleOpportunities"
          :key="job.id"
          :opportunity="job"
          :saved="store.isSaved(job.id)"
          @select="store.openOpportunity"
          @toggle-save="store.toggleSaved"
        />
      </div>

      <div
        v-else
        class="mt-6 rounded-2xl border border-dashed border-white/15 bg-[#10101b] p-10 text-center"
      >
        <p class="text-sm font-semibold text-white">
          No sample {{ activeType.toLowerCase() }} listings in this preview batch
        </p>
        <p class="mt-1.5 text-xs text-slate-400">
          Switch back to all sample opportunities or explore the full discovery page.
        </p>
        <button
          v-ripple
          type="button"
          class="button button--outline button--sm mt-4 border-white/15 bg-white/5 text-slate-200"
          @click="selectType('All')"
        >
          <RotateCcw class="size-3.5" />
          <span>Show all sample roles</span>
        </button>
      </div>
    </div>
  </section>
</template>
