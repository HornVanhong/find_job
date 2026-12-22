<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ArrowRight, CheckCircle2, Flag, ShieldCheck, XCircle } from 'lucide-vue-next'
import BackgroundBeams from '@/components/aceternity/BackgroundBeams.vue'
import AppFooter from '@/components/common/AppFooter.vue'
import AppNavbar from '@/components/common/AppNavbar.vue'
import BaseBadge from '@/components/common/BaseBadge.vue'
import CompanyLogo from '@/components/common/CompanyLogo.vue'
import { ApiClientError, apiRequest } from '@/api/client'
import { useAuthStore } from '@/stores/auth'
import { useOpportunityStore } from '@/stores/opportunities'

interface Metrics {
  totalUsers: number
  totalCompanies: number
  pendingCompanies: number
  publishedOpportunities: number
  totalApplications: number
  openReports: number
}

interface AdminCompany {
  id: string
  name: string
  industry: string
  location: string
  logoUrl?: string | null
  verificationStatus: string
  isSample: boolean
}

interface AdminReport {
  id: string
  opportunityId: string
  reason: string
  description: string
  status: string
  resolutionNote?: string
}

const authStore = useAuthStore()
const opportunityStore = useOpportunityStore()

const metrics = ref<Metrics | null>(null)
const companies = ref<AdminCompany[]>([])
const reports = ref<AdminReport[]>([])
const errorMessage = ref('')

async function loadAdminData(): Promise<void> {
  if (!authStore.isAdmin) return
  errorMessage.value = ''
  try {
    const [m, c, r] = await Promise.all([
      apiRequest<Metrics>('/api/v1/admin/metrics'),
      apiRequest<AdminCompany[]>('/api/v1/admin/companies'),
      apiRequest<AdminReport[]>('/api/v1/admin/reports'),
    ])
    metrics.value = m
    companies.value = c
    reports.value = r
  } catch (err) {
    errorMessage.value = err instanceof ApiClientError ? err.message : 'Unable to load admin metrics.'
  }
}

async function setVerification(companyId: string, status: 'VERIFIED' | 'REJECTED'): Promise<void> {
  await apiRequest(`/api/v1/admin/companies/${companyId}/verification`, {
    method: 'PATCH',
    body: JSON.stringify({ verificationStatus: status }),
  })
  opportunityStore.showToast(`Company marked ${status}`, 'emerald')
  await Promise.all([loadAdminData(), opportunityStore.bootstrapBackendData()])
}

async function resolveReport(reportId: string, status: 'RESOLVED' | 'DISMISSED'): Promise<void> {
  await apiRequest(`/api/v1/admin/reports/${reportId}`, {
    method: 'PATCH',
    body: JSON.stringify({ status, resolutionNote: `Reviewed by admin (${status})` }),
  })
  opportunityStore.showToast(`Report marked ${status}`, 'indigo')
  await loadAdminData()
}

onMounted(async () => {
  if (!authStore.initialized) {
    await authStore.refreshSession()
  }
  await loadAdminData()
})
</script>

<template>
  <div class="flex min-h-screen flex-col bg-[#07070d] text-slate-100">
    <AppNavbar />

    <main class="flex-1">
      <section class="bg-hero-lavender relative overflow-hidden border-b border-white/10 py-10 sm:py-14">
        <BackgroundBeams />
        <div class="relative mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div class="inline-flex items-center gap-2 rounded-full border border-violet-500/30 bg-[#121222]/90 px-3 py-1 text-xs font-semibold text-violet-300">
            <ShieldCheck class="size-3.5" />
            <span>Admin Moderation</span>
          </div>
          <h1 class="mt-3 text-3xl font-extrabold tracking-tight text-white sm:text-4xl">
            Platform Trust &amp; Moderation Console
          </h1>
          <p class="mt-1.5 text-sm text-slate-300">
            Review employer verification submissions, listing reports, and live activity metrics.
          </p>
        </div>
      </section>

      <section class="bg-[#080810] py-10">
        <div class="mx-auto max-w-7xl space-y-8 px-4 sm:px-6 lg:px-8">
          <div v-if="!authStore.isAdmin" class="rounded-2xl border border-dashed border-white/15 bg-[#10101b] p-10 text-center">
            <ShieldCheck class="mx-auto size-10 text-violet-400" />
            <h2 class="mt-3 text-lg font-bold text-white">Administrator Access Required</h2>
            <p class="mx-auto mt-1.5 max-w-md text-xs text-slate-400">
              All admin endpoints are restricted to accounts with the ADMIN role enforced by Spring
              Security.
            </p>
            <RouterLink to="/auth" class="button button--primary button--sm mt-5">
              <span>Sign In</span>
              <ArrowRight class="size-3.5" />
            </RouterLink>
          </div>

          <template v-else>
            <div v-if="errorMessage" class="rounded-xl border border-rose-500/30 bg-rose-500/10 p-4 text-xs text-rose-200">
              {{ errorMessage }}
            </div>

            <div v-if="metrics" class="grid gap-4 sm:grid-cols-3 lg:grid-cols-6">
              <div class="rounded-2xl border border-white/10 bg-[#10101b] p-4">
                <p class="text-[11px] text-slate-400">Users</p>
                <p class="mt-1 text-2xl font-bold text-white tabular-nums">{{ metrics.totalUsers }}</p>
              </div>
              <div class="rounded-2xl border border-white/10 bg-[#10101b] p-4">
                <p class="text-[11px] text-slate-400">Companies</p>
                <p class="mt-1 text-2xl font-bold text-white tabular-nums">{{ metrics.totalCompanies }}</p>
              </div>
              <div class="rounded-2xl border border-white/10 bg-[#10101b] p-4">
                <p class="text-[11px] text-slate-400">Pending Review</p>
                <p class="mt-1 text-2xl font-bold text-amber-300 tabular-nums">{{ metrics.pendingCompanies }}</p>
              </div>
              <div class="rounded-2xl border border-white/10 bg-[#10101b] p-4">
                <p class="text-[11px] text-slate-400">Live Roles</p>
                <p class="mt-1 text-2xl font-bold text-emerald-300 tabular-nums">{{ metrics.publishedOpportunities }}</p>
              </div>
              <div class="rounded-2xl border border-white/10 bg-[#10101b] p-4">
                <p class="text-[11px] text-slate-400">Applications</p>
                <p class="mt-1 text-2xl font-bold text-violet-300 tabular-nums">{{ metrics.totalApplications }}</p>
              </div>
              <div class="rounded-2xl border border-white/10 bg-[#10101b] p-4">
                <p class="text-[11px] text-slate-400">Open Reports</p>
                <p class="mt-1 text-2xl font-bold text-rose-300 tabular-nums">{{ metrics.openReports }}</p>
              </div>
            </div>

            <div class="space-y-3">
              <h2 class="text-base font-bold text-white">Company Verification Queue</h2>
              <div
                v-for="comp in companies"
                :key="comp.id"
                class="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-white/12 bg-[#10101b] p-4"
              >
                <div class="flex items-center gap-3.5">
                  <CompanyLogo
                    :name="comp.name"
                    :logo-url="comp.logoUrl"
                    size-class="size-11 rounded-xl text-xs"
                  />
                  <div>
                    <div class="flex items-center gap-2">
                      <BaseBadge :tone="comp.verificationStatus === 'verified' ? 'emerald' : 'amber'">
                        {{ comp.verificationStatus }}
                      </BaseBadge>
                      <BaseBadge v-if="comp.isSample" tone="neutral">Sample</BaseBadge>
                    </div>
                    <p class="mt-1.5 text-sm font-bold text-white">{{ comp.name }}</p>
                    <p class="text-xs text-slate-400">{{ comp.industry }} · {{ comp.location }}</p>
                  </div>
                </div>
                <div class="flex gap-2">
                  <button type="button" class="button button--outline button--sm border-emerald-500/35 bg-emerald-500/15 text-xs text-emerald-300" @click="setVerification(comp.id, 'VERIFIED')">
                    <CheckCircle2 class="size-3.5" />
                    <span>Verify</span>
                  </button>
                  <button type="button" class="button button--outline button--sm border-rose-500/35 bg-rose-500/10 text-xs text-rose-300" @click="setVerification(comp.id, 'REJECTED')">
                    <XCircle class="size-3.5" />
                    <span>Reject</span>
                  </button>
                </div>
              </div>
            </div>

            <div class="space-y-3">
              <h2 class="inline-flex items-center gap-2 text-base font-bold text-white">
                <Flag class="size-4 text-amber-400" />
                <span>Candidate Reports</span>
              </h2>
              <div v-if="reports.length === 0" class="rounded-2xl border border-dashed border-white/15 bg-[#10101b] p-6 text-center text-xs text-slate-400">
                No suspicious listing reports submitted.
              </div>
              <div
                v-for="rep in reports"
                :key="rep.id"
                class="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-white/12 bg-[#10101b] p-4"
              >
                <div>
                  <BaseBadge tone="amber">{{ rep.status }}</BaseBadge>
                  <p class="mt-1 text-sm font-bold text-white">{{ rep.reason }} ({{ rep.opportunityId }})</p>
                  <p class="mt-0.5 text-xs text-slate-400">{{ rep.description }}</p>
                </div>
                <div v-if="rep.status === 'OPEN'" class="flex gap-2">
                  <button type="button" class="button button--outline button--sm border-emerald-500/35 bg-emerald-500/15 text-xs text-emerald-300" @click="resolveReport(rep.id, 'RESOLVED')">Resolve</button>
                  <button type="button" class="button button--outline button--sm border-white/15 bg-white/5 text-xs text-slate-300" @click="resolveReport(rep.id, 'DISMISSED')">Dismiss</button>
                </div>
              </div>
            </div>
          </template>
        </div>
      </section>
    </main>

    <AppFooter />
  </div>
</template>
