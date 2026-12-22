<script setup lang="ts">
import { computed, ref } from 'vue'
import {
  ArrowLeft,
  ArrowRight,
  Bookmark,
  Briefcase,
  CheckCircle2,
  ChevronDown,
  Clock,
  FileText,
  Info,
  MapPin,
  RotateCcw,
  Send,
  ShieldCheck,
  Sparkles,
  Trash2,
} from 'lucide-vue-next'
import BackgroundBeams from '@/components/aceternity/BackgroundBeams.vue'
import AppFooter from '@/components/common/AppFooter.vue'
import AppNavbar from '@/components/common/AppNavbar.vue'
import BaseBadge from '@/components/common/BaseBadge.vue'
import OpportunityDetailModal from '@/components/common/OpportunityDetailModal.vue'
import { useAuthStore } from '@/stores/auth'
import { useOpportunityStore } from '@/stores/opportunities'
import type { ApplicationStatus, BadgeTone, Opportunity } from '@/types/opportunity'
import { formatFileSize } from '@/utils/applicationValidation'

const authStore = useAuthStore()
const store = useOpportunityStore()

const statusFilter = ref<'all' | ApplicationStatus>('all')
const quickApplyId = ref<string>(store.opportunities[0]?.id ?? '')
const expandedTimelines = ref<Record<string, boolean>>({})

const statusLabels: Record<ApplicationStatus, string> = {
  submitted: 'Submitted',
  in_review: 'In Review',
  interview: 'Interview',
  hired: 'Hired',
  rejected: 'Not Selected',
  withdrawn: 'Withdrawn',
}

const statusTones: Record<ApplicationStatus, BadgeTone> = {
  submitted: 'indigo',
  in_review: 'amber',
  interview: 'emerald',
  hired: 'emerald',
  rejected: 'neutral',
  withdrawn: 'neutral',
}

const filterOptions: { value: 'all' | ApplicationStatus; label: string }[] = [
  { value: 'all', label: 'All' },
  { value: 'submitted', label: 'Submitted' },
  { value: 'in_review', label: 'In Review' },
  { value: 'interview', label: 'Interview' },
  { value: 'withdrawn', label: 'Withdrawn' },
]

const filteredApplications = computed(() => {
  if (statusFilter.value === 'all') return store.applications
  return store.applications.filter((app) => app.status === statusFilter.value)
})

const inReviewOrInterviewCount = computed(
  () =>
    store.applications.filter(
      (app) => app.status === 'in_review' || app.status === 'interview',
    ).length,
)

const savedNotAppliedOpportunities = computed(() =>
  store.opportunities.filter(
    (opp) => store.isSaved(opp.id) && !store.hasApplied(opp.id),
  ),
)

function findOpportunity(id: string): Opportunity | undefined {
  return store.opportunities.find((opp) => opp.id === id)
}

function formatDateLabel(isoString: string): string {
  try {
    return new Intl.DateTimeFormat('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    }).format(new Date(isoString))
  } catch {
    return isoString
  }
}

function stageStepIndex(status: ApplicationStatus): number {
  if (status === 'submitted') return 1
  if (status === 'in_review') return 2
  if (status === 'interview') return 3
  return 0
}

function toggleTimeline(appId: string): void {
  expandedTimelines.value = {
    ...expandedTimelines.value,
    [appId]: !expandedTimelines.value[appId],
  }
}

function handleQuickApply(): void {
  if (!quickApplyId.value) return
  store.openApplyModal(quickApplyId.value)
}
</script>

<template>
  <div class="flex min-h-screen flex-col bg-[#07070d] text-slate-100">
    <AppNavbar />

    <main class="flex-1">
      <!-- Header -->
      <section class="bg-hero-lavender relative overflow-hidden border-b border-white/10 py-12 sm:py-16">
        <BackgroundBeams />
        <div class="relative mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div class="flex flex-wrap items-center justify-between gap-4">
            <RouterLink
              to="/jobs"
              class="inline-flex items-center gap-1.5 text-xs font-semibold text-violet-400 transition hover:text-violet-300"
            >
              <ArrowLeft class="size-3.5" />
              <span>Explore opportunities</span>
            </RouterLink>

            <RouterLink
              to="/cv"
              class="button button--outline button--sm border-white/15 bg-[#121220] text-xs text-slate-200 hover:bg-white/10"
            >
              <FileText class="size-3.5 text-violet-400" />
              <span>{{ store.savedCv ? `My CV: ${store.savedCv.originalName}` : 'Upload / Preview My CV' }}</span>
            </RouterLink>
          </div>

          <div class="mt-4 flex flex-col gap-6 lg:flex-row lg:items-end lg:justify-between">
            <div class="max-w-2xl">
              <div
                class="inline-flex items-center gap-2 rounded-full border border-violet-500/30 bg-[#121222]/90 px-3 py-1 text-xs font-semibold text-violet-300"
              >
                <Briefcase class="size-3.5" />
                <span>Apply &amp; Track Workspace</span>
              </div>
              <h1 class="mt-4 text-4xl font-extrabold tracking-[-0.05em] text-white sm:text-5xl">
                Job applications &amp; status tracking
              </h1>
              <p class="mt-2.5 text-sm leading-6 text-slate-300 sm:text-base">
                Submit a structured preview application with your CV and track every status
                milestone from Submitted through Interview in one transparent timeline.
              </p>
            </div>

            <!-- Summary Metrics -->
            <div class="grid grid-cols-3 gap-3 sm:min-w-[360px]">
              <div class="rounded-2xl border border-white/12 bg-[#10101c]/95 p-4">
                <p class="text-[11px] font-medium text-slate-400">Active</p>
                <p class="mt-1 text-2xl font-extrabold text-white tabular-nums">
                  {{ store.activeApplicationCount }}
                </p>
              </div>
              <div class="rounded-2xl border border-white/12 bg-[#10101c]/95 p-4">
                <p class="text-[11px] font-medium text-slate-400">In Review</p>
                <p class="mt-1 text-2xl font-extrabold text-violet-300 tabular-nums">
                  {{ inReviewOrInterviewCount }}
                </p>
              </div>
              <div class="rounded-2xl border border-white/12 bg-[#10101c]/95 p-4">
                <p class="text-[11px] font-medium text-slate-400">Saved</p>
                <p class="mt-1 text-2xl font-extrabold text-emerald-300 tabular-nums">
                  {{ store.savedCount }}
                </p>
              </div>
            </div>
          </div>

          <!-- Quick Apply Bar -->
          <div
            class="mui-paper mt-8 rounded-2xl border border-white/12 bg-[#10101c]/95 p-4 backdrop-blur-md"
          >
            <div class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
              <div>
                <p class="text-xs font-bold text-white">Apply to a sample role directly</p>
                <p class="text-[11px] text-slate-400">
                  Pick any Cambodian internship or entry-level sample opportunity to launch the
                  application form.
                </p>
              </div>
              <div class="flex flex-col gap-2.5 sm:flex-row sm:items-center">
                <label class="mui-field h-12 min-w-0 flex-1 px-3 sm:max-w-sm sm:min-w-72">
                  <span class="mui-field-label">Select opportunity</span>
                  <select
                    v-model="quickApplyId"
                    class="w-full cursor-pointer truncate bg-transparent pt-0.5 text-xs font-semibold text-white outline-none [&>option]:bg-[#121220] [&>option]:text-slate-100"
                  >
                    <option v-for="opp in store.opportunities" :key="opp.id" :value="opp.id">
                      {{ opp.title }} — {{ opp.companyName }}
                    </option>
                  </select>
                </label>
                <button
                  v-ripple
                  type="button"
                  class="button button--primary h-11 shrink-0 !rounded-xl px-4 text-xs shadow-[0_6px_20px_rgba(115,75,255,0.4)]"
                  @click="handleQuickApply"
                >
                  <Send class="size-3.5" />
                  <span>Open Application Form</span>
                </button>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- Workspace Content -->
      <section class="bg-[#080810] py-10 sm:py-14">
        <div class="mx-auto max-w-7xl space-y-8 px-4 sm:px-6 lg:px-8">
          <div
            v-if="authStore.isCandidate"
            class="alert alert--success border border-emerald-500/25 bg-emerald-500/10 py-3"
          >
            <span class="alert__indicator text-emerald-300">
              <CheckCircle2 class="size-4" />
            </span>
            <p class="alert__description text-xs leading-5 text-emerald-100">
              <strong>Live Account Sync Active:</strong> Your applications, attached CVs, and
              employer stage updates are persisted on the NextStep Spring Boot API.
            </p>
          </div>
          <div
            v-else
            class="alert alert--warning border border-amber-500/25 bg-amber-500/10 py-3"
          >
            <span class="alert__indicator text-amber-300">
              <Info class="size-4" />
            </span>
            <p class="alert__description text-xs leading-5 text-amber-100">
              <strong>Guest Preview Mode:</strong> Sign in at
              <RouterLink to="/auth" class="underline hover:text-white">/auth</RouterLink>
              to persist applications and private CVs in the backend database.
            </p>
          </div>

          <!-- Status Filter Pills -->
          <div class="flex flex-wrap items-center justify-between gap-3">
            <div class="flex flex-wrap items-center gap-2" role="group" aria-label="Filter applications by status">
              <button
                v-for="option in filterOptions"
                :key="option.value"
                v-ripple
                type="button"
                class="button button--sm text-xs"
                :class="
                  statusFilter === option.value
                    ? 'button--primary shadow-md shadow-[#734bff]/30'
                    : 'button--outline border-white/15 bg-white/5 text-slate-300 hover:bg-white/10'
                "
                :aria-pressed="statusFilter === option.value"
                @click="statusFilter = option.value"
              >
                {{ option.label }}
              </button>
            </div>

            <span class="text-xs font-medium text-slate-400">
              Showing {{ filteredApplications.length }}
              {{ filteredApplications.length === 1 ? 'application' : 'applications' }}
            </span>
          </div>

          <!-- Empty State -->
          <div
            v-if="filteredApplications.length === 0"
            class="rounded-2xl border border-dashed border-white/15 bg-[#10101b] p-10 text-center sm:p-14"
          >
            <div
              class="mx-auto grid size-12 place-items-center rounded-2xl border border-violet-500/30 bg-violet-500/15 text-violet-300"
            >
              <Briefcase class="size-6" />
            </div>
            <h2 class="mt-4 text-lg font-bold text-white">
              {{
                store.applications.length === 0
                  ? 'No applications submitted yet'
                  : 'No applications match this status filter'
              }}
            </h2>
            <p class="mx-auto mt-2 max-w-md text-xs leading-5 text-slate-400">
              {{
                store.applications.length === 0
                  ? 'Choose a role from Opportunities or use the Quick Apply bar above to test submitting your CV and tracking progress.'
                  : 'Switch back to All applications or apply to another sample opportunity.'
              }}
            </p>
            <div class="mt-6 flex flex-wrap items-center justify-center gap-3">
              <RouterLink to="/jobs" class="button button--primary button--sm">
                <span>Browse sample roles</span>
                <ArrowRight class="size-3.5" />
              </RouterLink>
              <button
                v-if="statusFilter !== 'all'"
                type="button"
                class="button button--outline button--sm border-white/15 bg-white/5 text-slate-200"
                @click="statusFilter = 'all'"
              >
                <RotateCcw class="size-3.5" />
                <span>Show all</span>
              </button>
            </div>
          </div>

          <!-- Applications List -->
          <div v-else class="space-y-4">
            <article
              v-for="app in filteredApplications"
              :key="app.id"
              class="card card--default overflow-hidden border border-white/12 bg-[#10101b] p-0"
            >
              <div class="p-5 sm:p-6">
                <div class="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
                  <div class="min-w-0">
                    <div class="flex flex-wrap items-center gap-2">
                      <BaseBadge :tone="statusTones[app.status]">
                        {{ statusLabels[app.status] }}
                      </BaseBadge>
                      <span class="text-xs font-semibold text-slate-300">
                        {{ findOpportunity(app.opportunityId)?.companyName ?? 'Sample Employer' }}
                      </span>
                      <span
                        v-if="findOpportunity(app.opportunityId)?.companyVerified"
                        class="inline-flex items-center gap-1 text-[11px] font-semibold text-emerald-400"
                      >
                        <ShieldCheck class="size-3" />
                        Verified sample
                      </span>
                    </div>

                    <h2 class="mt-2 text-lg font-bold text-white sm:text-xl">
                      {{ findOpportunity(app.opportunityId)?.title ?? app.opportunityId }}
                    </h2>

                    <div class="mt-2 flex flex-wrap items-center gap-3 text-xs text-slate-400">
                      <span class="inline-flex items-center gap-1">
                        <MapPin class="size-3.5 text-violet-400" />
                        {{ findOpportunity(app.opportunityId)?.location ?? app.location }}
                      </span>
                      <span class="inline-flex items-center gap-1">
                        <Clock class="size-3.5 text-slate-500" />
                        Applied {{ formatDateLabel(app.appliedAt) }}
                      </span>
                      <span class="inline-flex items-center gap-1 text-slate-300">
                        <FileText class="size-3.5 text-emerald-400" />
                        {{ app.cvDocument.originalName }} ({{
                          formatFileSize(app.cvDocument.sizeBytes)
                        }})
                      </span>
                    </div>
                  </div>

                  <div class="flex flex-wrap items-center gap-2">
                    <button
                      v-if="!authStore.isCandidate && (app.status === 'submitted' || app.status === 'in_review')"
                      v-ripple
                      type="button"
                      class="button button--outline button--sm border-violet-500/35 bg-violet-500/15 text-xs text-violet-200 hover:bg-violet-500/25"
                      @click="store.advancePreviewStage(app.id)"
                    >
                      <Sparkles class="size-3.5" />
                      <span>
                        {{
                          app.status === 'submitted'
                            ? 'Simulate Review Stage'
                            : 'Simulate Interview Stage'
                        }}
                      </span>
                    </button>

                    <button
                      v-if="findOpportunity(app.opportunityId)"
                      type="button"
                      class="button button--outline button--sm border-white/15 bg-white/5 text-xs text-slate-200 hover:bg-white/10"
                      @click="store.openOpportunity(app.opportunityId)"
                    >
                      Inspect Role
                    </button>

                    <button
                      v-if="app.status !== 'withdrawn'"
                      type="button"
                      class="button button--outline button--sm border-white/15 bg-white/5 text-xs text-slate-300 hover:border-rose-500/40 hover:text-rose-300"
                      @click="store.withdrawApplication(app.id)"
                    >
                      <Trash2 class="size-3.5" />
                      <span>Withdraw</span>
                    </button>

                    <button
                      v-else
                      type="button"
                      class="button button--primary button--sm text-xs"
                      @click="store.openApplyModal(app.opportunityId)"
                    >
                      <Send class="size-3.5" />
                      <span>Re-apply</span>
                    </button>
                  </div>
                </div>

                <!-- 3-Step Pipeline Indicator -->
                <div
                  v-if="app.status !== 'withdrawn'"
                  class="mt-5 grid grid-cols-3 gap-2 rounded-xl border border-white/10 bg-[#0a0a13] p-3"
                >
                  <div
                    v-for="(stepLabel, idx) in ['Submitted', 'Employer Review', 'Interview']"
                    :key="stepLabel"
                    class="flex items-center gap-2 text-xs"
                  >
                    <span
                      class="grid size-5 shrink-0 place-items-center rounded-full text-[10px] font-bold"
                      :class="
                        stageStepIndex(app.status) >= idx + 1
                          ? 'bg-[#734bff] text-white'
                          : 'border border-white/15 bg-white/5 text-slate-500'
                      "
                    >
                      <CheckCircle2 v-if="stageStepIndex(app.status) >= idx + 1" class="size-3" />
                      <span v-else>{{ idx + 1 }}</span>
                    </span>
                    <span
                      :class="
                        stageStepIndex(app.status) >= idx + 1
                          ? 'font-semibold text-white'
                          : 'text-slate-500'
                      "
                    >
                      {{ stepLabel }}
                    </span>
                  </div>
                </div>

                <!-- Applicant Metadata + Cover Note -->
                <div class="mt-4 flex flex-wrap items-center gap-3 text-xs text-slate-400">
                  <span>
                    Candidate: <strong class="text-slate-200">{{ app.fullName }}</strong> ({{
                      app.email
                    }}
                    · {{ app.phone }})
                  </span>
                  <span v-if="app.confirmedChecklistItems.length > 0" class="text-emerald-300">
                    · {{ app.confirmedChecklistItems.length }} readiness criteria confirmed
                  </span>
                  <a
                    v-if="app.portfolioUrl"
                    :href="app.portfolioUrl"
                    target="_blank"
                    rel="noopener noreferrer"
                    class="font-semibold text-violet-400 hover:text-violet-300"
                  >
                    Portfolio link →
                  </a>
                </div>

                <p
                  v-if="app.coverLetter"
                  class="mt-3 rounded-xl border border-white/10 bg-[#0a0a13] px-3.5 py-2.5 text-xs leading-5 text-slate-300"
                >
                  “{{ app.coverLetter }}”
                </p>

                <!-- Event Timeline Toggle -->
                <div class="mt-4 border-t border-white/10 pt-3">
                  <button
                    type="button"
                    class="inline-flex items-center gap-1.5 text-xs font-semibold text-violet-300 hover:text-violet-200"
                    :aria-expanded="Boolean(expandedTimelines[app.id])"
                    @click="toggleTimeline(app.id)"
                  >
                    <ChevronDown
                      class="size-3.5 transition-transform"
                      :class="{ 'rotate-180': expandedTimelines[app.id] }"
                    />
                    <span>Application timeline ({{ app.events.length }} events)</span>
                  </button>

                  <ol v-if="expandedTimelines[app.id]" class="mt-3 space-y-2 pl-1">
                    <li
                      v-for="event in app.events"
                      :key="event.id"
                      class="flex flex-wrap items-center justify-between gap-2 rounded-lg border border-white/10 bg-[#0a0a13] px-3 py-2 text-xs"
                    >
                      <span class="font-medium text-slate-200">{{ event.note }}</span>
                      <span class="text-[11px] text-slate-400">{{
                        formatDateLabel(event.createdAt)
                      }}</span>
                    </li>
                  </ol>
                </div>
              </div>
            </article>
          </div>

          <!-- Saved Roles Ready to Apply -->
          <div
            v-if="savedNotAppliedOpportunities.length > 0"
            class="rounded-2xl border border-white/10 bg-[#10101b] p-6"
          >
            <div class="flex items-center justify-between gap-3">
              <div>
                <h2 class="inline-flex items-center gap-2 text-base font-bold text-white">
                  <Bookmark class="size-4 text-violet-400" />
                  <span>Shortlisted roles ready for application</span>
                </h2>
                <p class="mt-1 text-xs text-slate-400">
                  Roles you bookmarked earlier that you have not applied to yet.
                </p>
              </div>
              <RouterLink to="/jobs?saved=1" class="text-xs font-semibold text-violet-400 hover:text-violet-300">
                View shortlist →
              </RouterLink>
            </div>

            <div class="mt-4 grid gap-3 md:grid-cols-2">
              <div
                v-for="savedRole in savedNotAppliedOpportunities"
                :key="savedRole.id"
                class="flex items-center justify-between gap-3 rounded-xl border border-white/10 bg-[#0a0a13] p-3.5"
              >
                <div class="min-w-0">
                  <p class="truncate text-sm font-bold text-white">{{ savedRole.title }}</p>
                  <p class="truncate text-xs text-slate-400">
                    {{ savedRole.companyName }} · {{ savedRole.salaryRange }}
                  </p>
                </div>
                <button
                  v-ripple
                  type="button"
                  class="button button--primary button--sm shrink-0 text-xs"
                  @click="store.openApplyModal(savedRole.id)"
                >
                  Apply Now
                </button>
              </div>
            </div>
          </div>
        </div>
      </section>
    </main>

    <AppFooter />

    <OpportunityDetailModal
      :opportunity="store.selectedOpportunity"
      :company="store.selectedCompany"
      :saved="store.selectedOpportunity ? store.isSaved(store.selectedOpportunity.id) : false"
      @close="store.closeOpportunity"
      @toggle-save="store.toggleSaved"
    />
  </div>
</template>
