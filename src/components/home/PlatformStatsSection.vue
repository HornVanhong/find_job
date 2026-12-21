<script setup lang="ts">
import { Building2, Compass, GraduationCap, ShieldCheck } from 'lucide-vue-next'
import {
  CAREER_JOURNEY_STAGES,
  SAMPLE_COMPANIES,
  SAMPLE_OPPORTUNITIES,
  STUDENT_PATHWAYS,
} from '@/data/opportunities'

const highlights = [
  {
    icon: GraduationCap,
    value: `${STUDENT_PATHWAYS.length} Pathways`,
    label: 'Students & Graduates',
    detail: 'Internships & entry-level tracks',
  },
  {
    icon: Building2,
    value: `${SAMPLE_COMPANIES.length} Profiles`,
    label: 'Sample Employers',
    detail: 'Verified registration model',
  },
  {
    icon: ShieldCheck,
    value: `${SAMPLE_OPPORTUNITIES.length} Sample Roles`,
    label: 'Transparent Listings',
    detail: 'Pay & skill criteria shown upfront',
  },
  {
    icon: Compass,
    value: `${CAREER_JOURNEY_STAGES.length} Stages`,
    label: 'Career Growth Journey',
    detail: 'Discover to Get Hired',
  },
] as const
</script>

<template>
  <section
    aria-label="Platform highlights"
    class="border-b border-white/10 bg-[#0b0b15] py-6"
  >
    <div class="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
      <div
        class="card card--default grid divide-y divide-white/10 overflow-hidden border border-white/12 bg-[#11111e] p-2 sm:grid-cols-2 sm:divide-y-0 lg:grid-cols-4 lg:divide-x lg:p-3"
      >
        <div
          v-for="item in highlights"
          :key="item.label"
          class="flex items-center gap-3.5 px-3 py-4 sm:px-4"
        >
          <div
            class="grid size-11 shrink-0 place-items-center rounded-xl border border-violet-500/25 bg-violet-500/15 text-violet-300"
            aria-hidden="true"
          >
            <component :is="item.icon" class="size-5" />
          </div>
          <div class="min-w-0">
            <p class="text-base font-bold tracking-tight text-white tabular-nums">
              {{ item.value }}
            </p>
            <p class="truncate text-xs font-semibold text-slate-300">{{ item.label }}</p>
            <p class="truncate text-[11px] text-slate-500">{{ item.detail }}</p>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>
