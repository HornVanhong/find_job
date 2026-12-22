<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import {
  ArrowRight,
  Bookmark,
  Building2,
  CheckCircle2,
  Flag,
  Info,
  MapPin,
  MessageCircle,
  Send,
  ShieldCheck,
  X,
} from 'lucide-vue-next'
import { ApiClientError, apiRequest } from '@/api/client'
import BaseBadge from '@/components/common/BaseBadge.vue'
import CompanyLogo from '@/components/common/CompanyLogo.vue'
import { useAuthStore } from '@/stores/auth'
import { useOpportunityStore } from '@/stores/opportunities'
import type { CompanySummary, Opportunity } from '@/types/opportunity'

interface Props {
  opportunity: Opportunity | null
  company: CompanySummary | null
  saved: boolean
}

const props = defineProps<Props>()
const authStore = useAuthStore()
const store = useOpportunityStore()
const isApplied = computed(() =>
  props.opportunity ? store.hasApplied(props.opportunity.id) : false,
)

const reportOpen = ref(false)
const reportReason = ref('Misleading details')
const reportDescription = ref('')
const reportError = ref('')

async function submitListingReport(): Promise<void> {
  if (!props.opportunity) return
  reportError.value = ''
  if (!authStore.isAuthenticated) {
    reportError.value = 'Please sign in first to submit a moderation report.'
    return
  }
  try {
    await apiRequest('/api/v1/reports', {
      method: 'POST',
      body: JSON.stringify({
        opportunityId: props.opportunity.id,
        reason: reportReason.value,
        description: reportDescription.value,
      }),
    })
    reportDescription.value = ''
    reportOpen.value = false
    store.showToast('Report submitted for admin review', 'emerald')
  } catch (err) {
    reportError.value = err instanceof ApiClientError ? err.message : 'Unable to submit report.'
  }
}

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
          <div class="flex min-w-0 items-start gap-3.5">
            <CompanyLogo
              :name="props.opportunity.companyName"
              :logo-url="props.opportunity.companyLogoUrl || props.company?.logoUrl"
              size-class="size-12 rounded-xl text-sm"
            />
            <div class="min-w-0">
              <div class="flex flex-wrap items-center gap-2">
                <BaseBadge v-if="props.opportunity.isSample" tone="amber">
                  Illustrative sample listing
                </BaseBadge>
                <BaseBadge v-if="props.opportunity.companyVerified" tone="emerald">
                  <ShieldCheck class="size-3" />
                  {{ props.opportunity.isSample ? 'Verified employer model' : 'Verified employer' }}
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
          <div
            v-if="props.opportunity.isSample"
            class="alert alert--accent border border-violet-500/25 bg-violet-500/10"
          >
            <span class="alert__indicator text-violet-300">
              <Info class="size-4" />
            </span>
            <p class="alert__description text-xs leading-relaxed text-slate-200">
              This is a sample opportunity preview designed to demonstrate NextStep's transparent
              role criteria and application flow. Click <strong>Apply for this role</strong> below
              to test submitting your CV in Phase 1 preview mode.
            </p>
          </div>

          <section
            v-if="props.opportunity.telegramUrl || props.opportunity.mapUrl"
            class="rounded-xl border border-sky-500/25 bg-sky-500/8 p-4"
          >
            <p class="text-xs font-bold text-white">Direct Contact &amp; Interview Location</p>
            <p class="mt-1 text-xs text-slate-300">
              Reach out to the hiring team directly or check the interview office location on Google Maps.
            </p>
            <div class="mt-3 flex flex-wrap gap-2.5">
              <a
                v-if="props.opportunity.telegramUrl"
                :href="props.opportunity.telegramUrl"
                target="_blank"
                rel="noopener noreferrer"
                class="button button--outline button--sm border-sky-400/40 bg-sky-500/15 text-xs font-semibold text-sky-200 hover:bg-sky-500/25"
              >
                <MessageCircle class="size-3.5 text-sky-300" />
                <span>Message on Telegram</span>
              </a>
              <a
                v-if="props.opportunity.mapUrl"
                :href="props.opportunity.mapUrl"
                target="_blank"
                rel="noopener noreferrer"
                class="button button--outline button--sm border-emerald-400/40 bg-emerald-500/15 text-xs font-semibold text-emerald-200 hover:bg-emerald-500/25"
              >
                <MapPin class="size-3.5 text-emerald-300" />
                <span>Open Interview Google Maps</span>
              </a>
            </div>
          </section>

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
              <a
                v-if="props.opportunity.mapUrl"
                :href="props.opportunity.mapUrl"
                target="_blank"
                rel="noopener noreferrer"
                class="mt-1 block text-xs font-medium text-emerald-300 underline-offset-2 hover:text-emerald-200 hover:underline"
              >
                Open interview Google Maps →
              </a>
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
              <span>
                {{ props.company.name }}
                <template v-if="props.opportunity.isSample">(Sample employer)</template>
              </span>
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
          <section
            v-if="reportOpen"
            class="rounded-xl border border-amber-500/30 bg-amber-500/10 p-4 space-y-3"
          >
            <p class="text-xs font-bold text-amber-200">Report suspicious or inaccurate listing</p>
            <p v-if="reportError" class="text-xs text-rose-300">{{ reportError }}</p>
            <input
              v-model="reportReason"
              type="text"
              placeholder="Reason"
              class="h-9 w-full rounded-lg border border-white/15 bg-[#0a0a13] px-3 text-xs text-white outline-none"
            />
            <textarea
              v-model="reportDescription"
              rows="2"
              placeholder="Describe the issue (at least 10 characters)..."
              class="w-full rounded-lg border border-white/15 bg-[#0a0a13] p-3 text-xs text-white outline-none"
            ></textarea>
            <div class="flex justify-end gap-2">
              <button type="button" class="button button--outline button--sm border-white/15 text-xs text-slate-300" @click="reportOpen = false">Cancel</button>
              <button type="button" class="button button--primary button--sm text-xs" @click="submitListingReport">Submit Report</button>
            </div>
          </section>
        </div>

        <div
          class="flex shrink-0 flex-wrap items-center justify-between gap-3 border-t border-white/10 bg-[#11111d] px-6 py-4"
        >
          <div class="flex flex-wrap items-center gap-2">
            <button
              v-ripple
              type="button"
              class="button button--outline button--sm border-white/15 bg-white/5 text-slate-200"
              @click="emit('toggle-save', props.opportunity.id)"
            >
              <Bookmark class="size-4" :class="{ 'fill-current text-violet-400': props.saved }" />
              <span>{{ props.saved ? 'Saved' : 'Save' }}</span>
            </button>

            <button
              type="button"
              class="button button--outline button--sm border-white/15 bg-white/5 text-slate-300 hover:text-amber-300"
              @click="reportOpen = !reportOpen"
            >
              <Flag class="size-3.5" />
              <span>Report</span>
            </button>

            <a
              v-if="props.opportunity.telegramUrl"
              :href="props.opportunity.telegramUrl"
              target="_blank"
              rel="noopener noreferrer"
              class="button button--outline button--sm border-sky-500/35 bg-sky-500/12 text-sky-200 hover:bg-sky-500/20"
            >
              <MessageCircle class="size-3.5 text-sky-400" />
              <span>Telegram HR</span>
            </a>
          </div>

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
