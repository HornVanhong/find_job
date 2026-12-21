<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ArrowRight, Building2, Flag, Lock, ShieldCheck } from 'lucide-vue-next'
import BaseBadge from '@/components/common/BaseBadge.vue'
import SpotlightCard from '@/components/aceternity/SpotlightCard.vue'
import { SAMPLE_COMPANIES, TRUST_PILLARS } from '@/data/opportunities'

const router = useRouter()

const pillarIcons = {
  'trust-verification': ShieldCheck,
  'trust-scam-protection': Flag,
  'trust-privacy': Lock,
} as const

function browseCompanyRoles(companyName: string): void {
  router.push({ path: '/jobs', query: { q: companyName } })
}
</script>

<template>
  <section id="trust" class="scroll-mt-20 bg-[#080810] py-16 lg:py-20">
    <div class="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
      <div class="max-w-2xl">
        <div class="flex items-center gap-2.5">
          <span class="h-5 w-1 rounded-full bg-emerald-500" aria-hidden="true"></span>
          <p class="text-xs font-bold tracking-wider text-emerald-400 uppercase">
            Company trust &amp; candidate protection
          </p>
        </div>
        <h2 class="mt-2.5 text-3xl font-bold tracking-tight text-white sm:text-4xl">
          Verified employers and safer hiring standards
        </h2>
        <p class="mt-3.5 text-base leading-7 text-slate-400">
          Trust is foundational for early-career talent. NextStep is architected around employer
          verification, transparent reporting, and private candidate document handling.
        </p>
      </div>

      <div class="mt-10 grid gap-5 md:grid-cols-3">
        <SpotlightCard
          v-for="pillar in TRUST_PILLARS"
          :key="pillar.id"
          as="article"
          class="card card--secondary border border-white/10 bg-[#10101b] p-6"
        >
          <div>
            <div
              class="grid size-10 place-items-center rounded-xl border border-emerald-500/30 bg-emerald-500/15 text-emerald-400"
            >
              <component
                :is="pillarIcons[pillar.id as keyof typeof pillarIcons] ?? ShieldCheck"
                class="size-5"
              />
            </div>
            <h3 class="mt-4 text-base font-bold text-white">{{ pillar.title }}</h3>
            <p class="mt-2 text-sm leading-6 text-slate-300">{{ pillar.description }}</p>
          </div>
          <p class="mt-4 border-t border-white/10 pt-3 text-[11px] font-medium text-slate-400">
            {{ pillar.detail }}
          </p>
        </SpotlightCard>
      </div>

      <div class="mt-12 rounded-2xl border border-white/10 bg-[#0d0d17] p-6 lg:p-8">
        <div class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <div>
            <div class="flex flex-wrap items-center gap-2">
              <h3 class="text-lg font-bold text-white">Sample verified employer profiles</h3>
              <BaseBadge tone="amber">Illustrative placeholders</BaseBadge>
            </div>
            <p class="mt-1 text-sm text-slate-400">
              Preview of how verified organizations and their compliance checks appear on NextStep.
            </p>
          </div>
          <RouterLink
            to="/jobs"
            class="inline-flex items-center gap-1.5 text-xs font-semibold text-violet-400 transition hover:text-violet-300"
          >
            <span>Inspect sample listings</span>
            <ArrowRight class="size-3.5" />
          </RouterLink>
        </div>

        <div class="mt-6 grid gap-4 md:grid-cols-2">
          <SpotlightCard
            v-for="company in SAMPLE_COMPANIES"
            :key="company.id"
            as="article"
            class="card card--default border border-white/10 bg-[#121220] p-5 transition hover:border-violet-400/35"
          >
            <div>
              <div class="flex items-start justify-between gap-3">
                <div class="flex items-center gap-3">
                  <div
                    class="grid size-10 shrink-0 place-items-center rounded-xl border border-violet-500/30 bg-violet-500/15 text-violet-300"
                  >
                    <Building2 class="size-4" />
                  </div>
                  <div>
                    <h4 class="text-sm font-bold text-white">{{ company.name }}</h4>
                    <p class="text-xs text-slate-400">
                      {{ company.industry }} · {{ company.location }}
                    </p>
                  </div>
                </div>
                <BaseBadge tone="emerald">
                  <ShieldCheck class="size-3" />
                  Verified sample
                </BaseBadge>
              </div>

              <p class="mt-3 text-xs leading-5 text-slate-300">
                {{ company.description }}
              </p>

              <div class="mt-4 flex flex-wrap gap-1.5">
                <span
                  v-for="check in company.verificationChecks"
                  :key="check"
                  class="rounded-md border border-white/10 bg-white/5 px-2 py-1 text-[11px] font-medium text-slate-300"
                >
                  {{ check }}
                </span>
              </div>
            </div>

            <div
              class="mt-4 flex items-center justify-between border-t border-white/10 pt-3.5 text-xs"
            >
              <span class="text-slate-400">{{ company.size }}</span>
              <button
                type="button"
                class="inline-flex items-center gap-1 font-semibold text-violet-400 transition hover:text-violet-300 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#734bff]"
                @click="browseCompanyRoles(company.name)"
              >
                <span>View {{ company.openRolesCount }} sample roles</span>
                <ArrowRight class="size-3.5" />
              </button>
            </div>
          </SpotlightCard>
        </div>
      </div>
    </div>
  </section>
</template>
