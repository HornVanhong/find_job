<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  ArrowRight,
  BarChart3,
  Bell,
  Briefcase,
  Building2,
  CheckCircle2,
  ChevronDown,
  Clock,
  Compass,
  ExternalLink,
  FileText,
  Home,
  ImagePlus,
  LogOut,
  Mail,
  MapPin,
  Menu,
  Pencil,
  Phone,
  Plus,
  Rocket,
  Search,
  Send,
  Settings,
  ShieldCheck,
  Trash2,
  Upload,
  Users,
  X,
} from 'lucide-vue-next'
import type { ApexOptions } from 'apexcharts'
import ApexChart from '@/components/common/ApexChart.vue'
import AppFooter from '@/components/common/AppFooter.vue'
import BaseBadge from '@/components/common/BaseBadge.vue'
import CompanyLogo from '@/components/common/CompanyLogo.vue'
import { ApiClientError, apiRequest } from '@/api/client'
import { useAuthStore } from '@/stores/auth'
import { useOpportunityStore } from '@/stores/opportunities'
import { getCompanyMonogram, validateCompanyLogoFile } from '@/utils/companyImage'
import { normalizeGoogleMapsLink } from '@/utils/googleMapsLink'
import { formatTelegramHandleLabel, normalizeTelegramLink } from '@/utils/telegramLink'

interface CompanyProfile {
  id: string
  name: string
  industry: string
  location: string
  size: string
  verificationStatus: string
  verificationChecks: string[]
  description: string
  website: string | null
  logoUrl: string | null
  openRolesCount: number
}

interface EmployerOpportunity {
  id: string
  title: string
  summary: string
  type: string
  experienceLevel: string
  location: string
  workMode: string
  salaryRange: string
  salaryMin: number
  salaryMax: number
  status: 'DRAFT' | 'PUBLISHED' | 'CLOSED' | 'ARCHIVED'
  deadline: string
  telegramUrl?: string | null
  mapUrl?: string | null
  responsibilities: string[]
  requiredSkills: string[]
  readinessChecklist: string[]
}

interface EmployerApplication {
  id: string
  opportunityId: string
  opportunityTitle: string
  fullName: string
  email: string
  phone: string
  location: string
  coverLetter?: string
  status: string
  appliedAt: string
  cvDocument?: {
    id: string
    originalName: string
    contentUrl: string
  }
}

type EmployerSection = 'dashboard' | 'jobs' | 'applicants' | 'company' | 'analytics'
type DashboardSubTab = 'jobs' | 'applicants' | 'company'

const router = useRouter()
const authStore = useAuthStore()
const opportunityStore = useOpportunityStore()

const activeSection = ref<EmployerSection>('dashboard')
const dashboardTab = ref<DashboardSubTab>('applicants')
const mobileSidebarOpen = ref(false)
const notificationsOpen = ref(false)
const accountMenuOpen = ref(false)
const globalSearchInput = ref<HTMLInputElement | null>(null)
const globalQuery = ref('')

const isLoading = ref(false)
const statusMessage = ref('')
const errorMessage = ref('')

const company = ref<CompanyProfile | null>(null)
const jobs = ref<EmployerOpportunity[]>([])
const applicants = ref<EmployerApplication[]>([])

// Filters
const applicantQuery = ref('')
const applicantStatusFilter = ref<'ALL' | 'SUBMITTED' | 'IN_REVIEW' | 'INTERVIEW' | 'HIRED' | 'REJECTED'>('ALL')
const jobQuery = ref('')
const jobStatusFilter = ref<'ALL' | 'PUBLISHED' | 'CLOSED' | 'DRAFT' | 'ARCHIVED'>('ALL')

// Company profile form
const companyName = ref('')
const companyIndustry = ref('Software & Cloud Services')
const companyLocation = ref('Phnom Penh')
const companySize = ref('10–50 employees')
const companyWebsite = ref('')
const companyDescription = ref('')
const logoInputRef = ref<HTMLInputElement | null>(null)
const isDraggingLogo = ref(false)
const isUploadingLogo = ref(false)
const logoErrorMessage = ref('')
const pendingLogoFile = ref<File | null>(null)
const pendingLogoPreviewUrl = ref<string | null>(null)

const displayedLogoUrl = computed(
  () => pendingLogoPreviewUrl.value || company.value?.logoUrl || null,
)

// Create / Edit job form
const showCreateJob = ref(false)
const editingJobId = ref<string | null>(null)
const confirmDeleteJobId = ref<string | null>(null)
const jobTitle = ref('')
const jobSummary = ref('')
const jobType = ref('Full-time')
const jobLevel = ref('Entry-level')
const jobLocation = ref('Phnom Penh')
const jobWorkMode = ref('Hybrid')
const jobSalaryMin = ref(400)
const jobSalaryMax = ref(700)
const jobDeadline = ref('Open until filled')
const jobTelegramUrl = ref('')
const jobMapUrl = ref('')
const jobSkills = ref('Vue 3, TypeScript, SQL')
const jobResponsibilities = ref('Collaborate on product modules\nWrite tests and clean documentation')
const jobReadiness = ref('1 portfolio or capstone project\nFamiliarity with Git workflows')

const stageNotes = ref<Record<string, string>>({})

const publishedJobsCount = computed(
  () => jobs.value.filter((j) => j.status === 'PUBLISHED').length,
)
const closedJobsCount = computed(() => jobs.value.filter((j) => j.status === 'CLOSED').length)
const submittedApplicantsCount = computed(
  () => applicants.value.filter((a) => a.status === 'SUBMITTED').length,
)
const inReviewApplicantsCount = computed(
  () => applicants.value.filter((a) => a.status === 'IN_REVIEW').length,
)
const interviewApplicantsCount = computed(
  () => applicants.value.filter((a) => a.status === 'INTERVIEW').length,
)
const hiredApplicantsCount = computed(
  () => applicants.value.filter((a) => a.status === 'HIRED').length,
)
const rejectedApplicantsCount = computed(
  () => applicants.value.filter((a) => a.status === 'REJECTED').length,
)

const filteredApplicants = computed(() => {
  const q = (globalQuery.value.trim() || applicantQuery.value.trim()).toLowerCase()
  return applicants.value.filter((app) => {
    const matchesStatus =
      applicantStatusFilter.value === 'ALL' || app.status === applicantStatusFilter.value
    const matchesQuery =
      !q ||
      [app.fullName, app.email, app.phone, app.location, app.opportunityTitle]
        .join(' ')
        .toLowerCase()
        .includes(q)
    return matchesStatus && matchesQuery
  })
})

const filteredJobs = computed(() => {
  const q = (globalQuery.value.trim() || jobQuery.value.trim()).toLowerCase()
  return jobs.value.filter((job) => {
    const matchesStatus = jobStatusFilter.value === 'ALL' || job.status === jobStatusFilter.value
    const matchesQuery =
      !q ||
      [job.title, job.type, job.location, job.workMode, ...(job.requiredSkills ?? [])]
        .join(' ')
        .toLowerCase()
        .includes(q)
    return matchesStatus && matchesQuery
  })
})

const companyDisplayName = computed(
  () => company.value?.name || authStore.user?.companyName || authStore.user?.fullName || 'Employer Workspace',
)

const verificationBadgeLabel = computed(() => {
  if (company.value?.verificationStatus === 'verified') return 'Verified Company'
  if (company.value?.verificationStatus === 'rejected') return 'Verification Declined'
  return 'Verification Pending'
})

const verificationTone = computed(() => {
  if (company.value?.verificationStatus === 'verified') return 'emerald'
  if (company.value?.verificationStatus === 'rejected') return 'amber'
  return 'indigo'
})

const pipelineChartSeries = computed(() => [
  {
    name: 'Candidates',
    data: [
      submittedApplicantsCount.value,
      inReviewApplicantsCount.value,
      interviewApplicantsCount.value,
      hiredApplicantsCount.value,
      rejectedApplicantsCount.value,
    ],
  },
])

const pipelineChartOptions = computed<ApexOptions>(() => ({
  chart: { type: 'bar', height: 260 },
  plotOptions: {
    bar: {
      horizontal: true,
      distributed: true,
      borderRadius: 8,
      barHeight: '56%',
    },
  },
  colors: ['#8b5cf6', '#f59e0b', '#38bdf8', '#10b981', '#f43f5e'],
  dataLabels: {
    enabled: true,
    style: { colors: ['#f8fafc'], fontSize: '12px', fontWeight: '700' },
  },
  legend: { show: false },
  grid: {
    borderColor: 'rgba(255,255,255,0.08)',
    xaxis: { lines: { show: true } },
    yaxis: { lines: { show: false } },
  },
  xaxis: {
    categories: ['Submitted', 'In Review', 'Interview', 'Hired', 'Rejected'],
    labels: { style: { colors: '#94a3b8', fontSize: '11px' } },
    axisBorder: { show: false },
    axisTicks: { show: false },
  },
  yaxis: {
    labels: { style: { colors: '#e2e8f0', fontSize: '12px', fontWeight: 600 } },
  },
  tooltip: { theme: 'dark' },
}))

const rolesTelegramCount = computed(() => jobs.value.filter((j) => Boolean(j.telegramUrl)).length)
const rolesMapCount = computed(() => jobs.value.filter((j) => Boolean(j.mapUrl)).length)

const reachabilityChartSeries = computed(() => [
  {
    name: 'Job Posts',
    data: [
      publishedJobsCount.value,
      closedJobsCount.value,
      rolesTelegramCount.value,
      rolesMapCount.value,
    ],
  },
])

const reachabilityChartOptions = computed<ApexOptions>(() => ({
  chart: { type: 'bar', height: 260 },
  plotOptions: {
    bar: {
      distributed: true,
      borderRadius: 8,
      columnWidth: '46%',
    },
  },
  colors: ['#10b981', '#64748b', '#38bdf8', '#8b5cf6'],
  dataLabels: {
    enabled: true,
    style: { colors: ['#f8fafc'], fontSize: '12px', fontWeight: '700' },
  },
  legend: { show: false },
  grid: {
    borderColor: 'rgba(255,255,255,0.08)',
    strokeDashArray: 4,
  },
  xaxis: {
    categories: ['Published', 'Closed', 'Telegram Link', 'Interview Map'],
    labels: { style: { colors: '#94a3b8', fontSize: '11px' } },
    axisBorder: { show: false },
    axisTicks: { show: false },
  },
  yaxis: {
    forceNiceScale: true,
    labels: {
      formatter: (val) => String(Math.round(val)),
      style: { colors: '#94a3b8', fontSize: '11px' },
    },
  },
  tooltip: { theme: 'dark' },
}))

const applicantsPerJobData = computed(() => {
  const counts = new Map<string, number>()
  for (const job of jobs.value) {
    counts.set(job.id, 0)
  }
  for (const app of applicants.value) {
    counts.set(app.opportunityId, (counts.get(app.opportunityId) ?? 0) + 1)
  }
  return jobs.value.map((job) => ({
    label: job.title.length > 22 ? `${job.title.slice(0, 20)}…` : job.title,
    count: counts.get(job.id) ?? 0,
  }))
})

const applicantsByJobSeries = computed(() => [
  {
    name: 'Applicants',
    data: applicantsPerJobData.value.map((item) => item.count),
  },
])

const applicantsByJobOptions = computed<ApexOptions>(() => ({
  chart: { type: 'area', height: 240 },
  stroke: { curve: 'smooth', width: 3 },
  colors: ['#8b5cf6'],
  fill: {
    type: 'gradient',
    gradient: {
      shadeIntensity: 1,
      opacityFrom: 0.45,
      opacityTo: 0.05,
      stops: [0, 95, 100],
    },
  },
  markers: { size: 5, colors: ['#a78bfa'], strokeColors: '#0d0e1a', strokeWidth: 2 },
  dataLabels: { enabled: false },
  grid: { borderColor: 'rgba(255,255,255,0.08)', strokeDashArray: 4 },
  xaxis: {
    categories: applicantsPerJobData.value.map((item) => item.label),
    labels: { style: { colors: '#94a3b8', fontSize: '11px' } },
    axisBorder: { show: false },
    axisTicks: { show: false },
  },
  yaxis: {
    forceNiceScale: true,
    labels: {
      formatter: (val) => String(Math.round(val)),
      style: { colors: '#94a3b8', fontSize: '11px' },
    },
  },
  tooltip: { theme: 'dark' },
}))

function applicantTone(status: string): 'indigo' | 'amber' | 'emerald' | 'neutral' {
  if (status === 'HIRED') return 'emerald'
  if (status === 'IN_REVIEW' || status === 'SUBMITTED') return 'indigo'
  if (status === 'INTERVIEW') return 'amber'
  return 'neutral'
}

function formatRelativeTime(iso: string): string {
  try {
    const diffMs = Date.now() - new Date(iso).getTime()
    const mins = Math.max(1, Math.floor(diffMs / 60_000))
    if (mins < 60) return `${mins}m ago`
    const hrs = Math.floor(mins / 60)
    if (hrs < 24) return `${hrs} hour${hrs === 1 ? '' : 's'} ago`
    const days = Math.floor(hrs / 24)
    if (days < 30) return `${days} day${days === 1 ? '' : 's'} ago`
    return new Date(iso).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' })
  } catch {
    return iso
  }
}

function selectSection(section: EmployerSection): void {
  activeSection.value = section
  mobileSidebarOpen.value = false
  notificationsOpen.value = false
  accountMenuOpen.value = false
  if (section === 'jobs') dashboardTab.value = 'jobs'
  if (section === 'applicants') dashboardTab.value = 'applicants'
  if (section === 'company') dashboardTab.value = 'company'
}

function switchDashboardTab(tab: DashboardSubTab): void {
  dashboardTab.value = tab
}

async function loadWorkspace(): Promise<void> {
  if (!authStore.isEmployer) return
  isLoading.value = true
  errorMessage.value = ''
  try {
    company.value = await apiRequest<CompanyProfile>('/api/v1/employer/company')
    companyName.value = company.value.name
    companyIndustry.value = company.value.industry
    companyLocation.value = company.value.location
    companySize.value = company.value.size
    companyWebsite.value = company.value.website ?? ''
    companyDescription.value = company.value.description

    const [loadedJobs, loadedApps] = await Promise.all([
      apiRequest<EmployerOpportunity[]>('/api/v1/employer/opportunities'),
      apiRequest<EmployerApplication[]>('/api/v1/employer/applications'),
    ])
    jobs.value = loadedJobs
    applicants.value = loadedApps
    if (loadedApps.length === 0 && loadedJobs.length > 0 && dashboardTab.value === 'applicants') {
      dashboardTab.value = 'jobs'
    }
  } catch (err) {
    if (err instanceof ApiClientError && err.code === 'COMPANY_NOT_FOUND') {
      company.value = null
      activeSection.value = 'company'
    } else if (err instanceof ApiClientError) {
      errorMessage.value = err.message
    }
  } finally {
    isLoading.value = false
  }
}

function clearPendingLogo(): void {
  if (pendingLogoPreviewUrl.value && typeof URL !== 'undefined') {
    URL.revokeObjectURL(pendingLogoPreviewUrl.value)
  }
  pendingLogoPreviewUrl.value = null
  pendingLogoFile.value = null
}

async function uploadLogoToServer(file: File): Promise<CompanyProfile> {
  const formData = new FormData()
  formData.append('file', file)
  return apiRequest<CompanyProfile>('/api/v1/employer/company/logo', {
    method: 'POST',
    body: formData,
  })
}

async function handleLogoSelection(file: File | undefined): Promise<void> {
  if (!file) return
  logoErrorMessage.value = ''
  errorMessage.value = ''
  statusMessage.value = ''

  const validationError = validateCompanyLogoFile(file)
  if (validationError) {
    logoErrorMessage.value = validationError
    return
  }

  if (!company.value) {
    clearPendingLogo()
    pendingLogoFile.value = file
    if (typeof URL !== 'undefined') {
      pendingLogoPreviewUrl.value = URL.createObjectURL(file)
    }
    statusMessage.value =
      'Image selected. Click "Save Company Profile" to create your profile and upload the logo.'
    return
  }

  isUploadingLogo.value = true
  try {
    const updated = await uploadLogoToServer(file)
    company.value = updated
    clearPendingLogo()
    statusMessage.value = 'Company image uploaded successfully.'
    opportunityStore.showToast('Company image updated', 'emerald')
    await opportunityStore.bootstrapBackendData()
  } catch (err) {
    logoErrorMessage.value =
      err instanceof ApiClientError ? err.message : 'Unable to upload company image.'
  } finally {
    isUploadingLogo.value = false
  }
}

function onLogoInputChange(event: Event): void {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  target.value = ''
  void handleLogoSelection(file)
}

function onLogoDrop(event: DragEvent): void {
  isDraggingLogo.value = false
  const file = event.dataTransfer?.files?.[0]
  void handleLogoSelection(file)
}

async function removeCompanyLogo(): Promise<void> {
  logoErrorMessage.value = ''
  errorMessage.value = ''
  statusMessage.value = ''

  if (!company.value) {
    clearPendingLogo()
    return
  }

  isUploadingLogo.value = true
  try {
    const updated = await apiRequest<CompanyProfile>('/api/v1/employer/company/logo', {
      method: 'DELETE',
    })
    company.value = updated
    clearPendingLogo()
    statusMessage.value = 'Company image removed.'
    opportunityStore.showToast('Company image removed', 'indigo')
    await opportunityStore.bootstrapBackendData()
  } catch (err) {
    logoErrorMessage.value =
      err instanceof ApiClientError ? err.message : 'Unable to remove company image.'
  } finally {
    isUploadingLogo.value = false
  }
}

async function saveCompanyProfile(): Promise<void> {
  errorMessage.value = ''
  logoErrorMessage.value = ''
  statusMessage.value = ''
  try {
    let saved = await apiRequest<CompanyProfile>('/api/v1/employer/company', {
      method: 'PUT',
      body: JSON.stringify({
        name: companyName.value,
        industry: companyIndustry.value,
        location: companyLocation.value,
        size: companySize.value,
        website: companyWebsite.value || undefined,
        description: companyDescription.value,
      }),
    })
    if (pendingLogoFile.value) {
      saved = await uploadLogoToServer(pendingLogoFile.value)
      clearPendingLogo()
    }
    company.value = saved
    statusMessage.value = 'Company profile saved.'
    opportunityStore.showToast('Employer company profile saved', 'emerald')
    await authStore.refreshSession()
    await Promise.all([loadWorkspace(), opportunityStore.bootstrapBackendData()])
  } catch (err) {
    errorMessage.value = err instanceof ApiClientError ? err.message : 'Unable to save company profile.'
  }
}

function resetJobForm(): void {
  editingJobId.value = null
  jobTitle.value = ''
  jobSummary.value = ''
  jobType.value = 'Full-time'
  jobLevel.value = 'Entry-level'
  jobLocation.value = 'Phnom Penh'
  jobWorkMode.value = 'Hybrid'
  jobSalaryMin.value = 400
  jobSalaryMax.value = 700
  jobDeadline.value = 'Open until filled'
  jobTelegramUrl.value = ''
  jobMapUrl.value = ''
  jobSkills.value = 'Vue 3, TypeScript, SQL'
  jobResponsibilities.value = 'Collaborate on product modules\nWrite tests and clean documentation'
  jobReadiness.value = '1 portfolio or capstone project\nFamiliarity with Git workflows'
}

function openPostNewJob(): void {
  mobileSidebarOpen.value = false
  errorMessage.value = ''
  statusMessage.value = ''
  if (activeSection.value !== 'dashboard' && activeSection.value !== 'jobs') {
    activeSection.value = 'jobs'
  }
  if (activeSection.value === 'dashboard') {
    dashboardTab.value = 'jobs'
  }
  if (showCreateJob.value && !editingJobId.value) {
    showCreateJob.value = false
    resetJobForm()
    return
  }
  resetJobForm()
  showCreateJob.value = true
}

function startEditJob(job: EmployerOpportunity): void {
  errorMessage.value = ''
  statusMessage.value = ''
  confirmDeleteJobId.value = null
  if (activeSection.value === 'dashboard') {
    dashboardTab.value = 'jobs'
  } else {
    activeSection.value = 'jobs'
  }
  editingJobId.value = job.id
  jobTitle.value = job.title
  jobSummary.value = job.summary ?? ''
  jobType.value = job.type
  jobLevel.value = job.experienceLevel
  jobLocation.value = job.location
  jobWorkMode.value = job.workMode
  jobSalaryMin.value = job.salaryMin ?? 0
  jobSalaryMax.value = job.salaryMax ?? 0
  jobDeadline.value = job.deadline || 'Open until filled'
  jobTelegramUrl.value = job.telegramUrl ?? ''
  jobMapUrl.value = job.mapUrl ?? ''
  jobSkills.value = (job.requiredSkills ?? []).join(', ')
  jobResponsibilities.value = (job.responsibilities ?? []).join('\n')
  jobReadiness.value = (job.readinessChecklist ?? []).join('\n')
  showCreateJob.value = true
}

async function saveJob(): Promise<void> {
  errorMessage.value = ''
  statusMessage.value = ''
  let normalizedTelegram: string | null = null
  let normalizedMap: string | null = null
  try {
    normalizedTelegram = normalizeTelegramLink(jobTelegramUrl.value)
    normalizedMap = normalizeGoogleMapsLink(jobMapUrl.value)
  } catch (err) {
    errorMessage.value = err instanceof Error ? err.message : 'Invalid contact or map link.'
    return
  }

  const isEditing = Boolean(editingJobId.value)
  const endpoint = isEditing
    ? `/api/v1/employer/opportunities/${editingJobId.value}`
    : '/api/v1/employer/opportunities'

  try {
    const salaryRange = `$${jobSalaryMin.value} – $${jobSalaryMax.value} / mo`
    await apiRequest<EmployerOpportunity>(endpoint, {
      method: isEditing ? 'PATCH' : 'POST',
      body: JSON.stringify({
        title: jobTitle.value,
        summary: jobSummary.value,
        type: jobType.value,
        experienceLevel: jobLevel.value,
        location: jobLocation.value,
        workMode: jobWorkMode.value,
        salaryRange,
        salaryMin: Number(jobSalaryMin.value),
        salaryMax: Number(jobSalaryMax.value),
        deadline: jobDeadline.value,
        telegramUrl: normalizedTelegram ?? '',
        mapUrl: normalizedMap ?? '',
        requiredSkills: jobSkills.value
          .split(',')
          .map((s) => s.trim())
          .filter(Boolean),
        responsibilities: jobResponsibilities.value
          .split('\n')
          .map((s) => s.trim())
          .filter(Boolean),
        readinessChecklist: jobReadiness.value
          .split('\n')
          .map((s) => s.trim())
          .filter(Boolean),
      }),
    })
    showCreateJob.value = false
    resetJobForm()
    opportunityStore.showToast(
      isEditing ? 'Opportunity updated' : 'Job published to catalog',
      'emerald',
    )
    await Promise.all([loadWorkspace(), opportunityStore.bootstrapBackendData()])
  } catch (err) {
    errorMessage.value = err instanceof ApiClientError ? err.message : 'Unable to save job.'
  }
}

async function deleteJob(jobId: string): Promise<void> {
  errorMessage.value = ''
  statusMessage.value = ''
  try {
    await apiRequest<void>(`/api/v1/employer/opportunities/${jobId}`, {
      method: 'DELETE',
    })
    if (editingJobId.value === jobId) {
      showCreateJob.value = false
      resetJobForm()
    }
    confirmDeleteJobId.value = null
    opportunityStore.showToast('Opportunity deleted', 'indigo')
    await Promise.all([loadWorkspace(), opportunityStore.bootstrapBackendData()])
  } catch (err) {
    errorMessage.value = err instanceof ApiClientError ? err.message : 'Unable to delete job.'
  }
}

async function toggleJobStatus(job: EmployerOpportunity): Promise<void> {
  const nextStatus = job.status === 'PUBLISHED' ? 'CLOSED' : 'PUBLISHED'
  try {
    await apiRequest(`/api/v1/employer/opportunities/${job.id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status: nextStatus }),
    })
    opportunityStore.showToast(`Opportunity marked ${nextStatus}`, 'indigo')
    await Promise.all([loadWorkspace(), opportunityStore.bootstrapBackendData()])
  } catch (err) {
    errorMessage.value = err instanceof ApiClientError ? err.message : 'Unable to update job status.'
  }
}

async function updateApplicantStage(appId: string, status: string): Promise<void> {
  try {
    await apiRequest(`/api/v1/employer/applications/${appId}/status`, {
      method: 'PATCH',
      body: JSON.stringify({
        status,
        note: stageNotes.value[appId] || undefined,
      }),
    })
    opportunityStore.showToast(`Applicant moved to ${status}`, 'emerald')
    await loadWorkspace()
  } catch (err) {
    errorMessage.value = err instanceof ApiClientError ? err.message : 'Unable to update stage.'
  }
}

async function handleLogout(): Promise<void> {
  await authStore.logout()
  opportunityStore.showToast('Signed out of Employer Portal', 'indigo')
  await router.push('/auth')
}

function handleGlobalShortcut(event: KeyboardEvent): void {
  if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === 'k') {
    event.preventDefault()
    globalSearchInput.value?.focus()
  } else if (event.key === 'Escape') {
    notificationsOpen.value = false
    accountMenuOpen.value = false
    mobileSidebarOpen.value = false
  }
}

onMounted(async () => {
  window.addEventListener('keydown', handleGlobalShortcut)
  if (!authStore.initialized) {
    await authStore.refreshSession()
  }
  await loadWorkspace()
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleGlobalShortcut)
  clearPendingLogo()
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

    <!-- Left SaaS Sidebar -->
    <aside
      class="fixed inset-y-0 left-0 z-50 flex w-64 shrink-0 flex-col justify-between border-r border-white/10 bg-[#080811] px-4 py-5 transition-transform duration-200 lg:sticky lg:top-0 lg:h-screen lg:translate-x-0"
      :class="mobileSidebarOpen ? 'translate-x-0' : '-translate-x-full'"
      aria-label="Employer navigation"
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
            <span class="text-lg font-extrabold tracking-tight text-white">NextStep</span>
          </RouterLink>
          <button
            type="button"
            class="rounded-lg p-1.5 text-slate-400 hover:bg-white/10 hover:text-white lg:hidden"
            aria-label="Close employer menu"
            @click="mobileSidebarOpen = false"
          >
            <X class="size-4" />
          </button>
        </div>

        <!-- Primary Nav -->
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
              :class="activeSection === 'jobs' ? 'bg-white/20 text-white' : 'bg-white/8 text-slate-300'"
            >
              {{ jobs.length }}
            </span>
          </button>

          <button
            type="button"
            class="flex w-full items-center justify-between rounded-xl px-3.5 py-2.5 text-sm font-medium transition"
            :class="
              activeSection === 'applicants'
                ? 'bg-gradient-to-r from-[#6f49ff] to-[#5734e2] font-semibold text-white shadow-lg shadow-[#6f49ff]/30'
                : 'text-slate-400 hover:bg-white/[0.05] hover:text-slate-100'
            "
            @click="selectSection('applicants')"
          >
            <span class="flex items-center gap-3">
              <Users class="size-4" />
              <span>Applicants</span>
            </span>
            <span
              class="rounded-full px-2 py-0.5 text-[10px] font-bold tabular-nums"
              :class="
                activeSection === 'applicants'
                  ? 'bg-white/20 text-white'
                  : applicants.length > 0
                    ? 'bg-[#734bff]/35 text-violet-200'
                    : 'bg-white/8 text-slate-400'
              "
            >
              {{ applicants.length }}
            </span>
          </button>

          <button
            type="button"
            class="flex w-full items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-medium transition"
            :class="
              activeSection === 'company'
                ? 'bg-gradient-to-r from-[#6f49ff] to-[#5734e2] font-semibold text-white shadow-lg shadow-[#6f49ff]/30'
                : 'text-slate-400 hover:bg-white/[0.05] hover:text-slate-100'
            "
            @click="selectSection('company')"
          >
            <Building2 class="size-4" />
            <span>Company Profile</span>
          </button>

          <button
            type="button"
            class="flex w-full items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-medium transition"
            :class="
              activeSection === 'analytics'
                ? 'bg-gradient-to-r from-[#6f49ff] to-[#5734e2] font-semibold text-white shadow-lg shadow-[#6f49ff]/30'
                : 'text-slate-400 hover:bg-white/[0.05] hover:text-slate-100'
            "
            @click="selectSection('analytics')"
          >
            <BarChart3 class="size-4" />
            <span>Analytics</span>
          </button>

          <div class="my-2 border-t border-white/8 pt-2">
            <RouterLink
              to="/jobs"
              class="flex w-full items-center justify-between rounded-xl px-3.5 py-2.5 text-sm font-medium text-slate-400 transition hover:bg-white/[0.05] hover:text-slate-100"
            >
              <span class="flex items-center gap-3">
                <Compass class="size-4" />
                <span>Live Job Board</span>
              </span>
              <span class="rounded border border-white/10 bg-white/[0.04] px-1.5 py-0.5 text-[10px] font-semibold text-slate-400">
                Public
              </span>
            </RouterLink>
          </div>
        </nav>
      </div>

      <!-- Bottom Promo Card + Account -->
      <div class="space-y-4">
        <div
          class="relative overflow-hidden rounded-2xl border border-violet-500/25 bg-gradient-to-br from-[#1b153c] via-[#121028] to-[#0a0a16] p-4 shadow-lg"
        >
          <div
            class="pointer-events-none absolute -top-6 -right-6 size-24 rounded-full bg-[#734bff]/30 blur-2xl"
            aria-hidden="true"
          ></div>
          <div class="relative flex justify-center">
            <div
              class="grid size-11 place-items-center rounded-2xl border border-violet-400/35 bg-gradient-to-br from-[#8b5cf6]/35 to-[#4f32c8]/30 text-violet-200 shadow-inner"
            >
              <Rocket class="size-5" />
            </div>
          </div>
          <p class="mt-3 text-center text-xs leading-4 font-bold text-white">
            Find the best talent for your team
          </p>
          <button
            v-if="authStore.isEmployer && company"
            type="button"
            class="mt-3 flex h-8 w-full items-center justify-center gap-1.5 rounded-xl bg-gradient-to-r from-[#734bff] to-[#5a35e6] text-xs font-semibold text-white shadow-md shadow-[#734bff]/35 transition hover:brightness-110"
            @click="openPostNewJob"
          >
            <span>Post a New Job</span>
            <ArrowRight class="size-3.5" />
          </button>
          <RouterLink
            v-else
            to="/auth"
            class="mt-3 flex h-8 w-full items-center justify-center gap-1.5 rounded-xl bg-gradient-to-r from-[#734bff] to-[#5a35e6] text-xs font-semibold text-white shadow-md shadow-[#734bff]/35"
          >
            <span>Employer Sign In</span>
            <ArrowRight class="size-3.5" />
          </RouterLink>
        </div>

        <div v-if="authStore.isEmployer" class="border-t border-white/10 pt-3">
          <button
            type="button"
            class="flex w-full items-center gap-2.5 rounded-xl px-3 py-2 text-xs font-medium text-slate-400 transition hover:bg-white/[0.05] hover:text-rose-300"
            @click="handleLogout"
          >
            <LogOut class="size-4" />
            <span>Log out</span>
          </button>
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
            aria-label="Open employer menu"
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
              placeholder="Search applicants, jobs..."
              class="w-full bg-transparent text-xs text-white outline-none placeholder:text-slate-500"
            />
            <kbd
              class="hidden shrink-0 rounded-md border border-white/10 bg-white/[0.04] px-1.5 py-0.5 font-mono text-[10px] text-slate-400 sm:inline-block"
            >
              ⌘ K
            </kbd>
          </label>
        </div>

        <div class="flex items-center gap-2.5">
          <!-- Bell Notifications -->
          <div class="relative">
            <button
              type="button"
              class="relative grid size-9 place-items-center rounded-xl border border-white/10 bg-[#10101e] text-slate-300 transition hover:border-violet-400/40 hover:text-white"
              aria-label="Employer notifications"
              @click="notificationsOpen = !notificationsOpen; accountMenuOpen = false"
            >
              <Bell class="size-4" />
              <span
                v-if="submittedApplicantsCount > 0"
                class="absolute top-1.5 right-1.5 size-2 rounded-full bg-rose-500 ring-2 ring-[#080811]"
              ></span>
            </button>

            <div
              v-if="notificationsOpen"
              class="absolute right-0 mt-2 w-72 rounded-2xl border border-white/12 bg-[#111221] p-3.5 shadow-2xl"
            >
              <p class="text-xs font-bold text-white">Hiring Notifications</p>
              <div class="mt-2.5 space-y-2 text-xs">
                <button
                  type="button"
                  class="flex w-full items-center justify-between rounded-xl border border-white/8 bg-[#0b0c17] px-3 py-2 text-left transition hover:border-violet-400/35"
                  @click="selectSection('applicants'); applicantStatusFilter = 'SUBMITTED'"
                >
                  <span class="text-slate-300">New unreviewed applicants</span>
                  <span class="font-bold text-violet-300 tabular-nums">{{ submittedApplicantsCount }}</span>
                </button>
                <button
                  type="button"
                  class="flex w-full items-center justify-between rounded-xl border border-white/8 bg-[#0b0c17] px-3 py-2 text-left transition hover:border-emerald-400/35"
                  @click="selectSection('company')"
                >
                  <span class="text-slate-300">Verification status</span>
                  <span class="font-bold capitalize text-emerald-300">
                    {{ company?.verificationStatus ?? 'pending' }}
                  </span>
                </button>
              </div>
            </div>
          </div>

          <!-- Account Switcher -->
          <div class="relative">
            <button
              type="button"
              class="flex h-9 items-center gap-2 rounded-xl border border-white/12 bg-[#10101e] px-2.5 text-xs font-semibold text-white transition hover:border-violet-400/40"
              @click="accountMenuOpen = !accountMenuOpen; notificationsOpen = false"
            >
              <CompanyLogo
                :name="companyDisplayName"
                :logo-url="displayedLogoUrl"
                size-class="size-6 rounded-full text-[10px]"
              />
              <span class="hidden max-w-28 truncate sm:inline">{{ companyDisplayName }}</span>
              <ChevronDown class="size-3.5 text-slate-400" />
            </button>

            <div
              v-if="accountMenuOpen"
              class="absolute right-0 mt-2 w-52 rounded-2xl border border-white/12 bg-[#111221] p-1.5 shadow-2xl"
            >
              <RouterLink
                to="/"
                class="flex items-center gap-2 rounded-xl px-3 py-2 text-xs text-slate-300 hover:bg-white/[0.06] hover:text-white"
                @click="accountMenuOpen = false"
              >
                <Home class="size-3.5 text-violet-400" />
                <span>Public Homepage</span>
              </RouterLink>
              <RouterLink
                to="/jobs"
                class="flex items-center gap-2 rounded-xl px-3 py-2 text-xs text-slate-300 hover:bg-white/[0.06] hover:text-white"
                @click="accountMenuOpen = false"
              >
                <Briefcase class="size-3.5 text-sky-400" />
                <span>Live Job Board</span>
              </RouterLink>
              <button
                v-if="authStore.isEmployer"
                type="button"
                class="flex w-full items-center gap-2 rounded-xl px-3 py-2 text-left text-xs text-rose-300 hover:bg-white/[0.06]"
                @click="handleLogout"
              >
                <LogOut class="size-3.5" />
                <span>Sign Out</span>
              </button>
            </div>
          </div>
        </div>
      </header>

      <!-- Workspace Canvas -->
      <main class="flex-1 space-y-6 p-4 sm:p-6 lg:p-8">
        <!-- Access Guard -->
        <div
          v-if="!authStore.isEmployer"
          class="mx-auto max-w-xl rounded-2xl border border-dashed border-white/15 bg-[#0e0f1c] p-10 text-center"
        >
          <Building2 class="mx-auto size-11 text-violet-400" />
          <h1 class="mt-3 text-xl font-bold text-white">Employer Account Required</h1>
          <p class="mx-auto mt-2 max-w-md text-xs leading-5 text-slate-400">
            Sign in with an Employer account or register a company to post jobs, upload your brand
            logo, and review candidate CVs.
          </p>
          <RouterLink to="/auth" class="button button--primary button--sm mt-5">
            <span>Sign In / Register Employer</span>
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
          <div
            v-if="statusMessage"
            class="rounded-xl border border-emerald-500/30 bg-emerald-500/10 px-4 py-3 text-xs text-emerald-200"
          >
            {{ statusMessage }}
          </div>

          <!-- ===============================================================
               SECTION 1: DASHBOARD (HERO BANNER + INLINE WORKSPACE TABS)
               =============================================================== -->
          <template v-if="activeSection === 'dashboard'">
            <!-- Hero Employer Banner -->
            <section
              class="relative overflow-hidden rounded-2xl border border-violet-500/25 bg-gradient-to-r from-[#181337] via-[#171640] to-[#1e1b4b] p-6 shadow-[0_24px_60px_rgba(20,12,60,0.5)] sm:p-7"
            >
              <!-- Decorative glowing architectural grid -->
              <svg
                class="pointer-events-none absolute right-0 bottom-0 hidden h-full w-80 opacity-25 md:block"
                viewBox="0 0 320 180"
                fill="none"
                aria-hidden="true"
              >
                <rect x="130" y="26" width="84" height="154" rx="6" fill="url(#empBldg1)" stroke="#8b5cf6" stroke-opacity="0.4" />
                <rect x="220" y="54" width="70" height="126" rx="6" fill="url(#empBldg2)" stroke="#38bdf8" stroke-opacity="0.3" />
                <path d="M148 52h48M148 72h48M148 92h48M148 112h48M148 132h48" stroke="#c4b5fd" stroke-opacity="0.45" stroke-width="2" />
                <path d="M234 74h42M234 94h42M234 114h42M234 134h42" stroke="#bae6fd" stroke-opacity="0.35" stroke-width="2" />
                <defs>
                  <linearGradient id="empBldg1" x1="172" y1="26" x2="172" y2="180" gradientUnits="userSpaceOnUse">
                    <stop offset="0%" stop-color="#6366f1" stop-opacity="0.45" />
                    <stop offset="100%" stop-color="#1e1b4b" stop-opacity="0.1" />
                  </linearGradient>
                  <linearGradient id="empBldg2" x1="255" y1="54" x2="255" y2="180" gradientUnits="userSpaceOnUse">
                    <stop offset="0%" stop-color="#38bdf8" stop-opacity="0.3" />
                    <stop offset="100%" stop-color="#1e1b4b" stop-opacity="0.05" />
                  </linearGradient>
                </defs>
              </svg>

              <div class="relative flex flex-col gap-5 lg:flex-row lg:items-center lg:justify-between">
                <div class="flex flex-col gap-4 sm:flex-row sm:items-center">
                  <div class="rounded-full bg-gradient-to-tr from-[#734bff] via-violet-400 to-sky-400 p-[2px] shadow-xl shadow-[#734bff]/30 self-start">
                    <CompanyLogo
                      :name="companyDisplayName"
                      :logo-url="displayedLogoUrl"
                      size-class="size-20 rounded-full text-xl"
                    />
                  </div>

                  <div>
                    <div
                      class="inline-flex items-center gap-1.5 rounded-full border border-emerald-500/35 bg-emerald-500/15 px-3 py-0.5 text-[11px] font-semibold text-emerald-300"
                    >
                      <CheckCircle2 class="size-3" />
                      <span>Employer Portal</span>
                    </div>
                    <h1 class="mt-2 text-2xl font-extrabold tracking-tight text-white sm:text-3xl">
                      {{ companyDisplayName }}
                    </h1>
                    <p class="mt-1 max-w-xl text-xs leading-5 text-slate-300 sm:text-sm">
                      Manage company branding &amp; verification, publish transparent jobs, and review applicant CVs.
                    </p>

                    <div class="mt-3.5 flex flex-wrap items-center gap-4 text-xs text-slate-300">
                      <span class="inline-flex items-center gap-1.5 font-medium" :class="company?.verificationStatus === 'verified' ? 'text-emerald-300' : 'text-amber-300'">
                        <ShieldCheck class="size-3.5" />
                        <span>{{ verificationBadgeLabel }}</span>
                      </span>
                      <span class="text-white/20">|</span>
                      <span class="inline-flex items-center gap-1.5">
                        <Briefcase class="size-3.5 text-violet-300" />
                        <span>Active Jobs: <strong class="text-white tabular-nums">{{ publishedJobsCount }}</strong></span>
                      </span>
                      <span class="text-white/20">|</span>
                      <span class="inline-flex items-center gap-1.5">
                        <Users class="size-3.5 text-sky-300" />
                        <span>Total Applicants: <strong class="text-white tabular-nums">{{ applicants.length }}</strong></span>
                      </span>
                    </div>
                  </div>
                </div>

                <div v-if="company" class="flex flex-wrap items-center gap-2.5 lg:self-end">
                  <button
                    type="button"
                    class="inline-flex h-9 items-center gap-2 rounded-full border border-white/20 bg-white/10 px-4 text-xs font-semibold text-white backdrop-blur-xs transition hover:bg-white/20"
                    @click="selectSection('company')"
                  >
                    <Settings class="size-3.5 text-violet-300" />
                    <span>{{ company.logoUrl ? 'Update Logo' : 'Upload Logo' }}</span>
                  </button>
                  <button
                    v-ripple
                    type="button"
                    class="inline-flex h-9 items-center gap-1.5 rounded-full bg-gradient-to-r from-[#7c5cff] to-[#5b36e8] px-4 text-xs font-semibold text-white shadow-lg shadow-[#734bff]/40 transition hover:brightness-110"
                    @click="openPostNewJob"
                  >
                    <Plus class="size-3.5" />
                    <span>{{ showCreateJob ? (editingJobId ? 'Cancel Edit' : 'Cancel New Job') : 'Post New Job' }}</span>
                  </button>
                </div>
              </div>
            </section>

            <!-- Dashboard Pill Tabs -->
            <div class="flex flex-wrap items-center gap-2">
              <button
                type="button"
                class="inline-flex h-10 items-center gap-2 rounded-full px-4 text-xs font-semibold transition"
                :class="
                  dashboardTab === 'jobs'
                    ? 'bg-gradient-to-r from-[#734bff] to-[#5734e2] text-white shadow-lg shadow-[#734bff]/30'
                    : 'border border-white/10 bg-[#0e0f1c] text-slate-300 hover:border-white/20 hover:text-white'
                "
                @click="switchDashboardTab('jobs')"
              >
                <Briefcase class="size-3.5" />
                <span>Job Posts ({{ jobs.length }})</span>
              </button>

              <button
                type="button"
                class="inline-flex h-10 items-center gap-2 rounded-full px-4 text-xs font-semibold transition"
                :class="
                  dashboardTab === 'applicants'
                    ? 'bg-gradient-to-r from-[#734bff] to-[#5734e2] text-white shadow-lg shadow-[#734bff]/30'
                    : 'border border-white/10 bg-[#0e0f1c] text-slate-300 hover:border-white/20 hover:text-white'
                "
                @click="switchDashboardTab('applicants')"
              >
                <Users class="size-3.5" />
                <span>Applicants ({{ applicants.length }})</span>
              </button>

              <button
                type="button"
                class="inline-flex h-10 items-center gap-2 rounded-full px-4 text-xs font-semibold transition"
                :class="
                  dashboardTab === 'company'
                    ? 'bg-gradient-to-r from-[#734bff] to-[#5734e2] text-white shadow-lg shadow-[#734bff]/30'
                    : 'border border-white/10 bg-[#0e0f1c] text-slate-300 hover:border-white/20 hover:text-white'
                "
                @click="switchDashboardTab('company')"
              >
                <Building2 class="size-3.5" />
                <span>Company Profile</span>
              </button>
            </div>
          </template>

          <!-- ===============================================================
               DISTINCT SECTION HEADER FOR DEDICATED SIDEBAR PAGES
               =============================================================== -->
          <section
            v-else-if="activeSection === 'jobs'"
            class="flex flex-col gap-4 rounded-2xl border border-white/10 bg-[#0d0e1a] p-6 sm:flex-row sm:items-center sm:justify-between"
          >
            <div>
              <div class="flex items-center gap-2 text-xs font-semibold text-violet-300">
                <Briefcase class="size-4" />
                <span>Job Posts Management</span>
              </div>
              <h1 class="mt-1.5 text-2xl font-extrabold text-white">Published &amp; Closed Opportunities</h1>
              <p class="mt-1 text-xs text-slate-400">
                Create, edit, attach Telegram &amp; interview Google Maps links, close, or delete your company’s roles.
              </p>
            </div>
            <button
              v-if="company"
              v-ripple
              type="button"
              class="inline-flex h-10 shrink-0 items-center gap-1.5 self-start rounded-full bg-gradient-to-r from-[#7c5cff] to-[#5b36e8] px-4 text-xs font-semibold text-white shadow-lg shadow-[#734bff]/35 sm:self-auto"
              @click="openPostNewJob"
            >
              <Plus class="size-4" />
              <span>{{ showCreateJob ? (editingJobId ? 'Cancel Edit' : 'Cancel New Job') : 'Post New Job' }}</span>
            </button>
          </section>

          <section
            v-else-if="activeSection === 'applicants'"
            class="flex flex-col gap-4 rounded-2xl border border-white/10 bg-[#0d0e1a] p-6 sm:flex-row sm:items-center sm:justify-between"
          >
            <div>
              <div class="flex items-center gap-2 text-xs font-semibold text-sky-300">
                <Users class="size-4" />
                <span>Candidate Pipeline</span>
              </div>
              <h1 class="mt-1.5 text-2xl font-extrabold text-white">Applicant Tracking &amp; CV Review</h1>
              <p class="mt-1 text-xs text-slate-400">
                Inspect submitted CVs privately, leave audit review notes, and advance shortlisted candidates.
              </p>
            </div>
            <div class="flex flex-wrap gap-2 text-xs">
              <span class="rounded-xl border border-violet-500/25 bg-violet-500/10 px-3 py-1.5 font-semibold text-violet-300 tabular-nums">
                {{ submittedApplicantsCount }} New
              </span>
              <span class="rounded-xl border border-amber-500/25 bg-amber-500/10 px-3 py-1.5 font-semibold text-amber-300 tabular-nums">
                {{ interviewApplicantsCount }} Interview
              </span>
              <span class="rounded-xl border border-emerald-500/25 bg-emerald-500/10 px-3 py-1.5 font-semibold text-emerald-300 tabular-nums">
                {{ hiredApplicantsCount }} Hired
              </span>
            </div>
          </section>

          <section
            v-else-if="activeSection === 'company'"
            class="flex flex-col gap-4 rounded-2xl border border-white/10 bg-[#0d0e1a] p-6 sm:flex-row sm:items-center sm:justify-between"
          >
            <div>
              <div class="flex items-center gap-2 text-xs font-semibold text-emerald-300">
                <Building2 class="size-4" />
                <span>Brand &amp; Verification</span>
              </div>
              <h1 class="mt-1.5 text-2xl font-extrabold text-white">Company Profile &amp; Logo Upload</h1>
              <p class="mt-1 text-xs text-slate-400">
                Upload your company image, maintain accurate headquarters details, and manage verification checks.
              </p>
            </div>
            <BaseBadge :tone="verificationTone">
              <ShieldCheck class="size-3.5" />
              {{ verificationBadgeLabel }}
            </BaseBadge>
          </section>

          <section
            v-else
            class="flex flex-col gap-4 rounded-2xl border border-white/10 bg-[#0d0e1a] p-6 sm:flex-row sm:items-center sm:justify-between"
          >
            <div>
              <div class="flex items-center gap-2 text-xs font-semibold text-violet-300">
                <BarChart3 class="size-4" />
                <span>Hiring Insights</span>
              </div>
              <h1 class="mt-1.5 text-2xl font-extrabold text-white">Recruitment Funnel &amp; Role Performance</h1>
              <p class="mt-1 text-xs text-slate-400">
                Real-time conversion metrics computed from your active opportunities and candidate pipeline.
              </p>
            </div>
            <button
              type="button"
              class="inline-flex h-9 items-center gap-1.5 rounded-full border border-white/15 bg-white/5 px-4 text-xs font-semibold text-slate-200 hover:bg-white/10"
              @click="selectSection('applicants')"
            >
              <span>Review Applicants</span>
              <ArrowRight class="size-3.5" />
            </button>
          </section>

          <!-- ===============================================================
               CREATE / EDIT OPPORTUNITY FORM (SHOWN ON DASHBOARD/JOBS)
               =============================================================== -->
          <form
            v-if="showCreateJob && company && (activeSection === 'jobs' || (activeSection === 'dashboard' && dashboardTab === 'jobs'))"
            class="card card--default space-y-4 rounded-2xl border border-violet-500/35 bg-[#0e0f1c] p-6 shadow-xl"
            @submit.prevent="saveJob"
          >
            <div class="flex items-center justify-between gap-3">
              <h2 class="text-base font-bold text-white">
                {{ editingJobId ? 'Edit Opportunity' : 'Publish New Opportunity' }}
              </h2>
              <button
                type="button"
                class="rounded-lg p-1.5 text-slate-400 hover:bg-white/10 hover:text-white"
                aria-label="Close job form"
                @click="showCreateJob = false; resetJobForm()"
              >
                <X class="size-4" />
              </button>
            </div>

            <div class="grid gap-4 sm:grid-cols-2">
              <label class="mui-field h-12 px-3.5">
                <span class="mui-field-label">Role title *</span>
                <input v-model="jobTitle" required placeholder="e.g., Junior QA Engineer" class="w-full bg-transparent text-sm text-white outline-none" />
              </label>
              <label class="mui-field h-12 px-3.5">
                <span class="mui-field-label">Location *</span>
                <input v-model="jobLocation" required class="w-full bg-transparent text-sm text-white outline-none" />
              </label>
              <label class="mui-field h-12 px-3.5">
                <span class="mui-field-label">Type *</span>
                <select v-model="jobType" class="w-full bg-transparent text-sm text-white outline-none [&>option]:bg-[#121220]">
                  <option>Full-time</option>
                  <option>Internship</option>
                  <option>Part-time</option>
                  <option>Contract</option>
                </select>
              </label>
              <label class="mui-field h-12 px-3.5">
                <span class="mui-field-label">Experience level *</span>
                <select v-model="jobLevel" class="w-full bg-transparent text-sm text-white outline-none [&>option]:bg-[#121220]">
                  <option>Student / Intern</option>
                  <option>Entry-level</option>
                  <option>Mid-level</option>
                </select>
              </label>
              <label class="mui-field h-12 px-3.5">
                <span class="mui-field-label">Work mode</span>
                <select v-model="jobWorkMode" class="w-full bg-transparent text-sm text-white outline-none [&>option]:bg-[#121220]">
                  <option>Hybrid</option>
                  <option>On-site</option>
                  <option>Remote</option>
                </select>
              </label>
              <div class="grid grid-cols-2 gap-3">
                <label class="mui-field h-12 px-3">
                  <span class="mui-field-label">Min USD/mo</span>
                  <input v-model.number="jobSalaryMin" type="number" min="0" class="w-full bg-transparent text-sm text-white outline-none" />
                </label>
                <label class="mui-field h-12 px-3">
                  <span class="mui-field-label">Max USD/mo</span>
                  <input v-model.number="jobSalaryMax" type="number" min="0" class="w-full bg-transparent text-sm text-white outline-none" />
                </label>
              </div>
            </div>

            <div class="grid gap-4 sm:grid-cols-2">
              <label class="mui-field h-12 px-3.5">
                <span class="mui-field-label">Required skills (comma separated)</span>
                <input v-model="jobSkills" class="w-full bg-transparent text-sm text-white outline-none" />
              </label>
              <label class="mui-field h-12 gap-2 px-3.5">
                <span class="mui-field-label">Telegram contact link (optional)</span>
                <Send class="size-3.5 shrink-0 text-sky-400" />
                <input
                  v-model="jobTelegramUrl"
                  type="text"
                  placeholder="https://t.me/your_hr or @your_hr"
                  class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-500"
                />
              </label>
            </div>

            <label class="mui-field h-12 gap-2 px-3.5">
              <span class="mui-field-label">Interview location Google Maps link (optional)</span>
              <MapPin class="size-3.5 shrink-0 text-emerald-400" />
              <input
                v-model="jobMapUrl"
                type="url"
                placeholder="https://maps.app.goo.gl/... or https://www.google.com/maps/..."
                class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-500"
              />
            </label>

            <label class="mui-field min-h-20 px-3.5 py-2.5">
              <span class="mui-field-label">Summary *</span>
              <textarea v-model="jobSummary" required rows="2" class="w-full bg-transparent text-sm text-white outline-none"></textarea>
            </label>

            <div class="grid gap-4 sm:grid-cols-2">
              <label class="mui-field min-h-20 px-3.5 py-2.5">
                <span class="mui-field-label">Responsibilities (one per line)</span>
                <textarea v-model="jobResponsibilities" rows="3" class="w-full bg-transparent text-xs text-white outline-none"></textarea>
              </label>
              <label class="mui-field min-h-20 px-3.5 py-2.5">
                <span class="mui-field-label">Readiness criteria (one per line)</span>
                <textarea v-model="jobReadiness" rows="3" class="w-full bg-transparent text-xs text-white outline-none"></textarea>
              </label>
            </div>

            <div class="flex justify-end gap-2">
              <button
                type="button"
                class="button button--outline button--sm border-white/15 bg-white/5 text-slate-200"
                @click="showCreateJob = false; resetJobForm()"
              >
                Cancel
              </button>
              <button type="submit" class="button button--primary button--sm">
                {{ editingJobId ? 'Save Changes' : 'Publish Opportunity' }}
              </button>
            </div>
          </form>

          <!-- ===============================================================
               CONTENT PANELS: APPLICANTS / JOBS / COMPANY PROFILE / ANALYTICS
               =============================================================== -->

          <!-- APPLICANTS WORKSPACE -->
          <section
            v-if="activeSection === 'applicants' || (activeSection === 'dashboard' && dashboardTab === 'applicants')"
            class="rounded-2xl border border-white/10 bg-[#0c0d18] p-5 sm:p-6"
          >
            <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
              <div class="flex items-start gap-3">
                <span class="grid size-10 shrink-0 place-items-center rounded-xl border border-violet-500/30 bg-violet-500/15 text-violet-300">
                  <Users class="size-5" />
                </span>
                <div>
                  <h2 class="text-base font-bold text-white">Applicants ({{ filteredApplicants.length }})</h2>
                  <p class="text-xs text-slate-400">Review and manage your job applicants</p>
                </div>
              </div>

              <div class="flex flex-col gap-2.5 sm:flex-row sm:items-center">
                <label class="flex h-10 items-center gap-2 rounded-xl border border-white/10 bg-[#121324] px-3.5 text-xs text-slate-300 sm:w-56">
                  <Search class="size-3.5 text-slate-500" />
                  <input
                    v-model="applicantQuery"
                    type="search"
                    placeholder="Search applicants..."
                    class="w-full bg-transparent text-xs text-white outline-none placeholder:text-slate-500"
                  />
                </label>

                <select
                  v-model="applicantStatusFilter"
                  aria-label="Filter applicants by status"
                  class="h-10 rounded-xl border border-white/10 bg-[#121324] px-3.5 text-xs font-medium text-slate-200 outline-none focus:border-violet-400/50 [&>option]:bg-[#121324]"
                >
                  <option value="ALL">All Status</option>
                  <option value="SUBMITTED">Submitted</option>
                  <option value="IN_REVIEW">In Review</option>
                  <option value="INTERVIEW">Interview</option>
                  <option value="HIRED">Hired</option>
                  <option value="REJECTED">Rejected</option>
                </select>
              </div>
            </div>

            <div
              v-if="filteredApplicants.length === 0"
              class="mt-5 rounded-2xl border border-dashed border-white/15 bg-[#080912] p-8 text-center text-xs text-slate-400"
            >
              No candidate applications match your current filter.
            </div>

            <div v-else class="mt-5 space-y-4">
              <article
                v-for="app in filteredApplicants"
                :key="app.id"
                class="rounded-2xl border border-white/10 bg-[#101120] p-5 transition hover:border-violet-400/35"
              >
                <div class="flex flex-col gap-4 lg:flex-row lg:items-start lg:justify-between">
                  <div class="flex items-start gap-4">
                    <!-- Candidate Monogram Avatar -->
                    <div class="relative shrink-0">
                      <div
                        class="grid size-14 place-items-center rounded-full border-2 border-violet-400/45 bg-gradient-to-br from-[#2a2252] to-[#171530] text-sm font-extrabold text-violet-100 shadow-md"
                      >
                        {{ getCompanyMonogram(app.fullName) }}
                      </div>
                      <span
                        class="absolute right-0.5 bottom-0.5 size-3 rounded-full border-2 border-[#101120]"
                        :class="app.status === 'REJECTED' ? 'bg-slate-500' : 'bg-emerald-400'"
                      ></span>
                    </div>

                    <div class="min-w-0 space-y-1.5">
                      <div class="flex flex-wrap items-center gap-2">
                        <BaseBadge :tone="applicantTone(app.status)">{{ app.status }}</BaseBadge>
                        <span class="text-xs font-semibold text-violet-300">{{ app.opportunityTitle }}</span>
                      </div>
                      <h3 class="text-base font-bold text-white">{{ app.fullName }}</h3>
                      <div class="flex flex-wrap items-center gap-x-3 gap-y-1 text-xs text-slate-400">
                        <span class="inline-flex items-center gap-1">
                          <Mail class="size-3 text-slate-500" />
                          <span>{{ app.email }}</span>
                        </span>
                        <span>·</span>
                        <span class="inline-flex items-center gap-1">
                          <Phone class="size-3 text-slate-500" />
                          <span>{{ app.phone }}</span>
                        </span>
                        <span>·</span>
                        <span class="inline-flex items-center gap-1">
                          <MapPin class="size-3 text-slate-500" />
                          <span>{{ app.location }}</span>
                        </span>
                      </div>

                      <p
                        v-if="app.coverLetter"
                        class="mt-2 rounded-xl border border-white/8 bg-[#090a14] px-3.5 py-2 text-xs text-slate-300"
                      >
                        “{{ app.coverLetter }}”
                      </p>

                      <!-- Inline Review Controls -->
                      <div class="flex flex-wrap items-center gap-2 pt-2">
                        <label class="flex h-8 min-w-52 items-center gap-2 rounded-full border border-white/10 bg-[#090a14] px-3 text-xs text-slate-300">
                          <FileText class="size-3 text-slate-500" />
                          <input
                            v-model="stageNotes[app.id]"
                            type="text"
                            placeholder="Optional review note..."
                            class="w-full bg-transparent text-xs text-white outline-none placeholder:text-slate-500"
                          />
                        </label>
                        <button
                          type="button"
                          class="inline-flex h-8 items-center rounded-full border border-amber-500/35 bg-amber-500/15 px-3.5 text-xs font-semibold text-amber-200 transition hover:bg-amber-500/25"
                          @click="updateApplicantStage(app.id, 'IN_REVIEW')"
                        >
                          In Review
                        </button>
                        <button
                          type="button"
                          class="inline-flex h-8 items-center rounded-full border border-violet-500/40 bg-violet-500/20 px-3.5 text-xs font-semibold text-violet-200 transition hover:bg-violet-500/30"
                          @click="updateApplicantStage(app.id, 'INTERVIEW')"
                        >
                          Interview
                        </button>
                        <button
                          type="button"
                          class="inline-flex h-8 items-center gap-1 rounded-full border border-emerald-500/40 bg-emerald-500/15 px-3.5 text-xs font-semibold text-emerald-300 transition hover:bg-emerald-500/25"
                          @click="updateApplicantStage(app.id, 'HIRED')"
                        >
                          <CheckCircle2 class="size-3.5" />
                          <span>Hire</span>
                        </button>
                        <button
                          type="button"
                          class="inline-flex h-8 items-center rounded-full border border-white/15 bg-white/[0.04] px-3.5 text-xs font-semibold text-slate-300 transition hover:bg-white/10"
                          @click="updateApplicantStage(app.id, 'REJECTED')"
                        >
                          Reject
                        </button>
                      </div>
                    </div>
                  </div>

                  <!-- Right Side: CV File Pill & Timestamp -->
                  <div class="flex flex-row items-center justify-between gap-3 lg:flex-col lg:items-end">
                    <a
                      v-if="app.cvDocument"
                      :href="app.cvDocument.contentUrl"
                      target="_blank"
                      rel="noopener noreferrer"
                      class="inline-flex h-9 items-center gap-2 rounded-xl border border-violet-400/30 bg-[#171630] px-3.5 text-xs font-semibold text-slate-100 transition hover:border-violet-400/60 hover:bg-violet-500/20"
                    >
                      <FileText class="size-3.5 text-violet-300" />
                      <span class="max-w-44 truncate">{{ app.cvDocument.originalName }}</span>
                      <ExternalLink class="size-3 text-slate-400" />
                    </a>

                    <span class="inline-flex items-center gap-1.5 text-[11px] text-slate-400">
                      <Clock class="size-3 text-slate-500" />
                      <span>{{ formatRelativeTime(app.appliedAt) }}</span>
                    </span>
                  </div>
                </div>
              </article>
            </div>
          </section>

          <!-- JOB POSTS WORKSPACE -->
          <section
            v-else-if="activeSection === 'jobs' || (activeSection === 'dashboard' && dashboardTab === 'jobs')"
            class="space-y-4 rounded-2xl border border-white/10 bg-[#0c0d18] p-5 sm:p-6"
          >
            <div class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
              <div class="flex flex-wrap gap-1.5">
                <button
                  v-for="status in (['ALL', 'PUBLISHED', 'CLOSED', 'DRAFT'] as const)"
                  :key="status"
                  type="button"
                  class="rounded-full border px-3.5 py-1.5 text-xs font-semibold transition"
                  :class="jobStatusFilter === status ? 'border-violet-400/50 bg-[#734bff] text-white' : 'border-white/10 bg-[#121324] text-slate-400 hover:text-white'"
                  @click="jobStatusFilter = status"
                >
                  {{ status }}
                </button>
              </div>

              <label class="flex h-10 items-center gap-2 rounded-xl border border-white/10 bg-[#121324] px-3.5 text-xs text-slate-300 sm:w-64">
                <Search class="size-3.5 text-slate-500" />
                <input
                  v-model="jobQuery"
                  type="search"
                  placeholder="Filter your job posts..."
                  class="w-full bg-transparent text-xs text-white outline-none placeholder:text-slate-500"
                />
              </label>
            </div>

            <div
              v-if="!company"
              class="rounded-2xl border border-dashed border-white/15 bg-[#080912] p-8 text-center text-xs text-slate-400"
            >
              Complete your Company Profile first before creating job posts.
            </div>
            <div
              v-else-if="filteredJobs.length === 0 && !isLoading"
              class="rounded-2xl border border-dashed border-white/15 bg-[#080912] p-8 text-center text-xs text-slate-400"
            >
              No job posts match this filter. Click <strong>Post New Job</strong> to publish a role.
            </div>

            <div v-else class="space-y-3">
              <article
                v-for="job in filteredJobs"
                :key="job.id"
                class="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-white/10 bg-[#101120] p-5 transition hover:border-violet-400/35"
              >
                <div>
                  <div class="flex items-center gap-2">
                    <BaseBadge :tone="job.status === 'PUBLISHED' ? 'emerald' : 'neutral'">{{ job.status }}</BaseBadge>
                    <span class="text-xs text-slate-400">{{ job.type }} · {{ job.location }} ({{ job.workMode }})</span>
                  </div>
                  <h3 class="mt-2 text-base font-bold text-white">{{ job.title }}</h3>
                  <div class="mt-1 flex flex-wrap items-center gap-2.5 text-xs">
                    <span class="font-semibold text-emerald-300">{{ job.salaryRange }}</span>
                    <a
                      v-if="job.telegramUrl"
                      :href="job.telegramUrl"
                      target="_blank"
                      rel="noopener noreferrer"
                      class="inline-flex items-center gap-1 rounded-full border border-sky-400/30 bg-sky-500/10 px-2.5 py-0.5 text-[11px] font-medium text-sky-300 hover:bg-sky-500/20"
                    >
                      <Send class="size-3" />
                      <span>Telegram: {{ formatTelegramHandleLabel(job.telegramUrl) }}</span>
                    </a>
                    <a
                      v-if="job.mapUrl"
                      :href="job.mapUrl"
                      target="_blank"
                      rel="noopener noreferrer"
                      class="inline-flex items-center gap-1 rounded-full border border-emerald-400/30 bg-emerald-500/10 px-2.5 py-0.5 text-[11px] font-medium text-emerald-300 hover:bg-emerald-500/20"
                    >
                      <MapPin class="size-3" />
                      <span>Interview Map</span>
                    </a>
                  </div>
                </div>

                <div class="flex flex-wrap items-center gap-2">
                  <button
                    type="button"
                    class="inline-flex h-8 items-center gap-1.5 rounded-full border border-violet-500/35 bg-violet-500/15 px-3 text-xs font-semibold text-violet-200 transition hover:bg-violet-500/25"
                    @click="startEditJob(job)"
                  >
                    <Pencil class="size-3.5" />
                    <span>Edit</span>
                  </button>

                  <button
                    type="button"
                    class="inline-flex h-8 items-center rounded-full border border-white/15 bg-white/5 px-3 text-xs font-semibold text-slate-200 transition hover:bg-white/10"
                    @click="toggleJobStatus(job)"
                  >
                    {{ job.status === 'PUBLISHED' ? 'Close Role' : 'Re-publish' }}
                  </button>

                  <template v-if="confirmDeleteJobId === job.id">
                    <button
                      type="button"
                      class="inline-flex h-8 items-center rounded-full border border-rose-500/50 bg-rose-500/20 px-3 text-xs font-semibold text-rose-200 hover:bg-rose-500/30"
                      @click="deleteJob(job.id)"
                    >
                      Confirm Delete
                    </button>
                    <button
                      type="button"
                      class="inline-flex h-8 items-center rounded-full border border-white/15 bg-white/5 px-3 text-xs text-slate-300"
                      @click="confirmDeleteJobId = null"
                    >
                      Cancel
                    </button>
                  </template>
                  <button
                    v-else
                    type="button"
                    class="inline-flex h-8 items-center gap-1.5 rounded-full border border-rose-500/30 bg-rose-500/10 px-3 text-xs font-semibold text-rose-300 transition hover:bg-rose-500/20"
                    @click="confirmDeleteJobId = job.id"
                  >
                    <Trash2 class="size-3.5" />
                    <span>Delete</span>
                  </button>
                </div>
              </article>
            </div>
          </section>

          <!-- COMPANY PROFILE WORKSPACE -->
          <form
            v-else-if="activeSection === 'company' || (activeSection === 'dashboard' && dashboardTab === 'company')"
            class="space-y-5 rounded-2xl border border-white/10 bg-[#0c0d18] p-6"
            @submit.prevent="saveCompanyProfile"
          >
            <h2 class="text-base font-bold text-white">Company Verification &amp; Public Profile</h2>

            <!-- Company Logo / Image Uploader -->
            <div class="rounded-2xl border border-white/10 bg-[#090a14] p-4 sm:p-5">
              <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
                <div class="flex items-center gap-4">
                  <CompanyLogo
                    :name="companyName || company?.name || 'Company'"
                    :logo-url="displayedLogoUrl"
                    size-class="size-16 rounded-2xl text-lg shadow-md"
                  />
                  <div>
                    <p class="text-sm font-semibold text-white">Company Image / Logo</p>
                    <p class="mt-0.5 text-xs text-slate-400">
                      Displayed on job cards, opportunity details, and employer verification listings.
                      PNG, JPG, or WebP up to 2 MB.
                    </p>
                  </div>
                </div>

                <div class="flex flex-wrap items-center gap-2">
                  <input
                    ref="logoInputRef"
                    type="file"
                    accept=".png,.jpg,.jpeg,.webp,image/png,image/jpeg,image/webp"
                    class="sr-only"
                    @change="onLogoInputChange"
                  />
                  <button
                    type="button"
                    class="button button--outline button--sm border-violet-500/40 bg-violet-500/15 text-xs text-violet-200 hover:bg-violet-500/25"
                    :disabled="isUploadingLogo"
                    @click="logoInputRef?.click()"
                  >
                    <Upload class="size-3.5" />
                    <span>
                      {{
                        isUploadingLogo
                          ? 'Uploading...'
                          : displayedLogoUrl
                            ? 'Replace Image'
                            : 'Upload Image'
                      }}
                    </span>
                  </button>
                  <button
                    v-if="displayedLogoUrl"
                    type="button"
                    class="button button--outline button--sm border-rose-500/30 bg-rose-500/10 text-xs text-rose-200 hover:bg-rose-500/20"
                    :disabled="isUploadingLogo"
                    @click="removeCompanyLogo"
                  >
                    <Trash2 class="size-3.5" />
                    <span>Remove</span>
                  </button>
                </div>
              </div>

              <div
                class="mt-4 flex cursor-pointer flex-col items-center justify-center rounded-xl border border-dashed px-4 py-5 text-center transition-colors"
                :class="
                  isDraggingLogo
                    ? 'border-violet-400 bg-violet-500/15'
                    : 'border-white/15 bg-white/[0.02] hover:border-violet-400/50 hover:bg-white/[0.04]'
                "
                @click="logoInputRef?.click()"
                @dragover.prevent="isDraggingLogo = true"
                @dragleave.prevent="isDraggingLogo = false"
                @drop.prevent="onLogoDrop"
              >
                <ImagePlus class="size-5 text-violet-400" />
                <p class="mt-1.5 text-xs font-medium text-slate-200">
                  Click to select or drag &amp; drop a company image here
                </p>
                <p class="mt-0.5 text-[11px] text-slate-400">
                  Square images (e.g., 256×256 px) look best on dark and light job cards.
                </p>
              </div>

              <p v-if="logoErrorMessage" role="alert" class="mt-2.5 text-xs text-rose-300">
                {{ logoErrorMessage }}
              </p>
            </div>

            <div class="grid gap-4 sm:grid-cols-2">
              <label class="mui-field h-12 px-3.5">
                <span class="mui-field-label">Company name *</span>
                <input v-model="companyName" required class="w-full bg-transparent text-sm text-white outline-none" />
              </label>
              <label class="mui-field h-12 px-3.5">
                <span class="mui-field-label">Industry *</span>
                <input v-model="companyIndustry" required class="w-full bg-transparent text-sm text-white outline-none" />
              </label>
              <label class="mui-field h-12 px-3.5">
                <span class="mui-field-label">Location *</span>
                <input v-model="companyLocation" required class="w-full bg-transparent text-sm text-white outline-none" />
              </label>
              <label class="mui-field h-12 px-3.5">
                <span class="mui-field-label">Company size</span>
                <input v-model="companySize" class="w-full bg-transparent text-sm text-white outline-none" />
              </label>
            </div>

            <label class="mui-field h-12 px-3.5">
              <span class="mui-field-label">Website (optional)</span>
              <input v-model="companyWebsite" type="url" placeholder="https://example.com" class="w-full bg-transparent text-sm text-white outline-none" />
            </label>

            <label class="mui-field min-h-24 px-3.5 py-2.5">
              <span class="mui-field-label">Description *</span>
              <textarea v-model="companyDescription" required rows="3" class="w-full bg-transparent text-sm text-white outline-none"></textarea>
            </label>

            <div class="flex justify-end">
              <button type="submit" class="button button--primary button--sm">Save Company Profile</button>
            </div>
          </form>

          <!-- ANALYTICS WORKSPACE (POWERED BY APEXCHARTS) -->
          <section v-else class="space-y-5">
            <!-- Top KPI Summary -->
            <div class="grid gap-3.5 sm:grid-cols-2 lg:grid-cols-4">
              <div class="rounded-2xl border border-white/10 bg-[#0d0e1a] p-4">
                <p class="text-[11px] font-medium text-slate-400">Published Roles</p>
                <p class="mt-1 text-2xl font-extrabold text-emerald-300 tabular-nums">{{ publishedJobsCount }}</p>
              </div>
              <div class="rounded-2xl border border-white/10 bg-[#0d0e1a] p-4">
                <p class="text-[11px] font-medium text-slate-400">Total Applicants</p>
                <p class="mt-1 text-2xl font-extrabold text-violet-300 tabular-nums">{{ applicants.length }}</p>
              </div>
              <div class="rounded-2xl border border-white/10 bg-[#0d0e1a] p-4">
                <p class="text-[11px] font-medium text-slate-400">With Telegram HR Link</p>
                <p class="mt-1 text-2xl font-extrabold text-sky-300 tabular-nums">{{ rolesTelegramCount }}</p>
              </div>
              <div class="rounded-2xl border border-white/10 bg-[#0d0e1a] p-4">
                <p class="text-[11px] font-medium text-slate-400">With Interview Map</p>
                <p class="mt-1 text-2xl font-extrabold text-amber-300 tabular-nums">{{ rolesMapCount }}</p>
              </div>
            </div>

            <div class="grid gap-5 lg:grid-cols-2">
              <div class="rounded-2xl border border-white/10 bg-[#0d0e1a] p-6">
                <div class="mb-2 flex items-center justify-between gap-2">
                  <div>
                    <h2 class="text-sm font-bold text-white">Candidate Pipeline Funnel</h2>
                    <p class="text-[11px] text-slate-400">Stage distribution across all applications</p>
                  </div>
                  <BaseBadge tone="indigo">ApexCharts</BaseBadge>
                </div>
                <ApexChart :options="pipelineChartOptions" :series="pipelineChartSeries" />
              </div>

              <div class="rounded-2xl border border-white/10 bg-[#0d0e1a] p-6">
                <div class="mb-2 flex items-center justify-between gap-2">
                  <div>
                    <h2 class="text-sm font-bold text-white">Role Health &amp; Candidate Reachability</h2>
                    <p class="text-[11px] text-slate-400">Status &amp; direct contact readiness across jobs</p>
                  </div>
                  <BaseBadge tone="emerald">Live Metrics</BaseBadge>
                </div>
                <ApexChart :options="reachabilityChartOptions" :series="reachabilityChartSeries" />
              </div>
            </div>

            <div v-if="jobs.length > 0" class="rounded-2xl border border-white/10 bg-[#0d0e1a] p-6">
              <div class="mb-2 flex items-center justify-between gap-2">
                <div>
                  <h2 class="text-sm font-bold text-white">Applicants per Job Posting</h2>
                  <p class="text-[11px] text-slate-400">Applicant volume compared across your published opportunities</p>
                </div>
              </div>
              <ApexChart :options="applicantsByJobOptions" :series="applicantsByJobSeries" />
            </div>
          </section>
        </template>
      </main>

      <AppFooter />
    </div>
  </div>
</template>
