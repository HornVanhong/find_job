<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  ArrowRight,
  Bell,
  Briefcase,
  Building2,
  CheckCircle2,
  ChevronDown,
  ExternalLink,
  FileText,
  Flag,
  Globe,
  Home,
  Lock,
  LogOut,
  Menu,
  MoreHorizontal,
  RefreshCw,
  Search,
  Settings,
  ShieldAlert,
  ShieldCheck,
  SlidersHorizontal,
  Sparkles,
  UserCheck,
  UserX,
  Users,
  X,
  XCircle,
  Zap,
} from 'lucide-vue-next'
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
  size: string
  description: string
  website?: string | null
  logoUrl?: string | null
  verificationStatus: 'pending' | 'verified' | 'rejected' | string
  verificationChecks: string[]
  openRolesCount: number
  isSample: boolean
}

interface AdminOpportunity {
  id: string
  title: string
  companyId: string
  companyName: string
  companyLogoUrl?: string | null
  companyVerified: boolean
  location: string
  workMode: string
  type: string
  salaryRange: string
  status: 'DRAFT' | 'PUBLISHED' | 'CLOSED' | 'ARCHIVED' | string
  featured: boolean
  isSample: boolean
}

interface AdminReport {
  id: string
  opportunityId: string
  reason: string
  description: string
  status: 'OPEN' | 'RESOLVED' | 'DISMISSED' | string
  resolutionNote?: string | null
  createdAt: string
}

interface AdminUser {
  id: string
  email: string
  role: 'CANDIDATE' | 'EMPLOYER' | 'ADMIN' | string
  status: 'ACTIVE' | 'SUSPENDED' | string
  displayName: string
  companyId?: string | null
  companyName?: string | null
  createdAt: string
}

type SidebarSection = 'dashboard' | 'companies' | 'jobs' | 'reports' | 'users' | 'settings'

const router = useRouter()
const authStore = useAuthStore()
const opportunityStore = useOpportunityStore()

const activeSection = ref<SidebarSection>('dashboard')
const mobileSidebarOpen = ref(false)
const notificationsOpen = ref(false)
const siteMenuOpen = ref(false)

const isLoading = ref(false)
const errorMessage = ref('')
const globalSearchInput = ref<HTMLInputElement | null>(null)
const globalQuery = ref('')

const metrics = ref<Metrics | null>(null)
const companies = ref<AdminCompany[]>([])
const opportunities = ref<AdminOpportunity[]>([])
const reports = ref<AdminReport[]>([])
const users = ref<AdminUser[]>([])

const companyFilter = ref<'all' | 'pending' | 'verified' | 'rejected'>('all')
const companyQuery = ref('')
const companyNotes = ref<Record<string, string>>({})

const jobFilter = ref<'ALL' | 'PUBLISHED' | 'DRAFT' | 'CLOSED' | 'ARCHIVED'>('ALL')
const jobQuery = ref('')

const reportFilter = ref<'ALL' | 'OPEN' | 'RESOLVED' | 'DISMISSED'>('ALL')
const reportQuery = ref('')
const reportNotes = ref<Record<string, string>>({})

const userFilter = ref<'ALL' | 'CANDIDATE' | 'EMPLOYER' | 'ADMIN' | 'SUSPENDED'>('ALL')
const userQuery = ref('')

const opportunityById = computed(() => {
  const map = new Map<string, AdminOpportunity>()
  for (const opp of opportunities.value) {
    map.set(opp.id, opp)
  }
  return map
})

const globalSearchLower = computed(() => globalQuery.value.trim().toLowerCase())

const pendingCompaniesList = computed(() =>
  companies.value.filter((c) => c.verificationStatus === 'pending'),
)

const verifiedCompaniesCount = computed(
  () => companies.value.filter((c) => c.verificationStatus === 'verified').length,
)

const rejectedCompaniesCount = computed(
  () => companies.value.filter((c) => c.verificationStatus === 'rejected').length,
)

const openReportsList = computed(() => reports.value.filter((r) => r.status === 'OPEN'))

const featuredJobsCount = computed(() => opportunities.value.filter((o) => o.featured).length)
const closedJobsCount = computed(() => opportunities.value.filter((o) => o.status === 'CLOSED').length)
const archivedJobsCount = computed(
  () => opportunities.value.filter((o) => o.status === 'ARCHIVED').length,
)

const candidateUsersCount = computed(() => users.value.filter((u) => u.role === 'CANDIDATE').length)
const employerUsersCount = computed(() => users.value.filter((u) => u.role === 'EMPLOYER').length)
const suspendedUsersCount = computed(() => users.value.filter((u) => u.status === 'SUSPENDED').length)

const filteredCompanies = computed(() => {
  const q = (globalSearchLower.value || companyQuery.value.trim().toLowerCase())
  return companies.value.filter((comp) => {
    const matchesStatus =
      companyFilter.value === 'all' || comp.verificationStatus.toLowerCase() === companyFilter.value
    const matchesQuery =
      !q ||
      [comp.name, comp.industry, comp.location, comp.description, comp.size]
        .join(' ')
        .toLowerCase()
        .includes(q)
    return matchesStatus && matchesQuery
  })
})

const filteredOpportunities = computed(() => {
  const q = (globalSearchLower.value || jobQuery.value.trim().toLowerCase())
  return opportunities.value.filter((opp) => {
    const matchesStatus = jobFilter.value === 'ALL' || opp.status === jobFilter.value
    const matchesQuery =
      !q ||
      [opp.title, opp.companyName, opp.location, opp.type, opp.workMode]
        .join(' ')
        .toLowerCase()
        .includes(q)
    return matchesStatus && matchesQuery
  })
})

const filteredReports = computed(() => {
  const q = (globalSearchLower.value || reportQuery.value.trim().toLowerCase())
  return reports.value.filter((rep) => {
    const matchesStatus = reportFilter.value === 'ALL' || rep.status === reportFilter.value
    const targetOpp = opportunityById.value.get(rep.opportunityId)
    const matchesQuery =
      !q ||
      [rep.reason, rep.description, targetOpp?.title ?? '', targetOpp?.companyName ?? '']
        .join(' ')
        .toLowerCase()
        .includes(q)
    return matchesStatus && matchesQuery
  })
})

const filteredUsers = computed(() => {
  const q = (globalSearchLower.value || userQuery.value.trim().toLowerCase())
  return users.value.filter((usr) => {
    const matchesFilter =
      userFilter.value === 'ALL' ||
      (userFilter.value === 'SUSPENDED'
        ? usr.status === 'SUSPENDED'
        : usr.role === userFilter.value)
    const matchesQuery =
      !q ||
      [usr.email, usr.displayName, usr.companyName ?? '', usr.role]
        .join(' ')
        .toLowerCase()
        .includes(q)
    return matchesFilter && matchesQuery
  })
})

const alertCount = computed(
  () => (metrics.value?.pendingCompanies ?? 0) + (metrics.value?.openReports ?? 0),
)

const adminInitials = computed(() => {
  const label = authStore.user?.fullName || authStore.user?.email || 'AD'
  return label
    .split(/\s+/)
    .filter(Boolean)
    .map((word) => word[0])
    .slice(0, 2)
    .join('')
    .toUpperCase()
})

const globalSearchResultsCount = computed(() => {
  if (!globalSearchLower.value) return 0
  return (
    filteredCompanies.value.length +
    filteredOpportunities.value.length +
    filteredReports.value.length +
    filteredUsers.value.length
  )
})

function selectSection(section: SidebarSection): void {
  activeSection.value = section
  mobileSidebarOpen.value = false
  notificationsOpen.value = false
  siteMenuOpen.value = false
}

function handleGlobalSearchInput(): void {
  if (!globalSearchLower.value) return
  if (activeSection.value === 'dashboard' || activeSection.value === 'settings') {
    if (filteredCompanies.value.length > 0) activeSection.value = 'companies'
    else if (filteredOpportunities.value.length > 0) activeSection.value = 'jobs'
    else if (filteredReports.value.length > 0) activeSection.value = 'reports'
    else if (filteredUsers.value.length > 0) activeSection.value = 'users'
  }
}

async function loadAdminData(): Promise<void> {
  if (!authStore.isAdmin) return
  isLoading.value = true
  errorMessage.value = ''
  try {
    const [m, c, o, r, u] = await Promise.all([
      apiRequest<Metrics>('/api/v1/admin/metrics'),
      apiRequest<AdminCompany[]>('/api/v1/admin/companies'),
      apiRequest<AdminOpportunity[]>('/api/v1/admin/opportunities'),
      apiRequest<AdminReport[]>('/api/v1/admin/reports'),
      apiRequest<AdminUser[]>('/api/v1/admin/users'),
    ])
    metrics.value = m
    companies.value = c
    opportunities.value = o
    reports.value = r
    users.value = u
  } catch (err) {
    errorMessage.value = err instanceof ApiClientError ? err.message : 'Unable to load admin data.'
  } finally {
    isLoading.value = false
  }
}

async function setVerification(companyId: string, status: 'VERIFIED' | 'REJECTED'): Promise<void> {
  errorMessage.value = ''
  const customNote = companyNotes.value[companyId]?.trim()
  try {
    await apiRequest(`/api/v1/admin/companies/${companyId}/verification`, {
      method: 'PATCH',
      body: JSON.stringify({
        verificationStatus: status,
        verificationChecks: customNote ? [customNote] : undefined,
      }),
    })
    companyNotes.value[companyId] = ''
    opportunityStore.showToast(`Company marked ${status}`, status === 'VERIFIED' ? 'emerald' : 'indigo')
    await Promise.all([loadAdminData(), opportunityStore.bootstrapBackendData()])
  } catch (err) {
    errorMessage.value = err instanceof ApiClientError ? err.message : 'Failed to update company verification.'
  }
}

async function setOpportunityStatus(
  opportunityId: string,
  status: 'PUBLISHED' | 'CLOSED' | 'ARCHIVED',
): Promise<void> {
  errorMessage.value = ''
  try {
    await apiRequest(`/api/v1/admin/opportunities/${opportunityId}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status }),
    })
    opportunityStore.showToast(`Job status updated to ${status}`, status === 'PUBLISHED' ? 'emerald' : 'indigo')
    await Promise.all([loadAdminData(), opportunityStore.bootstrapBackendData()])
  } catch (err) {
    errorMessage.value = err instanceof ApiClientError ? err.message : 'Failed to update job status.'
  }
}

async function toggleOpportunityFeatured(opp: AdminOpportunity): Promise<void> {
  errorMessage.value = ''
  try {
    await apiRequest(`/api/v1/admin/opportunities/${opp.id}/featured`, {
      method: 'PATCH',
      body: JSON.stringify({ featured: !opp.featured }),
    })
    opportunityStore.showToast(
      !opp.featured ? 'Marked as Featured role' : 'Removed Featured badge',
      'indigo',
    )
    await Promise.all([loadAdminData(), opportunityStore.bootstrapBackendData()])
  } catch (err) {
    errorMessage.value = err instanceof ApiClientError ? err.message : 'Failed to update featured flag.'
  }
}

async function resolveReport(reportId: string, status: 'RESOLVED' | 'DISMISSED'): Promise<void> {
  errorMessage.value = ''
  const customNote = reportNotes.value[reportId]?.trim()
  try {
    await apiRequest(`/api/v1/admin/reports/${reportId}`, {
      method: 'PATCH',
      body: JSON.stringify({
        status,
        resolutionNote: customNote || `Reviewed by admin (${status})`,
      }),
    })
    reportNotes.value[reportId] = ''
    opportunityStore.showToast(`Report marked ${status}`, 'emerald')
    await loadAdminData()
  } catch (err) {
    errorMessage.value = err instanceof ApiClientError ? err.message : 'Failed to update report.'
  }
}

async function setUserStatus(usr: AdminUser, status: 'ACTIVE' | 'SUSPENDED'): Promise<void> {
  errorMessage.value = ''
  try {
    await apiRequest(`/api/v1/admin/users/${usr.id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status }),
    })
    opportunityStore.showToast(
      `${usr.email} is now ${status}`,
      status === 'ACTIVE' ? 'emerald' : 'indigo',
    )
    await loadAdminData()
  } catch (err) {
    errorMessage.value = err instanceof ApiClientError ? err.message : 'Failed to update user status.'
  }
}

async function handleLogout(): Promise<void> {
  await authStore.logout()
  opportunityStore.showToast('Signed out of Admin Console', 'indigo')
  await router.push('/auth')
}

function formatDate(iso: string): string {
  try {
    return new Date(iso).toLocaleDateString('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric',
    })
  } catch {
    return iso
  }
}

function percentOf(part: number, total: number): number {
  if (total <= 0) return 0
  return Math.min(100, Math.max(4, Math.round((part / total) * 100)))
}

function handleGlobalShortcut(event: KeyboardEvent): void {
  if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === 'k') {
    event.preventDefault()
    globalSearchInput.value?.focus()
  } else if (event.key === 'Escape') {
    notificationsOpen.value = false
    siteMenuOpen.value = false
    mobileSidebarOpen.value = false
  }
}

onMounted(async () => {
  window.addEventListener('keydown', handleGlobalShortcut)
  if (!authStore.initialized) {
    await authStore.refreshSession()
  }
  await loadAdminData()
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleGlobalShortcut)
})
</script>

<template>
  <div class="min-h-screen bg-[#06060c] text-slate-100 lg:flex">
    <!-- Mobile Sidebar Backdrop -->
    <div
      v-if="mobileSidebarOpen"
      class="fixed inset-0 z-40 bg-black/70 backdrop-blur-xs lg:hidden"
      @click="mobileSidebarOpen = false"
    ></div>

    <!-- Left Sidebar -->
    <aside
      class="fixed inset-y-0 left-0 z-50 flex w-64 shrink-0 flex-col justify-between border-r border-white/10 bg-[#080811] px-4 py-5 transition-transform duration-200 lg:sticky lg:top-0 lg:h-screen lg:translate-x-0"
      :class="mobileSidebarOpen ? 'translate-x-0' : '-translate-x-full'"
      aria-label="Admin navigation"
    >
      <div class="space-y-6">
        <!-- Brand -->
        <div class="flex items-center justify-between px-1.5">
          <RouterLink to="/" class="flex items-center gap-2.5">
            <span
              class="grid size-8 place-items-center rounded-xl bg-gradient-to-br from-[#7c5cff] to-[#5633e5] text-sm font-black text-white shadow-md shadow-[#734bff]/40"
            >
              N
            </span>
            <span class="text-lg font-extrabold tracking-tight text-white">NextStep.</span>
          </RouterLink>
          <button
            type="button"
            class="rounded-lg p-1.5 text-slate-400 hover:bg-white/10 hover:text-white lg:hidden"
            aria-label="Close sidebar"
            @click="mobileSidebarOpen = false"
          >
            <X class="size-4" />
          </button>
        </div>

        <!-- Primary Navigation -->
        <nav class="space-y-1">
          <button
            type="button"
            class="flex w-full items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-semibold transition"
            :class="
              activeSection === 'dashboard'
                ? 'bg-gradient-to-r from-[#6f49ff] to-[#5734e2] text-white shadow-lg shadow-[#6f49ff]/30'
                : 'text-slate-400 hover:bg-white/[0.05] hover:text-slate-100'
            "
            @click="selectSection('dashboard')"
          >
            <Home class="size-4" />
            <span>Dashboard</span>
          </button>

          <button
            type="button"
            class="flex w-full items-center justify-between rounded-xl px-3.5 py-2.5 text-sm font-medium transition"
            :class="
              activeSection === 'companies'
                ? 'bg-gradient-to-r from-[#6f49ff] to-[#5734e2] font-semibold text-white shadow-lg shadow-[#6f49ff]/30'
                : 'text-slate-400 hover:bg-white/[0.05] hover:text-slate-100'
            "
            @click="selectSection('companies')"
          >
            <span class="flex items-center gap-3">
              <Building2 class="size-4" />
              <span>Companies</span>
            </span>
            <span
              class="rounded-full px-2 py-0.5 text-[10px] font-bold tabular-nums"
              :class="
                activeSection === 'companies'
                  ? 'bg-white/20 text-white'
                  : (metrics?.pendingCompanies ?? 0) > 0
                    ? 'bg-amber-500/20 text-amber-300'
                    : 'bg-white/8 text-slate-400'
              "
            >
              {{ (metrics?.pendingCompanies ?? 0) > 0 ? metrics?.pendingCompanies : companies.length }}
            </span>
          </button>

          <button
            type="button"
            class="flex w-full items-center justify-between rounded-xl px-3.5 py-2.5 text-sm font-medium transition"
            :class="
              activeSection === 'jobs'
                ? 'bg-gradient-to-r from-[#6f49ff] to-[#5734e2] font-semibold text-white shadow-lg shadow-[#6f49ff]/30'
                : 'text-slate-400 hover:bg-white/[0.05] hover:text-slate-100'
            "
            @click="selectSection('jobs')"
          >
            <span class="flex items-center gap-3">
              <Briefcase class="size-4" />
              <span>Job Posts</span>
            </span>
            <span
              class="rounded-full px-2 py-0.5 text-[10px] font-bold tabular-nums"
              :class="activeSection === 'jobs' ? 'bg-white/20 text-white' : 'bg-white/8 text-slate-400'"
            >
              {{ opportunities.length }}
            </span>
          </button>

          <button
            type="button"
            class="flex w-full items-center justify-between rounded-xl px-3.5 py-2.5 text-sm font-medium transition"
            :class="
              activeSection === 'reports'
                ? 'bg-gradient-to-r from-[#6f49ff] to-[#5734e2] font-semibold text-white shadow-lg shadow-[#6f49ff]/30'
                : 'text-slate-400 hover:bg-white/[0.05] hover:text-slate-100'
            "
            @click="selectSection('reports')"
          >
            <span class="flex items-center gap-3">
              <Flag class="size-4" />
              <span>Reports</span>
            </span>
            <span
              class="rounded-full px-2 py-0.5 text-[10px] font-bold tabular-nums"
              :class="
                activeSection === 'reports'
                  ? 'bg-white/20 text-white'
                  : (metrics?.openReports ?? 0) > 0
                    ? 'bg-rose-500/20 text-rose-300'
                    : 'bg-white/8 text-slate-400'
              "
            >
              {{ reports.length }}
            </span>
          </button>

          <button
            type="button"
            class="flex w-full items-center justify-between rounded-xl px-3.5 py-2.5 text-sm font-medium transition"
            :class="
              activeSection === 'users'
                ? 'bg-gradient-to-r from-[#6f49ff] to-[#5734e2] font-semibold text-white shadow-lg shadow-[#6f49ff]/30'
                : 'text-slate-400 hover:bg-white/[0.05] hover:text-slate-100'
            "
            @click="selectSection('users')"
          >
            <span class="flex items-center gap-3">
              <Users class="size-4" />
              <span>Users</span>
            </span>
            <span
              class="rounded-full px-2 py-0.5 text-[10px] font-bold tabular-nums"
              :class="activeSection === 'users' ? 'bg-white/20 text-white' : 'bg-white/8 text-slate-400'"
            >
              {{ users.length }}
            </span>
          </button>

          <button
            type="button"
            class="flex w-full items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-medium transition"
            :class="
              activeSection === 'settings'
                ? 'bg-gradient-to-r from-[#6f49ff] to-[#5734e2] font-semibold text-white shadow-lg shadow-[#6f49ff]/30'
                : 'text-slate-400 hover:bg-white/[0.05] hover:text-slate-100'
            "
            @click="selectSection('settings')"
          >
            <Settings class="size-4" />
            <span>Settings</span>
          </button>
        </nav>
      </div>

      <!-- Bottom Trust Card + Admin Profile -->
      <div class="space-y-4">
        <div
          class="relative overflow-hidden rounded-2xl border border-violet-500/20 bg-gradient-to-br from-[#161332] via-[#101022] to-[#0a0a14] p-4 shadow-lg"
        >
          <div
            class="pointer-events-none absolute -top-6 -right-6 size-24 rounded-full bg-[#734bff]/20 blur-2xl"
            aria-hidden="true"
          ></div>
          <div class="relative flex justify-end">
            <div
              class="grid size-10 place-items-center rounded-xl border border-violet-400/35 bg-gradient-to-br from-[#7c5cff]/35 to-[#4f32c8]/25 text-violet-200 shadow-inner"
            >
              <ShieldCheck class="size-5" />
            </div>
          </div>
          <p class="mt-2 text-xs font-bold text-white">Trust. Fairness. Growth.</p>
          <p class="mt-1 text-[11px] leading-4 text-slate-400">
            Building a safer and more trustworthy platform for everyone.
          </p>
        </div>

        <div class="border-t border-white/10 pt-3">
          <div v-if="authStore.isAdmin" class="space-y-2.5">
            <div class="flex items-center gap-3 px-1">
              <div class="relative grid size-9 shrink-0 place-items-center rounded-full border border-violet-400/40 bg-violet-500/20 text-xs font-bold text-violet-100">
                {{ adminInitials }}
                <span class="absolute right-0 bottom-0 size-2.5 rounded-full border-2 border-[#080811] bg-emerald-400"></span>
              </div>
              <div class="min-w-0">
                <p class="truncate text-xs font-bold text-white">
                  {{ authStore.user?.fullName || 'Platform Moderator' }}
                </p>
                <p class="truncate text-[11px] text-slate-400">
                  {{ authStore.user?.email }}
                </p>
              </div>
            </div>

            <button
              type="button"
              class="flex w-full items-center gap-2.5 rounded-xl px-3 py-2 text-xs font-medium text-slate-400 transition hover:bg-white/[0.05] hover:text-rose-300"
              @click="handleLogout"
            >
              <LogOut class="size-4" />
              <span>Log out</span>
            </button>
          </div>

          <RouterLink
            v-else
            to="/auth"
            class="button button--primary button--sm w-full justify-center text-xs"
          >
            <span>Admin Sign In</span>
            <ArrowRight class="size-3.5" />
          </RouterLink>
        </div>
      </div>
    </aside>

    <!-- Main Column -->
    <div class="flex min-w-0 flex-1 flex-col">
      <!-- Top Utility Bar -->
      <header
        class="sticky top-0 z-30 flex h-16 items-center justify-between gap-3 border-b border-white/10 bg-[#080811]/90 px-4 backdrop-blur-md sm:px-6 lg:px-8"
      >
        <div class="flex min-w-0 flex-1 items-center gap-3">
          <button
            type="button"
            class="grid size-9 shrink-0 place-items-center rounded-xl border border-white/12 bg-white/5 text-slate-300 hover:text-white lg:hidden"
            aria-label="Open admin menu"
            @click="mobileSidebarOpen = true"
          >
            <Menu class="size-4" />
          </button>

          <label
            class="flex h-10 w-full max-w-md items-center gap-2.5 rounded-xl border border-white/10 bg-[#0f101d] px-3.5 text-xs text-slate-300 focus-within:border-violet-400/50"
          >
            <Search class="size-4 shrink-0 text-slate-500" />
            <input
              ref="globalSearchInput"
              v-model="globalQuery"
              type="search"
              placeholder="Search companies, jobs, reports, or users..."
              class="w-full bg-transparent text-xs text-white outline-none placeholder:text-slate-500"
              @input="handleGlobalSearchInput"
            />
            <span
              v-if="globalSearchLower"
              class="shrink-0 text-[10px] font-semibold text-violet-300 tabular-nums"
            >
              {{ globalSearchResultsCount }} matches
            </span>
            <kbd
              v-else
              class="hidden shrink-0 rounded-md border border-white/10 bg-white/[0.04] px-1.5 py-0.5 font-mono text-[10px] text-slate-400 sm:inline-block"
            >
              ⌘ K
            </kbd>
          </label>
        </div>

        <div class="flex items-center gap-2.5">
          <!-- Alerts Bell -->
          <div class="relative">
            <button
              type="button"
              class="relative grid size-9 place-items-center rounded-xl border border-white/10 bg-[#10101e] text-slate-300 transition hover:border-violet-400/40 hover:text-white"
              aria-label="Moderation notifications"
              @click="notificationsOpen = !notificationsOpen; siteMenuOpen = false"
            >
              <Bell class="size-4" />
              <span
                v-if="alertCount > 0"
                class="absolute top-1.5 right-1.5 size-2 rounded-full bg-rose-500 ring-2 ring-[#080811]"
              ></span>
            </button>

            <div
              v-if="notificationsOpen"
              class="absolute right-0 mt-2 w-72 rounded-2xl border border-white/12 bg-[#111221] p-3.5 shadow-2xl"
            >
              <p class="text-xs font-bold text-white">Moderation Queue</p>
              <div class="mt-2.5 space-y-2 text-xs">
                <button
                  type="button"
                  class="flex w-full items-center justify-between rounded-xl border border-white/8 bg-[#0b0c17] px-3 py-2 text-left transition hover:border-amber-400/35"
                  @click="selectSection('companies'); companyFilter = 'pending'"
                >
                  <span class="text-slate-300">Pending company reviews</span>
                  <span class="font-bold text-amber-300 tabular-nums">{{ metrics?.pendingCompanies ?? 0 }}</span>
                </button>
                <button
                  type="button"
                  class="flex w-full items-center justify-between rounded-xl border border-white/8 bg-[#0b0c17] px-3 py-2 text-left transition hover:border-rose-400/35"
                  @click="selectSection('reports'); reportFilter = 'OPEN'"
                >
                  <span class="text-slate-300">Open candidate reports</span>
                  <span class="font-bold text-rose-300 tabular-nums">{{ metrics?.openReports ?? 0 }}</span>
                </button>
              </div>
            </div>
          </div>

          <!-- Public Site Switcher -->
          <div class="relative">
            <button
              type="button"
              class="flex h-9 items-center gap-2 rounded-xl border border-white/12 bg-[#10101e] px-2.5 text-xs font-semibold text-white transition hover:border-violet-400/40"
              @click="siteMenuOpen = !siteMenuOpen; notificationsOpen = false"
            >
              <span
                class="grid size-5 place-items-center rounded-md bg-[#734bff] text-[11px] font-black text-white"
              >
                N
              </span>
              <span class="hidden sm:inline">NextStep.</span>
              <ChevronDown class="size-3.5 text-slate-400" />
            </button>

            <div
              v-if="siteMenuOpen"
              class="absolute right-0 mt-2 w-48 rounded-2xl border border-white/12 bg-[#111221] p-1.5 shadow-2xl"
            >
              <RouterLink
                to="/"
                class="flex items-center gap-2 rounded-xl px-3 py-2 text-xs text-slate-300 hover:bg-white/[0.06] hover:text-white"
                @click="siteMenuOpen = false"
              >
                <Home class="size-3.5 text-violet-400" />
                <span>Public Homepage</span>
              </RouterLink>
              <RouterLink
                to="/jobs"
                class="flex items-center gap-2 rounded-xl px-3 py-2 text-xs text-slate-300 hover:bg-white/[0.06] hover:text-white"
                @click="siteMenuOpen = false"
              >
                <Briefcase class="size-3.5 text-sky-400" />
                <span>Browse Opportunities</span>
              </RouterLink>
              <RouterLink
                to="/employer"
                class="flex items-center gap-2 rounded-xl px-3 py-2 text-xs text-slate-300 hover:bg-white/[0.06] hover:text-white"
                @click="siteMenuOpen = false"
              >
                <Building2 class="size-3.5 text-emerald-400" />
                <span>Employer Portal</span>
              </RouterLink>
            </div>
          </div>
        </div>
      </header>

      <!-- Workspace Canvas -->
      <main class="flex-1 space-y-6 p-4 sm:p-6 lg:p-8">
        <!-- Access Guard -->
        <div
          v-if="!authStore.isAdmin"
          class="mx-auto max-w-xl rounded-2xl border border-dashed border-white/15 bg-[#0e0f1c] p-10 text-center"
        >
          <ShieldCheck class="mx-auto size-11 text-violet-400" />
          <h1 class="mt-3 text-xl font-bold text-white">Administrator Access Required</h1>
          <p class="mx-auto mt-2 max-w-md text-xs leading-5 text-slate-400">
            All admin endpoints are restricted to accounts with the ADMIN role enforced by Spring
            Security.
          </p>
          <RouterLink to="/auth" class="button button--primary button--sm mt-5">
            <span>Sign In as Admin</span>
            <ArrowRight class="size-3.5" />
          </RouterLink>
        </div>

        <template v-else>
          <div
            v-if="errorMessage"
            role="alert"
            class="rounded-xl border border-rose-500/30 bg-rose-500/10 px-4 py-3 text-xs text-rose-200"
          >
            {{ errorMessage }}
          </div>

          <!-- ===============================================================
               SECTION 1: DASHBOARD (EXECUTIVE OVERVIEW & PRIORITY TRIAGE)
               =============================================================== -->
          <template v-if="activeSection === 'dashboard'">
            <!-- Hero Moderation Banner -->
            <section
              class="relative overflow-hidden rounded-2xl border border-violet-500/25 bg-gradient-to-r from-[#1a133c] via-[#171642] to-[#231963] px-6 py-7 shadow-[0_20px_50px_rgba(32,18,88,0.45)] sm:px-8"
            >
              <div
                class="pointer-events-none absolute -top-20 right-10 size-64 rounded-full bg-[#734bff]/25 blur-3xl"
                aria-hidden="true"
              ></div>
              <div
                class="pointer-events-none absolute inset-y-0 right-6 hidden items-center opacity-20 md:flex"
                aria-hidden="true"
              >
                <ShieldCheck class="size-40 text-violet-200" />
              </div>

              <div class="relative flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
                <div>
                  <div
                    class="inline-flex items-center gap-1.5 rounded-full border border-white/15 bg-white/10 px-3 py-1 text-[11px] font-semibold text-violet-100 backdrop-blur-xs"
                  >
                    <ShieldCheck class="size-3.5 text-violet-300" />
                    <span>Admin Overview</span>
                  </div>
                  <h1 class="mt-3 text-2xl font-extrabold tracking-tight text-white sm:text-3xl">
                    Platform Trust &amp; Moderation Console
                  </h1>
                  <p class="mt-1.5 max-w-2xl text-xs leading-5 text-slate-200/85 sm:text-sm">
                    Live overview of platform verification queues, candidate safety alerts, and role activity.
                  </p>
                </div>

                <button
                  type="button"
                  class="inline-flex h-9 shrink-0 items-center gap-2 self-start rounded-xl border border-white/20 bg-white/10 px-3.5 text-xs font-semibold text-white backdrop-blur-xs transition hover:bg-white/20 sm:self-end"
                  :disabled="isLoading"
                  @click="loadAdminData"
                >
                  <RefreshCw class="size-3.5" :class="{ 'animate-spin': isLoading }" />
                  <span>{{ isLoading ? 'Refreshing...' : 'Refresh Data' }}</span>
                </button>
              </div>
            </section>

            <!-- 5 KPI Metric Cards with Sparklines -->
            <section v-if="metrics" class="grid gap-3.5 sm:grid-cols-2 xl:grid-cols-5">
              <button
                type="button"
                class="group relative overflow-hidden rounded-2xl border border-white/10 bg-gradient-to-br from-[#14102b] via-[#0d0e1a] to-[#0b0b15] p-4 text-left transition hover:border-violet-400/45"
                @click="selectSection('users')"
              >
                <div class="flex items-center gap-2.5">
                  <span class="grid size-8 place-items-center rounded-xl border border-violet-400/30 bg-violet-500/20 text-violet-300">
                    <Users class="size-4" />
                  </span>
                  <span class="text-xs font-medium text-slate-300">Users</span>
                </div>
                <div class="mt-3 flex items-end justify-between gap-2">
                  <div>
                    <p class="text-2xl font-extrabold text-white tabular-nums">{{ metrics.totalUsers }}</p>
                    <p class="mt-1 text-[11px] font-medium text-violet-300">Manage accounts →</p>
                  </div>
                  <svg class="h-9 w-20 shrink-0" viewBox="0 0 80 36" fill="none" aria-hidden="true">
                    <path d="M2 30 C16 28, 26 22, 38 24 C50 26, 62 12, 78 8" stroke="#8b5cf6" stroke-width="2" stroke-linecap="round" />
                    <path d="M2 30 C16 28, 26 22, 38 24 C50 26, 62 12, 78 8 L78 36 L2 36 Z" fill="url(#kpiViolet)" opacity="0.25" />
                    <defs>
                      <linearGradient id="kpiViolet" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="0%" stop-color="#8b5cf6" />
                        <stop offset="100%" stop-color="#8b5cf6" stop-opacity="0" />
                      </linearGradient>
                    </defs>
                  </svg>
                </div>
              </button>

              <button
                type="button"
                class="group relative overflow-hidden rounded-2xl border border-white/10 bg-gradient-to-br from-[#0e1529] via-[#0d0e1a] to-[#0b0b15] p-4 text-left transition hover:border-sky-400/45"
                @click="selectSection('companies'); companyFilter = 'all'"
              >
                <div class="flex items-center gap-2.5">
                  <span class="grid size-8 place-items-center rounded-xl border border-sky-400/30 bg-sky-500/20 text-sky-300">
                    <Briefcase class="size-4" />
                  </span>
                  <span class="text-xs font-medium text-slate-300">Companies</span>
                </div>
                <div class="mt-3 flex items-end justify-between gap-2">
                  <div>
                    <p class="text-2xl font-extrabold text-white tabular-nums">{{ metrics.totalCompanies }}</p>
                    <p class="mt-1 text-[11px] font-medium text-sky-300">{{ verifiedCompaniesCount }} verified</p>
                  </div>
                  <svg class="h-9 w-20 shrink-0" viewBox="0 0 80 36" fill="none" aria-hidden="true">
                    <path d="M2 31 C18 29, 28 24, 42 23 C54 22, 66 14, 78 7" stroke="#38bdf8" stroke-width="2" stroke-linecap="round" />
                    <path d="M2 31 C18 29, 28 24, 42 23 C54 22, 66 14, 78 7 L78 36 L2 36 Z" fill="url(#kpiSky)" opacity="0.25" />
                    <defs>
                      <linearGradient id="kpiSky" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="0%" stop-color="#38bdf8" />
                        <stop offset="100%" stop-color="#38bdf8" stop-opacity="0" />
                      </linearGradient>
                    </defs>
                  </svg>
                </div>
              </button>

              <button
                type="button"
                class="group relative overflow-hidden rounded-2xl border border-white/10 bg-gradient-to-br from-[#21180d] via-[#0d0e1a] to-[#0b0b15] p-4 text-left transition hover:border-amber-400/45"
                @click="selectSection('companies'); companyFilter = 'pending'"
              >
                <div class="flex items-center gap-2.5">
                  <span class="grid size-8 place-items-center rounded-xl border border-amber-400/30 bg-amber-500/20 text-amber-300">
                    <ShieldAlert class="size-4" />
                  </span>
                  <span class="text-xs font-medium text-slate-300">Pending Review</span>
                </div>
                <div class="mt-3 flex items-end justify-between gap-2">
                  <div>
                    <p class="text-2xl font-extrabold text-amber-300 tabular-nums">{{ metrics.pendingCompanies }}</p>
                    <p class="mt-1 text-[11px] font-medium text-amber-200/80">
                      {{ metrics.pendingCompanies > 0 ? 'Review queue →' : 'Queue clear' }}
                    </p>
                  </div>
                  <svg class="h-9 w-20 shrink-0" viewBox="0 0 80 36" fill="none" aria-hidden="true">
                    <path d="M2 29 C16 28, 28 20, 42 22 C54 24, 66 13, 78 9" stroke="#fbbf24" stroke-width="2" stroke-linecap="round" />
                    <path d="M2 29 C16 28, 28 20, 42 22 C54 24, 66 13, 78 9 L78 36 L2 36 Z" fill="url(#kpiAmber)" opacity="0.25" />
                    <defs>
                      <linearGradient id="kpiAmber" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="0%" stop-color="#fbbf24" />
                        <stop offset="100%" stop-color="#fbbf24" stop-opacity="0" />
                      </linearGradient>
                    </defs>
                  </svg>
                </div>
              </button>

              <button
                type="button"
                class="group relative overflow-hidden rounded-2xl border border-white/10 bg-gradient-to-br from-[#0d1f1b] via-[#0d0e1a] to-[#0b0b15] p-4 text-left transition hover:border-emerald-400/45"
                @click="selectSection('jobs'); jobFilter = 'PUBLISHED'"
              >
                <div class="flex items-center gap-2.5">
                  <span class="grid size-8 place-items-center rounded-xl border border-emerald-400/30 bg-emerald-500/20 text-emerald-300">
                    <Zap class="size-4" />
                  </span>
                  <span class="text-xs font-medium text-slate-300">Live Roles</span>
                </div>
                <div class="mt-3 flex items-end justify-between gap-2">
                  <div>
                    <p class="text-2xl font-extrabold text-white tabular-nums">{{ metrics.publishedOpportunities }}</p>
                    <p class="mt-1 text-[11px] font-medium text-emerald-300">{{ metrics.totalApplications }} applications</p>
                  </div>
                  <svg class="h-9 w-20 shrink-0" viewBox="0 0 80 36" fill="none" aria-hidden="true">
                    <path d="M2 30 C16 26, 28 24, 40 19 C54 14, 65 13, 78 6" stroke="#34d399" stroke-width="2" stroke-linecap="round" />
                    <path d="M2 30 C16 26, 28 24, 40 19 C54 14, 65 13, 78 6 L78 36 L2 36 Z" fill="url(#kpiEmerald)" opacity="0.25" />
                    <defs>
                      <linearGradient id="kpiEmerald" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="0%" stop-color="#34d399" />
                        <stop offset="100%" stop-color="#34d399" stop-opacity="0" />
                      </linearGradient>
                    </defs>
                  </svg>
                </div>
              </button>

              <button
                type="button"
                class="group relative overflow-hidden rounded-2xl border border-white/10 bg-gradient-to-br from-[#23101d] via-[#0d0e1a] to-[#0b0b15] p-4 text-left transition hover:border-rose-400/45"
                @click="selectSection('reports'); reportFilter = 'OPEN'"
              >
                <div class="flex items-center gap-2.5">
                  <span class="grid size-8 place-items-center rounded-xl border border-rose-400/30 bg-rose-500/20 text-rose-300">
                    <FileText class="size-4" />
                  </span>
                  <span class="text-xs font-medium text-slate-300">Open Reports</span>
                </div>
                <div class="mt-3 flex items-end justify-between gap-2">
                  <div>
                    <p class="text-2xl font-extrabold text-white tabular-nums">{{ metrics.openReports }}</p>
                    <p class="mt-1 text-[11px] font-medium text-rose-300">{{ reports.length }} total logged</p>
                  </div>
                  <svg class="h-9 w-20 shrink-0" viewBox="0 0 80 36" fill="none" aria-hidden="true">
                    <path d="M2 29 C16 26, 28 29, 42 22 C54 16, 66 22, 78 9" stroke="#fb7185" stroke-width="2" stroke-linecap="round" />
                    <path d="M2 29 C16 26, 28 29, 42 22 C54 16, 66 22, 78 9 L78 36 L2 36 Z" fill="url(#kpiRose)" opacity="0.25" />
                    <defs>
                      <linearGradient id="kpiRose" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="0%" stop-color="#fb7185" />
                        <stop offset="100%" stop-color="#fb7185" stop-opacity="0" />
                      </linearGradient>
                    </defs>
                  </svg>
                </div>
              </button>
            </section>

            <!-- Dashboard Triage Grid (Action Queue + Breakdown) -->
            <section class="grid gap-5 xl:grid-cols-3">
              <!-- Priority Queue: Pending Verifications & Open Reports -->
              <div class="space-y-5 xl:col-span-2">
                <!-- Pending Company Approvals -->
                <div class="rounded-2xl border border-white/10 bg-[#0d0e1a] p-5">
                  <div class="flex items-center justify-between gap-3">
                    <div class="flex items-center gap-2.5">
                      <span class="grid size-8 place-items-center rounded-xl bg-amber-500/15 text-amber-300">
                        <Building2 class="size-4" />
                      </span>
                      <div>
                        <h2 class="text-sm font-bold text-white">Pending Employer Verifications</h2>
                        <p class="text-[11px] text-slate-400">Quick-approve or reject new employer registrations</p>
                      </div>
                    </div>
                    <button
                      type="button"
                      class="inline-flex items-center gap-1 text-xs font-semibold text-violet-300 hover:text-violet-200"
                      @click="selectSection('companies'); companyFilter = 'all'"
                    >
                      <span>All companies ({{ companies.length }})</span>
                      <ArrowRight class="size-3.5" />
                    </button>
                  </div>

                  <div
                    v-if="pendingCompaniesList.length === 0"
                    class="mt-4 rounded-xl border border-dashed border-emerald-500/25 bg-emerald-500/5 p-5 text-center text-xs text-emerald-200"
                  >
                    All registered companies have been reviewed. Verification queue is clear.
                  </div>

                  <div v-else class="mt-4 space-y-3">
                    <div
                      v-for="comp in pendingCompaniesList"
                      :key="comp.id"
                      class="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-white/8 bg-[#080912] p-3.5"
                    >
                      <div class="flex items-center gap-3">
                        <CompanyLogo :name="comp.name" :logo-url="comp.logoUrl" size-class="size-10 rounded-xl text-xs" />
                        <div>
                          <div class="flex items-center gap-2">
                            <p class="text-sm font-bold text-white">{{ comp.name }}</p>
                            <BaseBadge tone="amber">pending</BaseBadge>
                          </div>
                          <p class="text-xs text-slate-400">{{ comp.industry }} · {{ comp.location }}</p>
                        </div>
                      </div>
                      <div class="flex items-center gap-2">
                        <button
                          type="button"
                          class="inline-flex h-8 items-center gap-1.5 rounded-full border border-emerald-500/35 bg-emerald-500/15 px-3 text-xs font-semibold text-emerald-300 transition hover:bg-emerald-500/25"
                          @click="setVerification(comp.id, 'VERIFIED')"
                        >
                          <CheckCircle2 class="size-3.5" />
                          <span>Verify</span>
                        </button>
                        <button
                          type="button"
                          class="inline-flex h-8 items-center gap-1.5 rounded-full border border-rose-500/35 bg-rose-500/10 px-3 text-xs font-semibold text-rose-300 transition hover:bg-rose-500/20"
                          @click="setVerification(comp.id, 'REJECTED')"
                        >
                          <XCircle class="size-3.5" />
                          <span>Reject</span>
                        </button>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Latest Job Posts Snapshot -->
                <div class="rounded-2xl border border-white/10 bg-[#0d0e1a] p-5">
                  <div class="flex items-center justify-between gap-3">
                    <div class="flex items-center gap-2.5">
                      <span class="grid size-8 place-items-center rounded-xl bg-emerald-500/15 text-emerald-300">
                        <Briefcase class="size-4" />
                      </span>
                      <div>
                        <h2 class="text-sm font-bold text-white">Recent Job Listings</h2>
                        <p class="text-[11px] text-slate-400">Latest roles published across the platform</p>
                      </div>
                    </div>
                    <button
                      type="button"
                      class="inline-flex items-center gap-1 text-xs font-semibold text-violet-300 hover:text-violet-200"
                      @click="selectSection('jobs'); jobFilter = 'ALL'"
                    >
                      <span>Moderate all ({{ opportunities.length }})</span>
                      <ArrowRight class="size-3.5" />
                    </button>
                  </div>

                  <div class="mt-4 space-y-2.5">
                    <div
                      v-for="opp in opportunities.slice(0, 4)"
                      :key="opp.id"
                      class="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-white/8 bg-[#080912] p-3.5"
                    >
                      <div class="flex items-center gap-3">
                        <CompanyLogo :name="opp.companyName" :logo-url="opp.companyLogoUrl" size-class="size-9 rounded-lg text-xs" />
                        <div>
                          <div class="flex items-center gap-1.5">
                            <p class="text-xs font-bold text-white">{{ opp.title }}</p>
                            <BaseBadge :tone="opp.status === 'PUBLISHED' ? 'emerald' : 'neutral'">{{ opp.status }}</BaseBadge>
                            <BaseBadge v-if="opp.featured" tone="indigo">Featured</BaseBadge>
                          </div>
                          <p class="text-[11px] text-slate-400">{{ opp.companyName }} · {{ opp.salaryRange }}</p>
                        </div>
                      </div>
                      <button
                        type="button"
                        class="inline-flex h-7 items-center gap-1 rounded-full border border-violet-500/35 bg-violet-500/12 px-2.5 text-[11px] font-semibold text-violet-200 hover:bg-violet-500/25"
                        @click="toggleOpportunityFeatured(opp)"
                      >
                        <Sparkles class="size-3" />
                        <span>{{ opp.featured ? 'Featured' : 'Feature' }}</span>
                      </button>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Right Column: Safety Reports & Platform Breakdown -->
              <div class="space-y-5">
                <div class="rounded-2xl border border-white/10 bg-[#0d0e1a] p-5">
                  <div class="flex items-center justify-between">
                    <h2 class="text-sm font-bold text-white">Open Safety Reports</h2>
                    <button
                      type="button"
                      class="text-xs font-semibold text-violet-300 hover:text-violet-200"
                      @click="selectSection('reports')"
                    >
                      View all →
                    </button>
                  </div>

                  <div
                    v-if="openReportsList.length === 0"
                    class="mt-4 rounded-xl border border-dashed border-white/12 bg-[#080912] p-5 text-center text-xs text-slate-400"
                  >
                    No open candidate reports requiring review.
                  </div>

                  <div v-else class="mt-4 space-y-2.5">
                    <div
                      v-for="rep in openReportsList.slice(0, 3)"
                      :key="rep.id"
                      class="rounded-xl border border-rose-500/20 bg-rose-500/5 p-3"
                    >
                      <p class="text-xs font-bold text-white">{{ rep.reason }}</p>
                      <p class="mt-0.5 line-clamp-2 text-[11px] text-slate-300">{{ rep.description }}</p>
                      <div class="mt-2 flex gap-2">
                        <button
                          type="button"
                          class="rounded-full border border-emerald-500/35 bg-emerald-500/15 px-2.5 py-1 text-[11px] font-semibold text-emerald-300"
                          @click="resolveReport(rep.id, 'RESOLVED')"
                        >
                          Resolve
                        </button>
                        <button
                          type="button"
                          class="rounded-full border border-white/15 bg-white/5 px-2.5 py-1 text-[11px] text-slate-300"
                          @click="resolveReport(rep.id, 'DISMISSED')"
                        >
                          Dismiss
                        </button>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Live Platform Distribution -->
                <div class="rounded-2xl border border-white/10 bg-[#0d0e1a] p-5 space-y-4">
                  <h2 class="text-sm font-bold text-white">Platform Breakdown</h2>

                  <div class="space-y-3 text-xs">
                    <div>
                      <div class="flex justify-between text-slate-300">
                        <span>Verified Companies</span>
                        <span class="font-bold text-emerald-300 tabular-nums">{{ verifiedCompaniesCount }} / {{ companies.length }}</span>
                      </div>
                      <div class="mt-1.5 h-1.5 overflow-hidden rounded-full bg-white/10">
                        <div
                          class="h-full rounded-full bg-emerald-400"
                          :style="{ width: `${percentOf(verifiedCompaniesCount, companies.length)}%` }"
                        ></div>
                      </div>
                    </div>

                    <div>
                      <div class="flex justify-between text-slate-300">
                        <span>Published Opportunities</span>
                        <span class="font-bold text-violet-300 tabular-nums">{{ metrics?.publishedOpportunities ?? 0 }} / {{ opportunities.length }}</span>
                      </div>
                      <div class="mt-1.5 h-1.5 overflow-hidden rounded-full bg-white/10">
                        <div
                          class="h-full rounded-full bg-violet-400"
                          :style="{ width: `${percentOf(metrics?.publishedOpportunities ?? 0, opportunities.length)}%` }"
                        ></div>
                      </div>
                    </div>

                    <div>
                      <div class="flex justify-between text-slate-300">
                        <span>Active Users</span>
                        <span class="font-bold text-sky-300 tabular-nums">{{ users.length - suspendedUsersCount }} / {{ users.length }}</span>
                      </div>
                      <div class="mt-1.5 h-1.5 overflow-hidden rounded-full bg-white/10">
                        <div
                          class="h-full rounded-full bg-sky-400"
                          :style="{ width: `${percentOf(users.length - suspendedUsersCount, users.length)}%` }"
                        ></div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </section>
          </template>

          <!-- ===============================================================
               SECTION 2: COMPANIES DIRECTORY & VERIFICATION
               =============================================================== -->
          <template v-else-if="activeSection === 'companies'">
            <section class="flex flex-col gap-4 rounded-2xl border border-white/10 bg-[#0d0e1a] p-6 sm:flex-row sm:items-center sm:justify-between">
              <div>
                <div class="flex items-center gap-2 text-xs font-semibold text-sky-300">
                  <Building2 class="size-4" />
                  <span>Employer Trust Directory</span>
                </div>
                <h1 class="mt-1.5 text-2xl font-extrabold text-white">Company Verification &amp; Profiles</h1>
                <p class="mt-1 text-xs text-slate-400">
                  Inspect company logos, websites, and compliance checks before granting the Verified badge.
                </p>
              </div>
              <div class="flex flex-wrap gap-2 text-xs">
                <span class="rounded-xl border border-emerald-500/25 bg-emerald-500/10 px-3 py-1.5 font-semibold text-emerald-300 tabular-nums">
                  {{ verifiedCompaniesCount }} Verified
                </span>
                <span class="rounded-xl border border-amber-500/25 bg-amber-500/10 px-3 py-1.5 font-semibold text-amber-300 tabular-nums">
                  {{ pendingCompaniesList.length }} Pending
                </span>
                <span v-if="rejectedCompaniesCount > 0" class="rounded-xl border border-rose-500/25 bg-rose-500/10 px-3 py-1.5 font-semibold text-rose-300 tabular-nums">
                  {{ rejectedCompaniesCount }} Rejected
                </span>
              </div>
            </section>

            <div class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
              <div class="flex flex-wrap gap-1.5">
                <button
                  v-for="status in (['all', 'pending', 'verified', 'rejected'] as const)"
                  :key="status"
                  type="button"
                  class="rounded-full border px-4 py-1.5 text-xs font-semibold capitalize transition"
                  :class="companyFilter === status ? 'border-violet-400/50 bg-[#734bff] text-white shadow-md shadow-[#734bff]/25' : 'border-white/10 bg-[#0d0e1a] text-slate-400 hover:text-white'"
                  @click="companyFilter = status"
                >
                  {{ status }}
                </button>
              </div>

              <label class="flex h-10 items-center gap-2 rounded-xl border border-white/10 bg-[#0e0f1c] px-3.5 text-xs text-slate-300 sm:w-72">
                <SlidersHorizontal class="size-3.5 text-slate-500" />
                <input
                  v-model="companyQuery"
                  type="search"
                  placeholder="Filter companies..."
                  class="w-full bg-transparent text-xs text-white outline-none placeholder:text-slate-500"
                />
              </label>
            </div>

            <div class="space-y-4">
              <div
                v-if="filteredCompanies.length === 0"
                class="rounded-2xl border border-dashed border-white/15 bg-[#0d0e1a] p-8 text-center text-xs text-slate-400"
              >
                No companies match your search or status filter.
              </div>

              <article
                v-for="comp in filteredCompanies"
                :key="comp.id"
                class="space-y-3.5 rounded-2xl border border-white/10 bg-[#0d0e1a] p-5 transition hover:border-violet-400/35"
              >
                <div class="flex flex-wrap items-start justify-between gap-4">
                  <div class="flex items-start gap-3.5">
                    <CompanyLogo
                      :name="comp.name"
                      :logo-url="comp.logoUrl"
                      size-class="size-12 rounded-xl text-sm shadow-md"
                    />
                    <div class="space-y-1">
                      <div class="flex flex-wrap items-center gap-2">
                        <BaseBadge
                          :tone="
                            comp.verificationStatus === 'verified'
                              ? 'emerald'
                              : comp.verificationStatus === 'rejected'
                                ? 'amber'
                                : 'indigo'
                          "
                        >
                          {{ comp.verificationStatus }}
                        </BaseBadge>
                        <BaseBadge v-if="comp.isSample" tone="neutral">Sample</BaseBadge>
                        <span class="text-[11px] text-slate-400">· {{ comp.openRolesCount }} live roles</span>
                      </div>
                      <h2 class="text-base font-bold text-white">{{ comp.name }}</h2>
                      <p class="text-xs text-slate-400">
                        {{ comp.industry }} · {{ comp.location }} · {{ comp.size }}
                      </p>
                      <a
                        v-if="comp.website"
                        :href="comp.website"
                        target="_blank"
                        rel="noopener noreferrer"
                        class="inline-flex items-center gap-1 text-xs text-violet-300 hover:text-violet-200"
                      >
                        <Globe class="size-3" />
                        <span>{{ comp.website }}</span>
                        <ExternalLink class="size-3" />
                      </a>
                    </div>
                  </div>

                  <div class="flex flex-wrap items-center gap-2">
                    <button
                      type="button"
                      class="inline-flex h-8 items-center gap-1.5 rounded-full border border-emerald-500/35 bg-emerald-500/15 px-3.5 text-xs font-semibold text-emerald-300 transition hover:bg-emerald-500/25"
                      @click="setVerification(comp.id, 'VERIFIED')"
                    >
                      <CheckCircle2 class="size-3.5" />
                      <span>Verify</span>
                    </button>
                    <button
                      type="button"
                      class="inline-flex h-8 items-center gap-1.5 rounded-full border border-rose-500/35 bg-rose-500/10 px-3.5 text-xs font-semibold text-rose-300 transition hover:bg-rose-500/20"
                      @click="setVerification(comp.id, 'REJECTED')"
                    >
                      <XCircle class="size-3.5" />
                      <span>Reject</span>
                    </button>
                    <button
                      type="button"
                      class="grid size-8 place-items-center rounded-full text-slate-500 transition hover:bg-white/8 hover:text-slate-200"
                      title="Inspect job posts from this company"
                      @click="selectSection('jobs'); jobQuery = comp.name"
                    >
                      <MoreHorizontal class="size-4" />
                    </button>
                  </div>
                </div>

                <p class="rounded-xl border border-white/8 bg-[#080912] px-4 py-3 text-xs leading-5 text-slate-300">
                  {{ comp.description }}
                </p>

                <div class="flex flex-col gap-2.5 sm:flex-row sm:items-center sm:justify-between">
                  <div class="flex flex-wrap gap-1.5">
                    <span
                      v-for="check in comp.verificationChecks"
                      :key="check"
                      class="inline-flex items-center gap-1.5 rounded-lg border border-white/10 bg-[#121324] px-2.5 py-1 text-[11px] text-slate-300"
                    >
                      <FileText class="size-3 text-violet-400" />
                      <span>{{ check }}</span>
                    </span>
                  </div>

                  <label class="flex h-8 items-center gap-2 rounded-xl border border-white/10 bg-[#080912] px-3 text-xs text-slate-300 sm:w-72">
                    <FileText class="size-3.5 shrink-0 text-slate-500" />
                    <input
                      v-model="companyNotes[comp.id]"
                      type="text"
                      placeholder="Optional verification / rejection note..."
                      class="w-full bg-transparent text-xs text-white outline-none placeholder:text-slate-500"
                    />
                  </label>
                </div>
              </article>
            </div>
          </template>

          <!-- ===============================================================
               SECTION 3: JOB POSTS MODERATION
               =============================================================== -->
          <template v-else-if="activeSection === 'jobs'">
            <section class="flex flex-col gap-4 rounded-2xl border border-white/10 bg-[#0d0e1a] p-6 sm:flex-row sm:items-center sm:justify-between">
              <div>
                <div class="flex items-center gap-2 text-xs font-semibold text-emerald-300">
                  <Briefcase class="size-4" />
                  <span>Catalog Moderation</span>
                </div>
                <h1 class="mt-1.5 text-2xl font-extrabold text-white">Job Posts &amp; Featured Visibility</h1>
                <p class="mt-1 text-xs text-slate-400">
                  Publish, close, archive, or feature opportunities across all Cambodia employers.
                </p>
              </div>
              <div class="flex flex-wrap gap-2 text-xs">
                <span class="rounded-xl border border-emerald-500/25 bg-emerald-500/10 px-3 py-1.5 font-semibold text-emerald-300 tabular-nums">
                  {{ metrics?.publishedOpportunities ?? 0 }} Live
                </span>
                <span class="rounded-xl border border-violet-500/25 bg-violet-500/10 px-3 py-1.5 font-semibold text-violet-300 tabular-nums">
                  {{ featuredJobsCount }} Featured
                </span>
                <span class="rounded-xl border border-amber-500/25 bg-amber-500/10 px-3 py-1.5 font-semibold text-amber-300 tabular-nums">
                  {{ closedJobsCount }} Closed
                </span>
                <span v-if="archivedJobsCount > 0" class="rounded-xl border border-white/15 bg-white/5 px-3 py-1.5 font-semibold text-slate-300 tabular-nums">
                  {{ archivedJobsCount }} Archived
                </span>
              </div>
            </section>

            <div class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
              <div class="flex flex-wrap gap-1.5">
                <button
                  v-for="status in (['ALL', 'PUBLISHED', 'CLOSED', 'ARCHIVED', 'DRAFT'] as const)"
                  :key="status"
                  type="button"
                  class="rounded-full border px-4 py-1.5 text-xs font-semibold transition"
                  :class="jobFilter === status ? 'border-violet-400/50 bg-[#734bff] text-white shadow-md shadow-[#734bff]/25' : 'border-white/10 bg-[#0d0e1a] text-slate-400 hover:text-white'"
                  @click="jobFilter = status"
                >
                  {{ status }}
                </button>
              </div>

              <label class="flex h-10 items-center gap-2 rounded-xl border border-white/10 bg-[#0e0f1c] px-3.5 text-xs text-slate-300 sm:w-72">
                <Search class="size-3.5 text-slate-500" />
                <input
                  v-model="jobQuery"
                  type="search"
                  placeholder="Filter roles or companies..."
                  class="w-full bg-transparent text-xs text-white outline-none placeholder:text-slate-500"
                />
              </label>
            </div>

            <div class="space-y-3.5">
              <div
                v-if="filteredOpportunities.length === 0"
                class="rounded-2xl border border-dashed border-white/15 bg-[#0d0e1a] p-8 text-center text-xs text-slate-400"
              >
                No job posts match your search or status filter.
              </div>

              <article
                v-for="opp in filteredOpportunities"
                :key="opp.id"
                class="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-white/10 bg-[#0d0e1a] p-5 transition hover:border-violet-400/35"
              >
                <div class="flex items-start gap-3.5">
                  <CompanyLogo
                    :name="opp.companyName"
                    :logo-url="opp.companyLogoUrl"
                    size-class="size-11 rounded-xl text-xs"
                  />
                  <div>
                    <div class="flex flex-wrap items-center gap-1.5">
                      <BaseBadge :tone="opp.status === 'PUBLISHED' ? 'emerald' : opp.status === 'CLOSED' ? 'amber' : 'neutral'">
                        {{ opp.status }}
                      </BaseBadge>
                      <BaseBadge v-if="opp.featured" tone="indigo">
                        <Sparkles class="size-3" />
                        Featured
                      </BaseBadge>
                      <BaseBadge v-if="opp.isSample" tone="neutral">Sample</BaseBadge>
                    </div>
                    <h2 class="mt-1.5 text-sm font-bold text-white">{{ opp.title }}</h2>
                    <p class="text-xs text-slate-400">
                      {{ opp.companyName }} · {{ opp.type }} · {{ opp.location }} ({{ opp.workMode }}) · {{ opp.salaryRange }}
                    </p>
                  </div>
                </div>

                <div class="flex flex-wrap items-center gap-2">
                  <button
                    type="button"
                    class="inline-flex h-8 items-center gap-1.5 rounded-full border border-violet-500/35 bg-violet-500/15 px-3 text-xs font-semibold text-violet-200 transition hover:bg-violet-500/25"
                    @click="toggleOpportunityFeatured(opp)"
                  >
                    <Sparkles class="size-3.5" />
                    <span>{{ opp.featured ? 'Unfeature' : 'Feature' }}</span>
                  </button>
                  <button
                    v-if="opp.status !== 'PUBLISHED'"
                    type="button"
                    class="inline-flex h-8 items-center rounded-full border border-emerald-500/35 bg-emerald-500/15 px-3 text-xs font-semibold text-emerald-300 transition hover:bg-emerald-500/25"
                    @click="setOpportunityStatus(opp.id, 'PUBLISHED')"
                  >
                    Publish
                  </button>
                  <button
                    v-if="opp.status !== 'CLOSED'"
                    type="button"
                    class="inline-flex h-8 items-center rounded-full border border-amber-500/35 bg-amber-500/10 px-3 text-xs font-semibold text-amber-200 transition hover:bg-amber-500/20"
                    @click="setOpportunityStatus(opp.id, 'CLOSED')"
                  >
                    Close
                  </button>
                  <button
                    v-if="opp.status !== 'ARCHIVED'"
                    type="button"
                    class="inline-flex h-8 items-center rounded-full border border-rose-500/30 bg-rose-500/10 px-3 text-xs font-semibold text-rose-200 transition hover:bg-rose-500/20"
                    @click="setOpportunityStatus(opp.id, 'ARCHIVED')"
                  >
                    Archive
                  </button>
                </div>
              </article>
            </div>
          </template>

          <!-- ===============================================================
               SECTION 4: CANDIDATE REPORTS QUEUE
               =============================================================== -->
          <template v-else-if="activeSection === 'reports'">
            <section class="flex flex-col gap-4 rounded-2xl border border-white/10 bg-[#0d0e1a] p-6 sm:flex-row sm:items-center sm:justify-between">
              <div>
                <div class="flex items-center gap-2 text-xs font-semibold text-rose-300">
                  <Flag class="size-4" />
                  <span>Candidate Protection</span>
                </div>
                <h1 class="mt-1.5 text-2xl font-extrabold text-white">Safety &amp; Scam Reports Queue</h1>
                <p class="mt-1 text-xs text-slate-400">
                  Investigate suspicious job listings reported by candidates, close unsafe posts, and log audit notes.
                </p>
              </div>
              <div class="flex flex-wrap gap-2 text-xs">
                <span class="rounded-xl border border-rose-500/25 bg-rose-500/10 px-3 py-1.5 font-semibold text-rose-300 tabular-nums">
                  {{ openReportsList.length }} Open
                </span>
                <span class="rounded-xl border border-white/15 bg-white/5 px-3 py-1.5 font-semibold text-slate-300 tabular-nums">
                  {{ reports.length }} Total
                </span>
              </div>
            </section>

            <div class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
              <div class="flex flex-wrap gap-1.5">
                <button
                  v-for="status in (['ALL', 'OPEN', 'RESOLVED', 'DISMISSED'] as const)"
                  :key="status"
                  type="button"
                  class="rounded-full border px-4 py-1.5 text-xs font-semibold transition"
                  :class="reportFilter === status ? 'border-violet-400/50 bg-[#734bff] text-white shadow-md shadow-[#734bff]/25' : 'border-white/10 bg-[#0d0e1a] text-slate-400 hover:text-white'"
                  @click="reportFilter = status"
                >
                  {{ status }}
                </button>
              </div>

              <label class="flex h-10 items-center gap-2 rounded-xl border border-white/10 bg-[#0e0f1c] px-3.5 text-xs text-slate-300 sm:w-72">
                <Search class="size-3.5 text-slate-500" />
                <input
                  v-model="reportQuery"
                  type="search"
                  placeholder="Filter reports..."
                  class="w-full bg-transparent text-xs text-white outline-none placeholder:text-slate-500"
                />
              </label>
            </div>

            <div class="space-y-3.5">
              <div
                v-if="filteredReports.length === 0"
                class="rounded-2xl border border-dashed border-white/15 bg-[#0d0e1a] p-8 text-center text-xs text-slate-400"
              >
                No candidate safety reports match this filter.
              </div>

              <article
                v-for="rep in filteredReports"
                :key="rep.id"
                class="space-y-3 rounded-2xl border border-white/10 bg-[#0d0e1a] p-5 transition hover:border-violet-400/35"
              >
                <div class="flex flex-wrap items-start justify-between gap-4">
                  <div>
                    <div class="flex flex-wrap items-center gap-2">
                      <BaseBadge :tone="rep.status === 'OPEN' ? 'amber' : rep.status === 'RESOLVED' ? 'emerald' : 'neutral'">
                        {{ rep.status }}
                      </BaseBadge>
                      <span class="text-[11px] text-slate-400">{{ formatDate(rep.createdAt) }}</span>
                    </div>
                    <h2 class="mt-1.5 text-sm font-bold text-white">{{ rep.reason }}</h2>
                    <p class="mt-0.5 text-xs text-violet-300">
                      Target: {{ opportunityById.get(rep.opportunityId)?.title ?? rep.opportunityId }}
                      <span v-if="opportunityById.get(rep.opportunityId)">
                        · {{ opportunityById.get(rep.opportunityId)?.companyName }}
                      </span>
                    </p>
                    <p class="mt-2 rounded-xl border border-white/8 bg-[#080912] px-3.5 py-2.5 text-xs leading-5 text-slate-300">
                      {{ rep.description }}
                    </p>
                    <p v-if="rep.resolutionNote" class="mt-2 text-[11px] text-emerald-300">
                      Resolution note: {{ rep.resolutionNote }}
                    </p>
                  </div>

                  <div v-if="rep.status === 'OPEN'" class="flex flex-wrap gap-2">
                    <button
                      v-if="opportunityById.get(rep.opportunityId)?.status === 'PUBLISHED'"
                      type="button"
                      class="inline-flex h-8 items-center gap-1.5 rounded-full border border-rose-500/35 bg-rose-500/10 px-3 text-xs font-semibold text-rose-200 transition hover:bg-rose-500/20"
                      @click="setOpportunityStatus(rep.opportunityId, 'CLOSED')"
                    >
                      <ShieldAlert class="size-3.5" />
                      <span>Close Job</span>
                    </button>
                    <button
                      type="button"
                      class="inline-flex h-8 items-center rounded-full border border-emerald-500/35 bg-emerald-500/15 px-3 text-xs font-semibold text-emerald-300 transition hover:bg-emerald-500/25"
                      @click="resolveReport(rep.id, 'RESOLVED')"
                    >
                      Resolve
                    </button>
                    <button
                      type="button"
                      class="inline-flex h-8 items-center rounded-full border border-white/15 bg-white/5 px-3 text-xs font-semibold text-slate-300 transition hover:bg-white/10"
                      @click="resolveReport(rep.id, 'DISMISSED')"
                    >
                      Dismiss
                    </button>
                  </div>
                </div>

                <div v-if="rep.status === 'OPEN'">
                  <input
                    v-model="reportNotes[rep.id]"
                    type="text"
                    placeholder="Resolution note for audit log..."
                    class="h-8 w-full rounded-xl border border-white/10 bg-[#080912] px-3 text-xs text-white outline-none placeholder:text-slate-500 sm:max-w-md"
                  />
                </div>
              </article>
            </div>
          </template>

          <!-- ===============================================================
               SECTION 5: USERS & ACCESS DIRECTORY
               =============================================================== -->
          <template v-else-if="activeSection === 'users'">
            <section class="flex flex-col gap-4 rounded-2xl border border-white/10 bg-[#0d0e1a] p-6 sm:flex-row sm:items-center sm:justify-between">
              <div>
                <div class="flex items-center gap-2 text-xs font-semibold text-violet-300">
                  <Users class="size-4" />
                  <span>Identity &amp; Access Control</span>
                </div>
                <h1 class="mt-1.5 text-2xl font-extrabold text-white">User Accounts &amp; Suspension</h1>
                <p class="mt-1 text-xs text-slate-400">
                  Manage candidate, employer, and moderator accounts. Suspending an account revokes API access immediately.
                </p>
              </div>
              <div class="flex flex-wrap gap-2 text-xs">
                <span class="rounded-xl border border-white/15 bg-white/5 px-3 py-1.5 font-semibold text-slate-200 tabular-nums">
                  {{ candidateUsersCount }} Candidates
                </span>
                <span class="rounded-xl border border-emerald-500/25 bg-emerald-500/10 px-3 py-1.5 font-semibold text-emerald-300 tabular-nums">
                  {{ employerUsersCount }} Employers
                </span>
                <span v-if="suspendedUsersCount > 0" class="rounded-xl border border-rose-500/25 bg-rose-500/10 px-3 py-1.5 font-semibold text-rose-300 tabular-nums">
                  {{ suspendedUsersCount }} Suspended
                </span>
              </div>
            </section>

            <div class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
              <div class="flex flex-wrap gap-1.5">
                <button
                  v-for="roleFilter in (['ALL', 'CANDIDATE', 'EMPLOYER', 'ADMIN', 'SUSPENDED'] as const)"
                  :key="roleFilter"
                  type="button"
                  class="rounded-full border px-4 py-1.5 text-xs font-semibold transition"
                  :class="userFilter === roleFilter ? 'border-violet-400/50 bg-[#734bff] text-white shadow-md shadow-[#734bff]/25' : 'border-white/10 bg-[#0d0e1a] text-slate-400 hover:text-white'"
                  @click="userFilter = roleFilter"
                >
                  {{ roleFilter }}
                </button>
              </div>

              <label class="flex h-10 items-center gap-2 rounded-xl border border-white/10 bg-[#0e0f1c] px-3.5 text-xs text-slate-300 sm:w-72">
                <Search class="size-3.5 text-slate-500" />
                <input
                  v-model="userQuery"
                  type="search"
                  placeholder="Filter users by email or name..."
                  class="w-full bg-transparent text-xs text-white outline-none placeholder:text-slate-500"
                />
              </label>
            </div>

            <div class="space-y-3">
              <div
                v-if="filteredUsers.length === 0"
                class="rounded-2xl border border-dashed border-white/15 bg-[#0d0e1a] p-8 text-center text-xs text-slate-400"
              >
                No users match your search or role filter.
              </div>

              <article
                v-for="usr in filteredUsers"
                :key="usr.id"
                class="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-white/10 bg-[#0d0e1a] p-4 transition hover:border-violet-400/35 sm:p-5"
              >
                <div class="flex items-center gap-3.5">
                  <div class="grid size-10 shrink-0 place-items-center rounded-xl border border-white/12 bg-white/[0.04] text-xs font-bold text-violet-200">
                    {{ usr.displayName.slice(0, 2).toUpperCase() }}
                  </div>
                  <div>
                    <div class="flex flex-wrap items-center gap-2">
                      <BaseBadge :tone="usr.role === 'ADMIN' ? 'indigo' : usr.role === 'EMPLOYER' ? 'emerald' : 'neutral'">
                        {{ usr.role }}
                      </BaseBadge>
                      <BaseBadge :tone="usr.status === 'ACTIVE' ? 'emerald' : 'amber'">
                        {{ usr.status }}
                      </BaseBadge>
                      <BaseBadge v-if="authStore.user?.id === usr.id" tone="indigo">You</BaseBadge>
                    </div>
                    <h2 class="mt-1.5 text-sm font-bold text-white">{{ usr.displayName }}</h2>
                    <p class="text-xs text-slate-400">
                      {{ usr.email }} · Joined {{ formatDate(usr.createdAt) }}
                    </p>
                  </div>
                </div>

                <div class="flex items-center gap-2">
                  <button
                    v-if="usr.status === 'ACTIVE'"
                    type="button"
                    :disabled="authStore.user?.id === usr.id"
                    class="inline-flex h-8 items-center gap-1.5 rounded-full border border-rose-500/35 bg-rose-500/10 px-3.5 text-xs font-semibold text-rose-200 transition hover:bg-rose-500/20 disabled:cursor-not-allowed disabled:opacity-45"
                    @click="setUserStatus(usr, 'SUSPENDED')"
                  >
                    <UserX class="size-3.5" />
                    <span>Suspend</span>
                  </button>
                  <button
                    v-else
                    type="button"
                    class="inline-flex h-8 items-center gap-1.5 rounded-full border border-emerald-500/35 bg-emerald-500/15 px-3.5 text-xs font-semibold text-emerald-300 transition hover:bg-emerald-500/25"
                    @click="setUserStatus(usr, 'ACTIVE')"
                  >
                    <UserCheck class="size-3.5" />
                    <span>Activate</span>
                  </button>
                </div>
              </article>
            </div>
          </template>

          <!-- ===============================================================
               SECTION 6: SETTINGS & POLICIES
               =============================================================== -->
          <template v-else>
            <section class="rounded-2xl border border-white/10 bg-[#0d0e1a] p-6">
              <div class="flex items-center gap-2 text-xs font-semibold text-violet-300">
                <Settings class="size-4" />
                <span>Platform Configuration</span>
              </div>
              <h1 class="mt-1.5 text-2xl font-extrabold text-white">Security &amp; Moderation Settings</h1>
              <p class="mt-1 text-xs text-slate-400">
                Inspect active backend guardrails, upload limits, and your current moderator session.
              </p>
            </section>

            <section class="grid gap-5 lg:grid-cols-2">
              <div class="rounded-2xl border border-white/10 bg-[#0d0e1a] p-6 space-y-4">
                <div class="flex items-center gap-2.5">
                  <span class="grid size-9 place-items-center rounded-xl bg-violet-500/20 text-violet-300">
                    <Lock class="size-4" />
                  </span>
                  <div>
                    <h2 class="text-sm font-bold text-white">Security &amp; Access Guardrails</h2>
                    <p class="text-xs text-slate-400">Active Spring Security policy enforcement</p>
                  </div>
                </div>
                <ul class="space-y-2.5 text-xs text-slate-300">
                  <li class="flex items-center justify-between rounded-xl border border-white/8 bg-[#090a13] px-3.5 py-2.5">
                    <span>Admin self-registration</span>
                    <BaseBadge tone="emerald">Blocked (403)</BaseBadge>
                  </li>
                  <li class="flex items-center justify-between rounded-xl border border-white/8 bg-[#090a13] px-3.5 py-2.5">
                    <span>Session suspension check</span>
                    <BaseBadge tone="emerald">Enforced per request</BaseBadge>
                  </li>
                  <li class="flex items-center justify-between rounded-xl border border-white/8 bg-[#090a13] px-3.5 py-2.5">
                    <span>Company logos allowed</span>
                    <span class="font-medium text-slate-200">PNG / JPG / WebP · max 2 MB</span>
                  </li>
                  <li class="flex items-center justify-between rounded-xl border border-white/8 bg-[#090a13] px-3.5 py-2.5">
                    <span>Candidate CVs allowed</span>
                    <span class="font-medium text-slate-200">PDF / DOC / DOCX · max 5 MB</span>
                  </li>
                </ul>
              </div>

              <div class="rounded-2xl border border-white/10 bg-[#0d0e1a] p-6 space-y-4">
                <div class="flex items-center gap-2.5">
                  <span class="grid size-9 place-items-center rounded-xl bg-sky-500/20 text-sky-300">
                    <ShieldCheck class="size-4" />
                  </span>
                  <div>
                    <h2 class="text-sm font-bold text-white">Moderator Session</h2>
                    <p class="text-xs text-slate-400">Current signed-in administrator details</p>
                  </div>
                </div>
                <div class="space-y-2 rounded-xl border border-white/8 bg-[#090a13] p-4 text-xs">
                  <p class="text-slate-400">
                    Account: <span class="font-semibold text-white">{{ authStore.user?.email }}</span>
                  </p>
                  <p class="text-slate-400">
                    Role: <span class="font-semibold text-violet-300">{{ authStore.user?.role }}</span>
                  </p>
                  <p class="text-slate-400">
                    Tracked Applications:
                    <span class="font-semibold text-emerald-300 tabular-nums">{{ metrics?.totalApplications ?? 0 }}</span>
                  </p>
                </div>
                <button
                  type="button"
                  class="button button--outline button--sm border-white/15 bg-white/5 text-xs text-slate-200"
                  @click="selectSection('dashboard')"
                >
                  Back to Dashboard Overview
                </button>
              </div>
            </section>
          </template>
        </template>
      </main>
    </div>
  </div>
</template>
