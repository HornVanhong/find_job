<script setup lang="ts">
import { computed } from 'vue'
import {
  ArrowRight,
  Bookmark,
  CheckCircle2,
  Clock,
  MapPin,
  MessageCircle,
  Send,
  ShieldCheck,
  Sparkles,
} from 'lucide-vue-next'
import SpotlightCard from '@/components/aceternity/SpotlightCard.vue'
import CompanyLogo from '@/components/common/CompanyLogo.vue'
import { useOpportunityStore } from '@/stores/opportunities'
import type { Opportunity } from '@/types/opportunity'

interface Props {
  opportunity: Opportunity
  saved?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  saved: false,
})

const store = useOpportunityStore()
const isApplied = computed(() => store.hasApplied(props.opportunity.id))

const emit = defineEmits<{
  (e: 'select', id: string): void
  (e: 'toggle-save', id: string): void
}>()

const themeAccent = computed(() => {
  const map: Record<string, { headerBg: string; avatar: string; stripe: string }> = {
    'comp-mekong-labs': {
      headerBg: 'from-[#1f1744]/90 via-[#151329] to-[#10101b]',
      avatar: 'border-violet-400/30 bg-[#734bff] text-white shadow-md shadow-[#734bff]/35',
      stripe: 'bg-gradient-to-r from-[#734bff] via-violet-400 to-indigo-400',
    },
    'comp-tonle-commerce': {
      headerBg: 'from-sky-950/70 via-[#121629] to-[#10101b]',
      avatar: 'border-sky-400/30 bg-sky-500 text-white shadow-md shadow-sky-500/30',
      stripe: 'bg-gradient-to-r from-sky-400 to-indigo-400',
    },
    'comp-khemera-studio': {
      headerBg: 'from-amber-950/55 via-[#1a1524] to-[#10101b]',
      avatar: 'border-amber-400/30 bg-amber-500 text-slate-950 shadow-md shadow-amber-500/30',
      stripe: 'bg-gradient-to-r from-amber-400 to-orange-400',
    },
    'comp-bayon-advisory': {
      headerBg: 'from-emerald-950/60 via-[#111c22] to-[#10101b]',
      avatar: 'border-emerald-400/30 bg-emerald-500 text-slate-950 shadow-md shadow-emerald-500/30',
      stripe: 'bg-gradient-to-r from-emerald-400 to-teal-400',
    },
  }
  return (
    map[props.opportunity.companyId] ?? {
      headerBg: 'from-[#1f1744]/90 via-[#151329] to-[#10101b]',
      avatar: 'border-violet-400/30 bg-[#734bff] text-white shadow-md shadow-[#734bff]/35',
      stripe: 'bg-gradient-to-r from-[#734bff] to-violet-400',
    }
  )
})

const extraSkillsCount = computed(() =>
  Math.max(0, props.opportunity.requiredSkills.length - 3),
)
</script>

<template>
  <SpotlightCard
    as="article"
    class="card card--default mui-paper group h-full !rounded-2xl border border-white/10 bg-[#10101b] p-5 transition-all duration-200 hover:-translate-y-1 hover:border-violet-400/45 sm:p-6"
  >
    <div class="flex flex-1 flex-col">
      <!-- Tinted Header Zone with Top Accent Stripe -->
      <div
        class="-mx-5 -mt-5 overflow-hidden border-b border-white/10 bg-gradient-to-br sm:-mx-6 sm:-mt-6"
        :class="themeAccent.headerBg"
      >
        <div
          class="h-[3px] w-full opacity-90 transition-opacity group-hover:opacity-100"
          :class="themeAccent.stripe"
          aria-hidden="true"
        ></div>
        <div class="px-5 pt-4 pb-4 sm:px-6">
          <div class="flex items-start justify-between gap-3">
            <div class="flex min-w-0 items-center gap-3">
              <CompanyLogo
                :name="props.opportunity.companyName"
                :logo-url="props.opportunity.companyLogoUrl"
                size-class="size-11 rounded-xl text-xs"
                :fallback-class="themeAccent.avatar"
              />
              <div class="min-w-0">
                <div class="flex items-center gap-1.5">
                  <span class="truncate text-[13px] font-bold text-white">
                    {{ props.opportunity.companyName }}
                  </span>
                  <span
                    v-if="props.opportunity.companyVerified"
                    class="inline-flex shrink-0 items-center gap-1 rounded-full border border-emerald-500/30 bg-emerald-500/15 px-2 py-0.5 text-[10px] font-semibold text-emerald-300"
                    title="Verified sample employer"
                  >
                    <ShieldCheck class="size-3 text-emerald-400" />
                    Verified
                  </span>
                </div>
                <p class="mt-0.5 truncate text-[11px] font-medium text-slate-400">
                  {{ props.opportunity.companyIndustry }}
                </p>
              </div>
            </div>

            <button
              v-ripple
              type="button"
              class="button button--icon-only button--sm shrink-0 !rounded-xl border border-white/12 bg-white/5 shadow-2xs"
              :class="
                props.saved
                  ? 'border-violet-400/40 bg-violet-500/20 text-violet-300'
                  : 'text-slate-400 hover:bg-white/10 hover:text-violet-300'
              "
              :aria-pressed="props.saved"
              :aria-label="props.saved ? 'Remove from saved opportunities' : 'Save opportunity'"
              @click="emit('toggle-save', props.opportunity.id)"
            >
              <Bookmark class="size-4" :class="{ 'fill-current': props.saved }" />
            </button>
          </div>
        </div>
      </div>

      <!-- Badges & Role Title -->
      <div class="mt-4 flex flex-wrap items-center gap-1.5">
        <span
          class="chip chip--sm chip--soft !rounded-lg px-2 py-0.5 text-[11px] font-semibold"
          :class="props.opportunity.type === 'Internship' ? 'chip--accent' : 'chip--default'"
        >
          <span class="chip__label">{{ props.opportunity.type }}</span>
        </span>
        <span class="chip chip--sm chip--default chip--soft !rounded-lg px-2 py-0.5 text-[11px]">
          <span class="chip__label">{{ props.opportunity.experienceLevel }}</span>
        </span>
        <span
          v-if="props.opportunity.featured"
          class="chip chip--sm chip--accent chip--soft !rounded-lg px-2 py-0.5 text-[11px] font-semibold"
        >
          <Sparkles class="size-3" />
          <span class="chip__label">Featured</span>
        </span>
      </div>

      <h3 class="mt-3 text-[18px] leading-snug font-bold tracking-tight text-white">
        <button
          type="button"
          class="text-left transition-colors group-hover:text-violet-300 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-violet-400"
          @click="emit('select', props.opportunity.id)"
        >
          {{ props.opportunity.title }}
        </button>
      </h3>

      <p class="mt-2 line-clamp-2 text-[13px] leading-relaxed text-slate-400">
        {{ props.opportunity.summary }}
      </p>

      <!-- Structured Inset Panel: Compensation, Location & Readiness Preview -->
      <div
        class="mt-4 rounded-xl border border-white/10 bg-[#0a0a13] p-3.5"
      >
        <div class="grid grid-cols-1 gap-2.5 sm:grid-cols-2 sm:gap-3">
          <div class="min-w-0">
            <p class="text-[10px] font-semibold tracking-wider text-slate-500 uppercase">
              Compensation
            </p>
            <p class="mt-0.5 truncate text-xs font-bold text-white tabular-nums sm:text-[13px]">
              {{ props.opportunity.salaryRange }}
            </p>
          </div>
          <div class="min-w-0 border-t border-white/10 pt-2.5 sm:border-t-0 sm:border-l sm:pt-0 sm:pl-3">
            <p class="text-[10px] font-semibold tracking-wider text-slate-500 uppercase">
              Location
            </p>
            <p class="mt-0.5 inline-flex max-w-full items-center gap-1 truncate text-xs font-semibold text-slate-200 sm:text-[13px]">
              <MapPin class="size-3.5 shrink-0 text-violet-400" />
              <span class="truncate">{{ props.opportunity.location }} · {{ props.opportunity.workMode }}</span>
            </p>
            <a
              v-if="props.opportunity.mapUrl"
              :href="props.opportunity.mapUrl"
              target="_blank"
              rel="noopener noreferrer"
              class="mt-1 inline-flex items-center gap-1 text-[11px] font-medium text-emerald-300 underline-offset-2 hover:text-emerald-200 hover:underline"
            >
              <span>Interview map →</span>
            </a>
          </div>
        </div>

        <div
          v-if="props.opportunity.readinessChecklist.length > 0"
          class="mt-3 flex items-start gap-2 border-t border-white/10 pt-2.5 text-[11px] leading-4 text-slate-300"
        >
          <CheckCircle2 class="mt-0.5 size-3.5 shrink-0 text-emerald-400" />
          <p class="line-clamp-1">
            <strong class="font-semibold text-white"
              >{{ props.opportunity.readinessChecklist.length }} readiness criteria:</strong
            >
            {{ props.opportunity.readinessChecklist[0] }}
          </p>
        </div>
      </div>

      <!-- Skills Row -->
      <div class="mt-3.5 flex flex-wrap items-center gap-1.5">
        <span
          v-for="skill in props.opportunity.requiredSkills.slice(0, 3)"
          :key="skill"
          class="rounded-lg border border-white/10 bg-white/[0.04] px-2.5 py-1 text-[11px] font-medium text-slate-200"
        >
          {{ skill }}
        </span>
        <span
          v-if="extraSkillsCount > 0"
          class="rounded-lg border border-white/10 bg-white/[0.06] px-2 py-1 text-[11px] font-semibold text-slate-300"
        >
          +{{ extraSkillsCount }}
        </span>
      </div>
    </div>

    <!-- Footer Action Bar -->
    <div class="mt-5 flex flex-wrap items-center justify-between gap-2.5 border-t border-white/10 pt-3.5">
      <span class="inline-flex min-w-0 items-center gap-1.5 truncate text-[11px] font-medium text-slate-400">
        <Clock class="size-3.5 shrink-0 text-slate-500" />
        <span class="truncate">{{ props.opportunity.deadline }}</span>
      </span>

      <div class="flex shrink-0 items-center gap-2">
        <a
          v-if="props.opportunity.telegramUrl"
          :href="props.opportunity.telegramUrl"
          target="_blank"
          rel="noopener noreferrer"
          class="button button--outline button--sm !rounded-xl border-sky-500/35 bg-sky-500/12 px-2.5 text-xs text-sky-200 hover:bg-sky-500/20"
          aria-label="Contact employer directly on Telegram"
          title="Message HR on Telegram"
        >
          <MessageCircle class="size-3.5 text-sky-400" />
          <span>Telegram</span>
        </a>

        <button
          type="button"
          class="button button--outline button--sm !rounded-xl border-white/15 bg-white/5 px-3 text-xs text-slate-200 hover:bg-white/10"
          @click="emit('select', props.opportunity.id)"
        >
          Details
        </button>

        <RouterLink
          v-if="isApplied"
          to="/applications"
          class="button button--sm !rounded-xl border border-emerald-500/35 bg-emerald-500/15 px-3 text-xs font-semibold text-emerald-300 hover:bg-emerald-500/25"
        >
          <CheckCircle2 class="size-3.5" />
          <span>Applied</span>
        </RouterLink>

        <button
          v-else
          v-ripple
          type="button"
          class="button button--primary button--sm !rounded-xl px-3.5 shadow-md shadow-[#734bff]/25"
          @click="store.openApplyModal(props.opportunity.id)"
        >
          <Send class="size-3.5" />
          <span>Apply Now</span>
          <ArrowRight class="size-3.5 transition-transform group-hover:translate-x-0.5" />
        </button>
      </div>
    </div>
  </SpotlightCard>
</template>
