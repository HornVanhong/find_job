<script setup lang="ts">
import { computed } from 'vue'
import {
  ArrowRight,
  Bookmark,
  Briefcase,
  Building2,
  CheckCircle2,
  Clock,
  Info,
  MapPin,
  MessageCircle,
  Send,
  ShieldCheck,
  Sparkles,
} from 'lucide-vue-next'
import BaseBadge from '@/components/common/BaseBadge.vue'
import CompanyLogo from '@/components/common/CompanyLogo.vue'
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
  (e: 'toggle-save', id: string): void
  (e: 'reset-filters'): void
}>()
</script>

<template>
  <section
    aria-label="Opportunity detail inspector"
    class="card card--default border border-white/12 bg-[#10101b] p-0"
  >
    <template v-if="props.opportunity">
      <!-- Inspector Header -->
      <div class="border-b border-white/10 p-6">
        <div class="flex items-start justify-between gap-4">
          <div class="flex min-w-0 items-start gap-3.5">
            <CompanyLogo
              :name="props.opportunity.companyName"
              :logo-url="props.opportunity.companyLogoUrl || props.company?.logoUrl"
              size-class="size-11 rounded-xl text-xs"
              fallback-class="border-violet-500/35 bg-violet-500/20 text-violet-200"
            />
            <div class="min-w-0">
              <div class="flex flex-wrap items-center gap-2">
                <span class="text-xs font-semibold text-slate-300">
                  {{ props.opportunity.companyName }}
                </span>
                <BaseBadge v-if="props.opportunity.companyVerified" tone="emerald">
                  <ShieldCheck class="size-3" />
                  {{ props.opportunity.isSample ? 'Verified sample' : 'Verified employer' }}
                </BaseBadge>
                <BaseBadge v-if="props.opportunity.isSample" tone="amber">
                  Illustrative preview
                </BaseBadge>
              </div>
              <h2 class="mt-1.5 text-xl font-bold tracking-tight text-white">
                {{ props.opportunity.title }}
              </h2>
            </div>
          </div>

          <button
            type="button"
            class="button button--sm shrink-0"
            :class="
              props.saved
                ? 'button--secondary border-[#734bff]/40 bg-[#734bff]/20 text-violet-200'
                : 'button--outline border-white/15 bg-white/5 text-slate-200 hover:bg-white/10'
            "
            :aria-pressed="props.saved"
            @click="emit('toggle-save', props.opportunity.id)"
          >
            <Bookmark class="size-3.5" :class="{ 'fill-current': props.saved }" />
            <span>{{ props.saved ? 'Saved' : 'Save role' }}</span>
          </button>
        </div>

        <div class="mt-5 grid grid-cols-3 gap-3 rounded-xl border border-white/10 bg-[#0a0a13] p-3.5">
          <div>
            <p class="text-[11px] font-medium text-slate-400">Type &amp; Level</p>
            <p class="mt-0.5 text-xs font-semibold text-white">
              {{ props.opportunity.type }} · {{ props.opportunity.experienceLevel }}
            </p>
          </div>
          <div>
            <p class="text-[11px] font-medium text-slate-400">Compensation</p>
            <p class="mt-0.5 inline-flex items-center gap-1 text-xs font-semibold text-emerald-300 tabular-nums">
              <Briefcase class="size-3.5 text-violet-400" />
              {{ props.opportunity.salaryRange }}
            </p>
          </div>
          <div>
            <p class="text-[11px] font-medium text-slate-400">Location</p>
            <p class="mt-0.5 inline-flex items-center gap-1 text-xs font-semibold text-slate-200">
              <MapPin class="size-3.5 text-slate-400" />
              {{ props.opportunity.location }} · {{ props.opportunity.workMode }}
            </p>
            <a
              v-if="props.opportunity.mapUrl"
              :href="props.opportunity.mapUrl"
              target="_blank"
              rel="noopener noreferrer"
              class="mt-1 inline-flex items-center gap-1 text-[11px] font-medium text-emerald-300 underline-offset-2 hover:text-emerald-200 hover:underline"
            >
              <span>Open interview Google Maps →</span>
            </a>
          </div>
        </div>
      </div>

      <!-- Inspector Body -->
      <div class="space-y-6 p-6">
        <div
          v-if="props.opportunity.isSample"
          class="alert alert--accent border border-violet-500/25 bg-violet-500/10 py-2.5"
        >
          <span class="alert__indicator text-violet-400">
            <Info class="size-4" />
          </span>
          <p class="alert__description text-xs leading-5 text-slate-300">
            <strong class="text-white">Phase 1 Preview:</strong> Sample listing illustrating NextStep's transparent
            role criteria and verified employer model. Use <strong>Apply for role</strong> below to
            test CV attachment and application tracking.
          </p>
        </div>

        <div
          v-if="props.opportunity.telegramUrl || props.opportunity.mapUrl"
          class="rounded-xl border border-sky-500/25 bg-sky-500/8 p-4"
        >
          <p class="text-xs font-bold text-white">Direct Contact &amp; Interview Location</p>
          <p class="mt-1 text-xs text-slate-300">
            Connect directly with the hiring team or open the interview venue pin in Google Maps.
          </p>
          <div class="mt-3 flex flex-wrap gap-2">
            <a
              v-if="props.opportunity.telegramUrl"
              :href="props.opportunity.telegramUrl"
              target="_blank"
              rel="noopener noreferrer"
              class="button button--outline button--sm border-sky-400/40 bg-sky-500/15 text-xs font-semibold text-sky-200 hover:bg-sky-500/25"
            >
              <MessageCircle class="size-3.5 text-sky-300" />
              <span>Contact on Telegram</span>
            </a>
            <a
              v-if="props.opportunity.mapUrl"
              :href="props.opportunity.mapUrl"
              target="_blank"
              rel="noopener noreferrer"
              class="button button--outline button--sm border-emerald-400/40 bg-emerald-500/15 text-xs font-semibold text-emerald-200 hover:bg-emerald-500/25"
            >
              <MapPin class="size-3.5 text-emerald-300" />
              <span>Interview Location Map</span>
            </a>
          </div>
        </div>

        <div>
          <h3 class="text-xs font-semibold tracking-wider text-slate-400 uppercase">
            Role overview
          </h3>
          <p class="mt-2 text-sm leading-6 text-slate-300">
            {{ props.opportunity.summary }}
          </p>
        </div>

        <div>
          <h3 class="text-xs font-semibold tracking-wider text-slate-400 uppercase">
            Key responsibilities
          </h3>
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
        </div>

        <div class="rounded-xl border border-white/10 bg-[#0a0a13] p-4">
          <div class="flex items-center justify-between gap-2">
            <h3 class="inline-flex items-center gap-1.5 text-xs font-semibold tracking-wider text-white uppercase">
              <Sparkles class="size-3.5 text-violet-400" />
              Prepare before applying
            </h3>
            <span class="text-[11px] font-medium text-violet-300">Transparent criteria</span>
          </div>

          <ul class="mt-3 space-y-2">
            <li
              v-for="check in props.opportunity.readinessChecklist"
              :key="check"
              class="flex items-start gap-2 text-xs leading-5 text-slate-300"
            >
              <CheckCircle2 class="mt-0.5 size-3.5 shrink-0 text-emerald-400" />
              <span>{{ check }}</span>
            </li>
          </ul>

          <div class="mt-4 flex flex-wrap gap-1.5 border-t border-white/10 pt-3">
            <span
              v-for="skill in props.opportunity.requiredSkills"
              :key="skill"
              class="chip chip--sm border border-white/10 bg-white/5 text-slate-200"
            >
              <span class="chip__label">{{ skill }}</span>
            </span>
          </div>
        </div>

        <div v-if="props.company" class="card card--default border border-white/10 bg-[#131322] p-4">
          <div class="flex items-center justify-between gap-2">
            <div class="flex items-center gap-2 text-xs font-semibold text-white">
              <Building2 class="size-4 text-slate-400" />
              <span>{{ props.company.name }}</span>
            </div>
            <span class="text-[11px] text-slate-400">{{ props.company.size }}</span>
          </div>
          <p class="mt-1.5 text-xs leading-5 text-slate-300">
            {{ props.company.description }}
          </p>
          <div class="mt-3 flex flex-wrap gap-1.5">
            <span
              v-for="check in props.company.verificationChecks"
              :key="check"
              class="chip chip--sm chip--success chip--soft gap-1 border border-emerald-500/25 bg-emerald-500/10 text-emerald-300"
            >
              <ShieldCheck class="size-3" />
              <span class="chip__label">{{ check }}</span>
            </span>
          </div>
        </div>
      </div>

      <!-- Inspector Footer Bar -->
      <div
        class="flex items-center justify-between gap-3 border-t border-white/10 bg-[#0a0a13] px-6 py-3.5 text-xs"
      >
        <span class="inline-flex items-center gap-1.5 text-slate-400">
          <Clock class="size-3.5 text-slate-500" />
          {{ props.opportunity.deadline }}
        </span>

        <div class="flex flex-wrap items-center gap-2">
          <a
            v-if="props.opportunity.telegramUrl"
            :href="props.opportunity.telegramUrl"
            target="_blank"
            rel="noopener noreferrer"
            class="button button--outline button--sm border-sky-500/35 bg-sky-500/12 text-sky-200 hover:bg-sky-500/20"
          >
            <MessageCircle class="size-3.5 text-sky-400" />
            <span>Contact on Telegram</span>
          </a>

          <RouterLink
            v-if="isApplied"
            to="/applications"
            class="button button--sm border border-emerald-500/35 bg-emerald-500/15 text-emerald-300 hover:bg-emerald-500/25"
          >
            <CheckCircle2 class="size-3.5" />
            <span>Applied · View Status</span>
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
            <span>Apply for role</span>
          </button>
        </div>
      </div>
    </template>

    <div v-else class="p-12 text-center">
      <p class="text-sm font-semibold text-white">No opportunity selected</p>
      <p class="mt-1.5 text-xs text-slate-400">
        Adjust your filters or reset to inspect sample opportunities in detail.
      </p>
      <button
        type="button"
        class="button button--outline button--sm mt-4 border-white/15 bg-white/5 text-slate-200 hover:bg-white/10"
        @click="emit('reset-filters')"
      >
        Reset filters
      </button>
    </div>
  </section>
</template>
