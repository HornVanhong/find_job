<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import {
  ArrowRight,
  Briefcase,
  Building2,
  CheckCircle2,
  ExternalLink,
  FileText,
  ImagePlus,
  MapPin,
  Pencil,
  Plus,
  Send,
  ShieldCheck,
  Trash2,
  Upload,
  Users,
} from 'lucide-vue-next'
import BackgroundBeams from '@/components/aceternity/BackgroundBeams.vue'
import AppFooter from '@/components/common/AppFooter.vue'
import AppNavbar from '@/components/common/AppNavbar.vue'
import BaseBadge from '@/components/common/BaseBadge.vue'
import CompanyLogo from '@/components/common/CompanyLogo.vue'
import { ApiClientError, apiRequest } from '@/api/client'
import { useAuthStore } from '@/stores/auth'
import { useOpportunityStore } from '@/stores/opportunities'
import { validateCompanyLogoFile } from '@/utils/companyImage'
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

const authStore = useAuthStore()
const opportunityStore = useOpportunityStore()

const activeTab = ref<'jobs' | 'applicants' | 'company'>('jobs')
const isLoading = ref(false)
const statusMessage = ref('')
const errorMessage = ref('')

const company = ref<CompanyProfile | null>(null)
const jobs = ref<EmployerOpportunity[]>([])
const applicants = ref<EmployerApplication[]>([])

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

const verificationTone = computed(() => {
  if (company.value?.verificationStatus === 'verified') return 'emerald'
  if (company.value?.verificationStatus === 'rejected') return 'amber'
  return 'indigo'
})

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
  } catch (err) {
    if (err instanceof ApiClientError && err.code === 'COMPANY_NOT_FOUND') {
      company.value = null
      activeTab.value = 'company'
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
    statusMessage.value = 'Image selected. Click "Save Company Profile" to create your profile and upload the logo.'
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
    logoErrorMessage.value = err instanceof ApiClientError ? err.message : 'Unable to upload company image.'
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
    logoErrorMessage.value = err instanceof ApiClientError ? err.message : 'Unable to remove company image.'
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

function toggleNewJobForm(): void {
  activeTab.value = 'jobs'
  errorMessage.value = ''
  statusMessage.value = ''
  if (showCreateJob.value) {
    showCreateJob.value = false
    resetJobForm()
    return
  }
  resetJobForm()
  showCreateJob.value = true
}

function startEditJob(job: EmployerOpportunity): void {
  activeTab.value = 'jobs'
  errorMessage.value = ''
  statusMessage.value = ''
  confirmDeleteJobId.value = null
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
    opportunityStore.showToast(isEditing ? 'Opportunity updated' : 'Job published to catalog', 'emerald')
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

onMounted(async () => {
  if (!authStore.initialized) {
    await authStore.refreshSession()
  }
  await loadWorkspace()
})

onUnmounted(() => {
  clearPendingLogo()
})
</script>

<template>
  <div class="flex min-h-screen flex-col bg-[#07070d] text-slate-100">
    <AppNavbar />

    <main class="flex-1">
      <section class="bg-hero-lavender relative overflow-hidden border-b border-white/10 py-10 sm:py-14">
        <BackgroundBeams />
        <div class="relative mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div class="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
            <div class="flex items-start gap-4">
              <CompanyLogo
                v-if="company"
                :name="company.name"
                :logo-url="displayedLogoUrl"
                size-class="size-14 rounded-2xl text-base shadow-lg shadow-[#734bff]/20"
              />
              <div>
                <div
                  class="inline-flex items-center gap-2 rounded-full border border-emerald-500/30 bg-[#121222]/90 px-3 py-1 text-xs font-semibold text-emerald-300"
                >
                  <Building2 class="size-3.5" />
                  <span>Employer Portal</span>
                </div>
                <h1 class="mt-3 text-3xl font-extrabold tracking-tight text-white sm:text-4xl">
                  {{ company ? company.name : 'Employer Hiring Workspace' }}
                </h1>
                <p class="mt-1.5 text-sm text-slate-300">
                  Manage company branding &amp; verification, publish transparent jobs, and review applicant CVs.
                </p>
              </div>
            </div>

            <div v-if="company" class="flex flex-wrap items-center gap-2.5">
              <BaseBadge :tone="verificationTone">
                <ShieldCheck class="size-3" />
                Verification: {{ company.verificationStatus }}
              </BaseBadge>
              <button
                type="button"
                class="button button--outline button--sm border-white/15 bg-white/5 text-slate-200 hover:bg-white/10"
                @click="activeTab = 'company'"
              >
                <ImagePlus class="size-3.5 text-violet-300" />
                <span>{{ company.logoUrl ? 'Update Logo' : 'Upload Logo' }}</span>
              </button>
              <button
                v-ripple
                type="button"
                class="button button--primary button--sm"
                @click="toggleNewJobForm"
              >
                <Plus class="size-3.5" />
                <span>{{ showCreateJob ? (editingJobId ? 'Cancel Edit' : 'Cancel New Job') : 'Post New Job' }}</span>
              </button>
            </div>
          </div>
        </div>
      </section>

      <section class="bg-[#080810] py-10">
        <div class="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div
            v-if="!authStore.isEmployer"
            class="rounded-2xl border border-dashed border-white/15 bg-[#10101b] p-10 text-center"
          >
            <Building2 class="mx-auto size-10 text-violet-400" />
            <h2 class="mt-3 text-lg font-bold text-white">Employer Account Required</h2>
            <p class="mx-auto mt-1.5 max-w-md text-xs leading-5 text-slate-400">
              Sign in with an Employer account or register a company to post jobs and review
              candidates.
            </p>
            <RouterLink to="/auth" class="button button--primary button--sm mt-5">
              <span>Sign In / Register Employer</span>
              <ArrowRight class="size-3.5" />
            </RouterLink>
          </div>

          <div v-else class="space-y-6">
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

            <!-- Tabs -->
            <div class="flex flex-wrap gap-2">
              <button
                type="button"
                class="button button--sm text-xs"
                :class="activeTab === 'jobs' ? 'button--primary' : 'button--outline border-white/15 bg-white/5 text-slate-300'"
                @click="activeTab = 'jobs'"
              >
                <Briefcase class="size-3.5" />
                <span>Job Posts ({{ jobs.length }})</span>
              </button>
              <button
                type="button"
                class="button button--sm text-xs"
                :class="activeTab === 'applicants' ? 'button--primary' : 'button--outline border-white/15 bg-white/5 text-slate-300'"
                @click="activeTab = 'applicants'"
              >
                <Users class="size-3.5" />
                <span>Applicants ({{ applicants.length }})</span>
              </button>
              <button
                type="button"
                class="button button--sm text-xs"
                :class="activeTab === 'company' ? 'button--primary' : 'button--outline border-white/15 bg-white/5 text-slate-300'"
                @click="activeTab = 'company'"
              >
                <Building2 class="size-3.5" />
                <span>Company Profile</span>
              </button>
            </div>

            <!-- Create / Edit Job Form -->
            <form
              v-if="showCreateJob && company"
              class="card card--default space-y-4 border border-violet-500/30 bg-[#10101b] p-6"
              @submit.prevent="saveJob"
            >
              <h2 class="text-base font-bold text-white">
                {{ editingJobId ? 'Edit Opportunity' : 'Publish New Opportunity' }}
              </h2>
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

            <!-- Jobs Tab -->
            <div v-if="activeTab === 'jobs'" class="space-y-3">
              <div v-if="!company" class="rounded-2xl border border-dashed border-white/15 bg-[#10101b] p-8 text-center text-xs text-slate-400">
                Complete your Company Profile first before creating job posts.
              </div>
              <div v-else-if="jobs.length === 0 && !isLoading" class="rounded-2xl border border-dashed border-white/15 bg-[#10101b] p-8 text-center text-xs text-slate-400">
                No job posts yet. Click <strong>Post New Job</strong> above to publish your first role.
              </div>
              <article
                v-for="job in jobs"
                :key="job.id"
                class="flex flex-wrap items-center justify-between gap-4 rounded-2xl border border-white/12 bg-[#10101b] p-5"
              >
                <div>
                  <div class="flex items-center gap-2">
                    <BaseBadge :tone="job.status === 'PUBLISHED' ? 'emerald' : 'neutral'">{{ job.status }}</BaseBadge>
                    <span class="text-xs text-slate-400">{{ job.type }} · {{ job.location }} ({{ job.workMode }})</span>
                  </div>
                  <h3 class="mt-2 text-base font-bold text-white">{{ job.title }}</h3>
                  <div class="mt-1 flex flex-wrap items-center gap-3 text-xs">
                    <span class="text-emerald-300">{{ job.salaryRange }}</span>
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
                    class="button button--outline button--sm border-violet-500/35 bg-violet-500/15 text-xs text-violet-200 hover:bg-violet-500/25"
                    @click="startEditJob(job)"
                  >
                    <Pencil class="size-3.5" />
                    <span>Edit</span>
                  </button>

                  <button
                    type="button"
                    class="button button--outline button--sm border-white/15 bg-white/5 text-xs text-slate-200 hover:bg-white/10"
                    @click="toggleJobStatus(job)"
                  >
                    {{ job.status === 'PUBLISHED' ? 'Close Role' : 'Re-publish' }}
                  </button>

                  <template v-if="confirmDeleteJobId === job.id">
                    <button
                      type="button"
                      class="button button--outline button--sm border-rose-500/50 bg-rose-500/20 text-xs font-semibold text-rose-200 hover:bg-rose-500/30"
                      @click="deleteJob(job.id)"
                    >
                      Confirm Delete
                    </button>
                    <button
                      type="button"
                      class="button button--outline button--sm border-white/15 bg-white/5 text-xs text-slate-300"
                      @click="confirmDeleteJobId = null"
                    >
                      Cancel
                    </button>
                  </template>
                  <button
                    v-else
                    type="button"
                    class="button button--outline button--sm border-rose-500/30 bg-rose-500/10 text-xs text-rose-300 hover:bg-rose-500/20"
                    @click="confirmDeleteJobId = job.id"
                  >
                    <Trash2 class="size-3.5" />
                    <span>Delete</span>
                  </button>
                </div>
              </article>
            </div>

            <!-- Applicants Tab -->
            <div v-else-if="activeTab === 'applicants'" class="space-y-4">
              <div v-if="applicants.length === 0" class="rounded-2xl border border-dashed border-white/15 bg-[#10101b] p-8 text-center text-xs text-slate-400">
                No candidate applications received yet.
              </div>
              <article
                v-for="app in applicants"
                :key="app.id"
                class="space-y-3 rounded-2xl border border-white/12 bg-[#10101b] p-5"
              >
                <div class="flex flex-wrap items-start justify-between gap-3">
                  <div>
                    <div class="flex items-center gap-2">
                      <BaseBadge tone="indigo">{{ app.status }}</BaseBadge>
                      <span class="text-xs font-semibold text-violet-300">{{ app.opportunityTitle }}</span>
                    </div>
                    <h3 class="mt-1.5 text-base font-bold text-white">{{ app.fullName }}</h3>
                    <p class="text-xs text-slate-400">{{ app.email }} · {{ app.phone }} · {{ app.location }}</p>
                  </div>

                  <a
                    v-if="app.cvDocument"
                    :href="app.cvDocument.contentUrl"
                    target="_blank"
                    rel="noopener noreferrer"
                    class="button button--outline button--sm border-white/15 bg-white/5 text-xs text-slate-200 hover:bg-white/10"
                  >
                    <FileText class="size-3.5 text-violet-400" />
                    <span>{{ app.cvDocument.originalName }}</span>
                    <ExternalLink class="size-3" />
                  </a>
                </div>

                <p v-if="app.coverLetter" class="rounded-xl border border-white/10 bg-[#0a0a13] p-3 text-xs text-slate-300">
                  “{{ app.coverLetter }}”
                </p>

                <div class="flex flex-wrap items-center gap-2 pt-1">
                  <input
                    v-model="stageNotes[app.id]"
                    type="text"
                    placeholder="Optional review note..."
                    class="h-8 min-w-52 rounded-lg border border-white/15 bg-[#0a0a13] px-3 text-xs text-white outline-none"
                  />
                  <button type="button" class="button button--outline button--sm border-amber-500/30 bg-amber-500/10 text-xs text-amber-200" @click="updateApplicantStage(app.id, 'IN_REVIEW')">In Review</button>
                  <button type="button" class="button button--outline button--sm border-violet-500/30 bg-violet-500/15 text-xs text-violet-200" @click="updateApplicantStage(app.id, 'INTERVIEW')">Interview</button>
                  <button type="button" class="button button--outline button--sm border-emerald-500/30 bg-emerald-500/15 text-xs text-emerald-300" @click="updateApplicantStage(app.id, 'HIRED')">
                    <CheckCircle2 class="size-3.5" />
                    <span>Hire</span>
                  </button>
                  <button type="button" class="button button--outline button--sm border-white/15 bg-white/5 text-xs text-slate-400" @click="updateApplicantStage(app.id, 'REJECTED')">Reject</button>
                </div>
              </article>
            </div>

            <!-- Company Profile Tab -->
            <form
              v-else
              class="card card--default space-y-5 border border-white/12 bg-[#10101b] p-6"
              @submit.prevent="saveCompanyProfile"
            >
              <h2 class="text-base font-bold text-white">Company Verification &amp; Public Profile</h2>

              <!-- Company Logo / Image Uploader -->
              <div class="rounded-2xl border border-white/10 bg-[#0a0a13] p-4 sm:p-5">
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
          </div>
        </div>
      </section>
    </main>

    <AppFooter />
  </div>
</template>
