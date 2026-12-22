<script setup lang="ts">
import { computed, onMounted, onUnmounted } from 'vue'
import {
  ArrowRight,
  Bookmark,
  Building2,
  CheckCircle2,
  Info,
  MapPin,
  Send,
  ShieldCheck,
  X,
} from 'lucide-vue-next'
import BaseBadge from '@/components/common/BaseBadge.vue'
import { useOpportunityStore } from '@/stores/opportunities'
import type { CompanySummary, Opportunity } from '@/types/opportunity'

interface Props {
  opportunity: Opportunity | null
  company: CompanySummary | null
  saved: boolean
}

const props = defineProps<Props>()
const store = useOpportunityStore()
const isApplied = computed(() =>
  props.opportunity ? store.hasApplied(props.opportunity.id) : false,
)

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'toggle-save', id: string): void
}>()

function handleKeydown(event: KeyboardEvent): void {
  if (event.key === 'Escape' && props.opportunity) {
    emit('close')
  }
}

onMounted(() => {
  window.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeydown)
})
</script>

<template>
  <Teleport to="body">
    <div
      v-if="props.opportunity"
      class="modal__backdrop modal__backdrop--blur p-4 sm:p-6"
      data-entering="true"
      role="dialog"
      aria-modal="true"
      :aria-labelledby="`opportunity-modal-title-${props.opportunity.id}`"
      @click.self="emit('close')"
    >
      <div
        class="modal__dialog flex max-h-[calc(100dvh-2rem)] w-full max-w-2xl flex-col overflow-hidden rounded-2xl border border-white/15 bg-[#11111d] p-0 shadow-[0_24px_80px_rgba(0,0,0,0.8)] sm:max-h-[calc(100dvh-4rem)]"
      >
        <div
          class="flex shrink-0 items-start justify-between gap-4 border-b border-white/10 bg-[#11111d] px-6 py-4 sm:py-5"
        >
          <div>
            <div class="flex flex-wrap items-center gap-2">
              <BaseBadge tone="amber">Illustrative sample listing</BaseBadge>
              <BaseBadge v-if="props.opportunity.companyVerified" tone="emerald">
                <ShieldCheck class="size-3" />
                Verified employer model
              </BaseBadge>
            </div>
            <h2
              :id="`opportunity-modal-title-${props.opportunity.id}`"
              class="modal__heading mt-2.5 text-xl font-bold tracking-tight text-white"
            >
              {{ props.opportunity.title }}
            </h2>
            <p class="mt-1 text-sm text-slate-400">
              {{ props.opportunity.companyName }} · {{ props.opportunity.location }} ({{
                props.opportunity.workMode
              }})
            </p>
          </div>

          <button
            type="button"
            class="button button--outline button--icon-only button--sm shrink-0 border-white/15 bg-white/5 text-slate-300"
            aria-label="Close opportunity details"
            @click="emit('close')"
          >
            <X class="size-4" />
          </button>
        </div>

        <div class="min-h-0 flex-1 space-y-6 overflow-y-auto px-6 py-6">
          <div class="alert alert--accent border border-violet-500/25 bg-violet-500/10">
            <span class="alert__indicator text-violet-300">
              <Info class="size-4" />
            </span>
            <p class="alert__description text-xs leading-relaxed text-slate-200">
              This is a sample opportunity preview designed to demonstrate NextStep's transparent
              role criteria and application flow. Click <strong>Apply for this role</strong> below
              to test submitting your CV in Phase 1 preview mode.
            </p>
          </div>

          <div class="grid gap-3 rounded-xl border border-white/10 bg-[#0a0a13] p-4 sm:grid-cols-3">
            <div>
              <p class="text-[11px] font-medium text-slate-400 uppercase">Opportunity type</p>
              <p class="mt-1 text-sm font-semibold text-white">
                {{ props.opportunity.type }} · {{ props.opportunity.experienceLevel }}
              </p>
            </div>
            <div>
              <p class="text-[11px] font-medium text-slate-400 uppercase">Compensation</p>
              <p class="mt-1 text-sm font-semibold text-white tabular-nums">
                {{ props.opportunity.salaryRange }}
              </p>
            </div>
            <div>
              <p class="text-[11px] font-medium text-slate-400 uppercase">Location &amp; Mode</p>
              <p class="mt-1 inline-flex items-center gap-1 text-sm font-semibold text-white">
                <MapPin class="size-3.5 text-violet-400" />
                {{ props.opportunity.location }} · {{ props.opportunity.workMode }}
              </p>
            </div>
          </div>

          <section>
            <h3 class="text-sm font-semibold text-white">Role overview</h3>
            <p class="mt-2 text-sm leading-6 text-slate-300">
              {{ props.opportunity.summary }}
            </p>
          </section>

          <section>
            <h3 class="text-sm font-semibold text-white">Key responsibilities</h3>
            <ul class="mt-2.5 space-y-2 text-sm text-slate-300">
              <li
                v-for="item in props.opportunity.responsibilities"
                :key="item"
                class="flex items-start gap-2.5"
              >
                <span class="mt-2 size-1.5 shrink-0 rounded-full bg-violet-400"></span>
                <span>{{ item }}</span>
              </li>
            </ul>
          </section>

          <section class="rounded-xl border border-white/10 bg-[#0a0a13] p-4">
            <div class="flex items-center justify-between gap-2">
              <h3 class="text-sm font-semibold text-white">Prepare before applying</h3>
              <span class="text-xs font-medium text-violet-300">Transparent readiness</span>
            </div>
            <ul class="mt-3 space-y-2">
              <li
                v-for="check in props.opportunity.readinessChecklist"
                :key="check"
                class="flex items-start gap-2 text-sm text-slate-200"
              >
                <CheckCircle2 class="mt-0.5 size-4 shrink-0 text-emerald-400" />
                <span>{{ check }}</span>
              </li>
            </ul>
            <div class="mt-4 flex flex-wrap gap-1.5 border-t border-white/10 pt-3">
              <span
                v-for="skill in props.opportunity.requiredSkills"
                :key="skill"
                class="rounded-md border border-white/10 bg-white/5 px-2.5 py-1 text-xs font-medium text-slate-200"
              >
                {{ skill }}
              </span>
            </div>
          </section>

          <section
            v-if="props.company"
            class="rounded-xl border border-white/10 bg-white/[0.03] p-4"
          >
            <div class="flex items-center gap-2 text-sm font-semibold text-white">
              <Building2 class="size-4 text-slate-400" />
              <span>{{ props.company.name }} (Sample employer)</span>
            </div>
            <p class="mt-1.5 text-xs leading-5 text-slate-400">
              {{ props.company.description }}
            </p>
            <div class="mt-3 flex flex-wrap gap-2">
              <span
                v-for="check in props.company.verificationChecks"
                :key="check"
                class="inline-flex items-center gap-1 rounded-md border border-emerald-500/25 bg-emerald-500/12 px-2 py-0.5 text-[11px] font-medium text-emerald-300"
              >
                <ShieldCheck class="size-3 text-emerald-400" />
                {{ check }}
              </span>
            </div>
          </section>
        </div>

        <div
          class="flex shrink-0 flex-wrap items-center justify-between gap-3 border-t border-white/10 bg-[#11111d] px-6 py-4"
        >
          <button
            v-ripple
            type="button"
            class="button button--outline button--sm border-white/15 bg-white/5 text-slate-200"
            @click="emit('toggle-save', props.opportunity.id)"
          >
            <Bookmark class="size-4" :class="{ 'fill-current text-violet-400': props.saved }" />
            <span>{{ props.saved ? 'Saved to shortlist' : 'Save opportunity' }}</span>
          </button>

          <div class="flex flex-wrap items-center gap-2.5">
            <button
              type="button"
              class="button button--outline button--sm border-white/15 bg-white/5 text-slate-200 hover:bg-white/10"
              @click="emit('close')"
            >
              Close
            </button>

            <RouterLink
              v-if="isApplied"
              to="/applications"
              class="button button--sm border border-emerald-500/35 bg-emerald-500/15 text-emerald-300 hover:bg-emerald-500/25"
              @click="emit('close')"
            >
              <CheckCircle2 class="size-3.5" />
              <span>Applied · Track Status</span>
              <ArrowRight class="size-3.5" />
            </RouterLink>

            <button
              v-else
              v-ripple
              type="button"
              class="button button--primary button--sm shadow-md shadow-[#734bff]/30"
              @click="store.openApplyModal(props.opportunity.id)"
            >
              <Send class="size-3.5" />
              <span>Apply for this role</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </Teleport>
</template>
