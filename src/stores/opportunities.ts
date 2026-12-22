import { computed, ref, watch } from 'vue'
import { defineStore } from 'pinia'
import { apiRequest } from '@/api/client'
import { SAMPLE_COMPANIES, SAMPLE_OPPORTUNITIES } from '@/data/opportunities'
import { useAuthStore } from '@/stores/auth'
import {
  createJobApplicationRecord,
  hasActiveApplication,
  transitionApplicationStatus,
} from '@/utils/applicationValidation'
import {
  MAX_PERSISTED_CV_DATA_URL_BYTES,
  buildSavedCvRecord,
  createSamplePdfDataUrl,
  readFileAsDataUrl,
} from '@/utils/cvDocument'
import type {
  ApplicationStatus,
  ApplicationSubmissionInput,
  CompanySummary,
  ExperienceLevel,
  JobApplication,
  Opportunity,
  OpportunityFilterState,
  OpportunityType,
  SavedCvDocument,
} from '@/types/opportunity'

interface BackendDocumentDto {
  id: string
  originalName: string
  mimeType: string
  sizeBytes: number
  primaryCv: boolean
  createdAt: string
  contentUrl: string
}

interface BackendApplicationEventDto {
  id: string
  oldStatus: string | null
  newStatus: string
  note: string
  createdAt: string
}

interface BackendApplicationDto {
  id: string
  opportunityId: string
  candidateId: string
  fullName: string
  email: string
  phone: string
  applicantLocation: string
  portfolioUrl?: string
  coverLetter?: string
  cvDocument: BackendDocumentDto
  confirmedChecklistItems: string[]
  status: string
  appliedAt: string
  events: BackendApplicationEventDto[]
  isSample: boolean
}

function mapBackendApplication(dto: BackendApplicationDto): JobApplication {
  return {
    id: dto.id,
    opportunityId: dto.opportunityId,
    fullName: dto.fullName,
    email: dto.email,
    phone: dto.phone,
    location: dto.applicantLocation,
    portfolioUrl: dto.portfolioUrl,
    coverLetter: dto.coverLetter,
    cvDocument: {
      id: dto.cvDocument.id,
      originalName: dto.cvDocument.originalName,
      mimeType: dto.cvDocument.mimeType,
      sizeBytes: dto.cvDocument.sizeBytes,
      contentUrl: dto.cvDocument.contentUrl,
    },
    confirmedChecklistItems: dto.confirmedChecklistItems ?? [],
    status: dto.status.toLowerCase() as ApplicationStatus,
    appliedAt: dto.appliedAt,
    events: (dto.events ?? []).map((evt) => ({
      id: evt.id,
      oldStatus: evt.oldStatus ? (evt.oldStatus.toLowerCase() as ApplicationStatus) : null,
      newStatus: evt.newStatus.toLowerCase() as ApplicationStatus,
      note: evt.note,
      createdAt: evt.createdAt,
    })),
    isSample: dto.isSample,
  }
}

function dataUrlToFile(dataUrl: string, filename: string, mimeType: string): File {
  const base64 = dataUrl.slice(dataUrl.indexOf(',') + 1)
  const binary = atob(base64)
  const bytes = new Uint8Array(binary.length)
  for (let i = 0; i < binary.length; i += 1) {
    bytes[i] = binary.charCodeAt(i)
  }
  return new File([bytes], filename, { type: mimeType })
}

const APPLICATIONS_STORAGE_KEY = 'nextstep.applications.v1'
const SAVED_CV_STORAGE_KEY = 'nextstep.saved_cv.v1'

function loadStoredCv(): SavedCvDocument | null {
  if (typeof window === 'undefined') return null
  try {
    const raw = window.localStorage.getItem(SAVED_CV_STORAGE_KEY)
    if (!raw) return null
    const parsed = JSON.parse(raw)
    if (
      parsed &&
      typeof parsed.id === 'string' &&
      typeof parsed.originalName === 'string' &&
      typeof parsed.sizeBytes === 'number'
    ) {
      return parsed as SavedCvDocument
    }
    return null
  } catch {
    return null
  }
}

function loadStoredApplications(): JobApplication[] {
  if (typeof window === 'undefined') return []
  try {
    const raw = window.localStorage.getItem(APPLICATIONS_STORAGE_KEY)
    if (!raw) return []
    const parsed = JSON.parse(raw)
    if (!Array.isArray(parsed)) return []
    return parsed.filter(
      (item): item is JobApplication =>
        Boolean(item) &&
        typeof item.id === 'string' &&
        typeof item.opportunityId === 'string' &&
        typeof item.status === 'string' &&
        Array.isArray(item.events),
    )
  } catch {
    return []
  }
}

export interface ToastNotice {
  id: number
  text: string
  tone: 'indigo' | 'emerald'
}

export const useOpportunityStore = defineStore('opportunities', () => {
  const opportunities = ref<Opportunity[]>(SAMPLE_OPPORTUNITIES)
  const companies = ref<CompanySummary[]>(SAMPLE_COMPANIES)
  const savedIds = ref<string[]>([])
  const savedCv = ref<SavedCvDocument | null>(loadStoredCv())
  const sessionCvUrls = ref<Record<string, string>>({})
  const applications = ref<JobApplication[]>(loadStoredApplications())
  const backendConnected = ref(false)
  const selectedOpportunityId = ref<string | null>(null)
  const applyTargetOpportunityId = ref<string | null>(null)
  const isLoading = ref(false)
  const demoModalOpen = ref(false)
  const completedMilestones = ref<string[]>(['discover-0', 'prepare-0'])
  const toast = ref<ToastNotice | null>(null)

  watch(
    applications,
    (next) => {
      if (typeof window === 'undefined') return
      try {
        window.localStorage.setItem(APPLICATIONS_STORAGE_KEY, JSON.stringify(next))
      } catch {
        // Ignore storage quota errors in restricted browsing modes
      }
    },
    { deep: true },
  )

  function persistSavedCv(next: SavedCvDocument | null): void {
    if (typeof window === 'undefined') return
    try {
      if (!next) {
        window.localStorage.removeItem(SAVED_CV_STORAGE_KEY)
        return
      }
      window.localStorage.setItem(SAVED_CV_STORAGE_KEY, JSON.stringify(next))
    } catch {
      if (next) {
        try {
          const withoutDataUrl: SavedCvDocument = { ...next, dataUrl: undefined }
          window.localStorage.setItem(SAVED_CV_STORAGE_KEY, JSON.stringify(withoutDataUrl))
        } catch {
          // Ignore storage quota errors in restricted browsing modes
        }
      }
    }
  }

  const filters = ref<OpportunityFilterState>({
    query: '',
    location: 'All locations',
    type: 'All',
    level: 'All',
    onlySaved: false,
    onlyFeatured: false,
    sortBy: 'featured',
  })

  function extractMaxSalary(salaryRange: string): number {
    const matches = salaryRange.match(/\d+/g)
    if (!matches || matches.length === 0) return 0
    return Math.max(...matches.map(Number))
  }

  const filteredOpportunities = computed(() => {
    const queryLower = filters.value.query.trim().toLowerCase()

    const list = opportunities.value.filter((item) => {
      const matchesQuery =
        queryLower.length === 0 ||
        [item.title, item.companyName, item.companyIndustry, item.location, ...item.requiredSkills]
          .join(' ')
          .toLowerCase()
          .includes(queryLower)

      const matchesLocation =
        filters.value.location === 'All locations' ||
        item.location.toLowerCase() === filters.value.location.toLowerCase() ||
        item.workMode.toLowerCase() === filters.value.location.toLowerCase()

      const matchesType = filters.value.type === 'All' || item.type === filters.value.type
      const matchesLevel =
        filters.value.level === 'All' || item.experienceLevel === filters.value.level
      const matchesSaved = !filters.value.onlySaved || savedIds.value.includes(item.id)
      const matchesFeatured = !filters.value.onlyFeatured || Boolean(item.featured)

      return (
        matchesQuery &&
        matchesLocation &&
        matchesType &&
        matchesLevel &&
        matchesSaved &&
        matchesFeatured
      )
    })

    if (filters.value.sortBy === 'company-asc') {
      return [...list].sort((a, b) => a.companyName.localeCompare(b.companyName))
    }
    if (filters.value.sortBy === 'salary-desc') {
      return [...list].sort(
        (a, b) => extractMaxSalary(b.salaryRange) - extractMaxSalary(a.salaryRange),
      )
    }

    return [...list].sort((a, b) => Number(Boolean(b.featured)) - Number(Boolean(a.featured)))
  })

  const featuredOpportunities = computed(() =>
    opportunities.value.filter((item) => item.featured),
  )

  const selectedOpportunity = computed<Opportunity | null>(() => {
    if (!selectedOpportunityId.value) return null
    return opportunities.value.find((item) => item.id === selectedOpportunityId.value) ?? null
  })

  const selectedCompany = computed<CompanySummary | null>(() => {
    if (!selectedOpportunity.value) return null
    return (
      companies.value.find((company) => company.id === selectedOpportunity.value?.companyId) ?? null
    )
  })

  const applyTargetOpportunity = computed<Opportunity | null>(() => {
    if (!applyTargetOpportunityId.value) return null
    return opportunities.value.find((item) => item.id === applyTargetOpportunityId.value) ?? null
  })

  const applyTargetCompany = computed<CompanySummary | null>(() => {
    if (!applyTargetOpportunity.value) return null
    return (
      companies.value.find((company) => company.id === applyTargetOpportunity.value?.companyId) ??
      null
    )
  })

  const savedCount = computed(() => savedIds.value.length)
  const activeApplicationCount = computed(
    () => applications.value.filter((app) => app.status !== 'withdrawn').length,
  )

  let toastTimer: ReturnType<typeof setTimeout> | null = null

  function showToast(text: string, tone: 'indigo' | 'emerald' = 'indigo'): void {
    if (toastTimer) {
      clearTimeout(toastTimer)
    }
    toast.value = { id: Date.now(), text, tone }
    toastTimer = setTimeout(() => {
      toast.value = null
      toastTimer = null
    }, 2600)
  }

  function dismissToast(): void {
    if (toastTimer) {
      clearTimeout(toastTimer)
      toastTimer = null
    }
    toast.value = null
  }

  function isSaved(id: string): boolean {
    return savedIds.value.includes(id)
  }

  async function bootstrapBackendData(): Promise<void> {
    try {
      const [oppsPage, companyList] = await Promise.all([
        apiRequest<{ items: Opportunity[] }>('/api/v1/opportunities?size=50'),
        apiRequest<CompanySummary[]>('/api/v1/companies'),
      ])
      if (Array.isArray(oppsPage.items) && oppsPage.items.length > 0) {
        opportunities.value = oppsPage.items
      }
      if (Array.isArray(companyList) && companyList.length > 0) {
        companies.value = companyList
      }
      backendConnected.value = true
    } catch {
      backendConnected.value = false
      return
    }

    const authStore = useAuthStore()
    if (!authStore.isCandidate) {
      return
    }

    try {
      const [saved, primaryCv, backendApps] = await Promise.all([
        apiRequest<string[]>('/api/v1/candidate/saved'),
        apiRequest<BackendDocumentDto | undefined>('/api/v1/candidate/documents/cv'),
        apiRequest<BackendApplicationDto[]>('/api/v1/candidate/applications'),
      ])
      if (Array.isArray(saved)) {
        savedIds.value = saved
      }
      if (primaryCv && primaryCv.id) {
        savedCv.value = {
          id: primaryCv.id,
          originalName: primaryCv.originalName,
          mimeType: primaryCv.mimeType,
          sizeBytes: primaryCv.sizeBytes,
          uploadedAt: primaryCv.createdAt,
          contentUrl: primaryCv.contentUrl,
        }
      } else {
        savedCv.value = null
      }
      if (Array.isArray(backendApps)) {
        applications.value = backendApps.map(mapBackendApplication)
      }
    } catch {
      // Preserve local preview state if candidate sync fails
    }
  }

  async function toggleSaved(id: string): Promise<void> {
    const role = opportunities.value.find((item) => item.id === id)
    const authStore = useAuthStore()
    const wasSaved = savedIds.value.includes(id)

    if (wasSaved) {
      savedIds.value = savedIds.value.filter((savedId) => savedId !== id)
    } else {
      savedIds.value = [...savedIds.value, id]
    }

    if (authStore.isCandidate) {
      try {
        await apiRequest<void>(`/api/v1/candidate/saved/${id}`, {
          method: wasSaved ? 'DELETE' : 'PUT',
        })
      } catch {
        // Rollback on failure
        savedIds.value = wasSaved
          ? [...savedIds.value, id]
          : savedIds.value.filter((savedId) => savedId !== id)
        showToast('Could not update saved shortlist on server', 'indigo')
        return
      }
    }

    showToast(
      wasSaved
        ? role
          ? `Removed "${role.title}" from shortlist`
          : 'Removed from shortlist'
        : role
          ? `Saved "${role.title}" to shortlist`
          : 'Saved to shortlist',
      wasSaved ? 'indigo' : 'emerald',
    )
  }

  function isMilestoneCompleted(key: string): boolean {
    return completedMilestones.value.includes(key)
  }

  function toggleMilestone(key: string): void {
    if (completedMilestones.value.includes(key)) {
      completedMilestones.value = completedMilestones.value.filter((item) => item !== key)
      return
    }
    completedMilestones.value = [...completedMilestones.value, key]
  }

  function openOpportunity(id: string): void {
    selectedOpportunityId.value = id
  }

  function closeOpportunity(): void {
    selectedOpportunityId.value = null
  }

  function openApplyModal(id: string): void {
    selectedOpportunityId.value = null
    applyTargetOpportunityId.value = id
  }

  function closeApplyModal(): void {
    applyTargetOpportunityId.value = null
  }

  function getActiveApplication(opportunityId: string): JobApplication | null {
    return (
      applications.value.find(
        (app) => app.opportunityId === opportunityId && app.status !== 'withdrawn',
      ) ?? null
    )
  }

  function hasApplied(opportunityId: string): boolean {
    return hasActiveApplication(applications.value, opportunityId)
  }

  async function uploadCvFile(file: File, setAsPrimary = true): Promise<SavedCvDocument> {
    const authStore = useAuthStore()
    const sessionUrl = typeof URL !== 'undefined' ? URL.createObjectURL(file) : undefined

    if (authStore.isCandidate) {
      const formData = new FormData()
      formData.append('file', file)
      formData.append('primary', String(setAsPrimary))
      const doc = await apiRequest<BackendDocumentDto>('/api/v1/candidate/documents/cv', {
        method: 'POST',
        body: formData,
      })
      const record: SavedCvDocument = {
        id: doc.id,
        originalName: doc.originalName,
        mimeType: doc.mimeType,
        sizeBytes: doc.sizeBytes,
        uploadedAt: doc.createdAt,
        contentUrl: doc.contentUrl,
      }
      if (setAsPrimary) {
        if (savedCv.value && sessionCvUrls.value[savedCv.value.id] && typeof URL !== 'undefined') {
          URL.revokeObjectURL(sessionCvUrls.value[savedCv.value.id])
        }
        if (sessionUrl) {
          sessionCvUrls.value = { ...sessionCvUrls.value, [record.id]: sessionUrl }
        }
        savedCv.value = record
        persistSavedCv(record)
        showToast(`Uploaded "${record.originalName}" to My CV`, 'emerald')
      }
      return record
    }

    let dataUrl: string | undefined
    if (file.size <= MAX_PERSISTED_CV_DATA_URL_BYTES) {
      dataUrl = await readFileAsDataUrl(file)
    }
    return setSavedCv({
      originalName: file.name,
      mimeType: file.type || 'application/octet-stream',
      sizeBytes: file.size,
      dataUrl,
      sessionUrl,
      isSample: false,
    })
  }

  async function submitApplication(input: ApplicationSubmissionInput): Promise<JobApplication> {
    const authStore = useAuthStore()
    const role = opportunities.value.find((item) => item.id === input.opportunityId)

    if (authStore.isCandidate) {
      let cvDocumentId = input.cvDocument.id
      if (!cvDocumentId) {
        if (input.cvFile) {
          const uploaded = await uploadCvFile(input.cvFile, !savedCv.value)
          cvDocumentId = uploaded.id
        } else {
          const fallbackDataUrl = createSamplePdfDataUrl()
          const sampleFile = dataUrlToFile(
            fallbackDataUrl,
            input.cvDocument.originalName || 'nextstep-sample-cv-template.pdf',
            'application/pdf',
          )
          const uploaded = await uploadCvFile(sampleFile, false)
          cvDocumentId = uploaded.id
        }
      }

      const created = await apiRequest<BackendApplicationDto>('/api/v1/candidate/applications', {
        method: 'POST',
        body: JSON.stringify({
          opportunityId: input.opportunityId,
          cvDocumentId,
          fullName: input.fullName,
          email: input.email,
          phone: input.phone,
          location: input.location,
          portfolioUrl: input.portfolioUrl || undefined,
          coverLetter: input.coverLetter || undefined,
          confirmedChecklistItems: input.confirmedChecklistItems,
        }),
      })
      const mapped = mapBackendApplication(created)
      applications.value = [mapped, ...applications.value]
      if (!completedMilestones.value.includes('apply-0')) {
        completedMilestones.value = [...completedMilestones.value, 'apply-0']
      }
      showToast(
        role ? `Application submitted for "${role.title}"` : 'Application submitted',
        'emerald',
      )
      return mapped
    }

    const record = createJobApplicationRecord(input, applications.value)
    applications.value = [record, ...applications.value]
    if (!completedMilestones.value.includes('apply-0')) {
      completedMilestones.value = [...completedMilestones.value, 'apply-0']
    }
    showToast(
      role
        ? `Preview application submitted for "${role.title}"`
        : 'Preview application submitted',
      'emerald',
    )
    return record
  }

  function advancePreviewStage(applicationId: string): void {
    const target = applications.value.find((item) => item.id === applicationId)
    if (!target) return
    if (target.status === 'submitted') {
      applications.value = applications.value.map((item) =>
        item.id === applicationId
          ? transitionApplicationStatus(
              item,
              'in_review',
              'Simulated employer review started in Phase 1 preview.',
            )
          : item,
      )
      showToast('Preview status moved to In Review', 'indigo')
      return
    }
    if (target.status === 'in_review') {
      applications.value = applications.value.map((item) =>
        item.id === applicationId
          ? transitionApplicationStatus(
              item,
              'interview',
              'Simulated interview shortlist milestone reached in preview.',
            )
          : item,
      )
      showToast('Preview status moved to Interview stage', 'emerald')
    }
  }

  function setSavedCv(
    input: {
      originalName: string
      mimeType: string
      sizeBytes: number
      dataUrl?: string
      sessionUrl?: string
      isSample?: boolean
    },
  ): SavedCvDocument {
    if (savedCv.value && sessionCvUrls.value[savedCv.value.id] && typeof URL !== 'undefined') {
      URL.revokeObjectURL(sessionCvUrls.value[savedCv.value.id])
    }
    const record = buildSavedCvRecord(
      {
        originalName: input.originalName,
        mimeType: input.mimeType,
        sizeBytes: input.sizeBytes,
      },
      {
        dataUrl: input.dataUrl,
        isSample: input.isSample,
      },
    )
    if (input.sessionUrl) {
      sessionCvUrls.value = {
        ...sessionCvUrls.value,
        [record.id]: input.sessionUrl,
      }
    }
    savedCv.value = record
    persistSavedCv(record)
    showToast(`Saved "${record.originalName}" to My CV`, 'emerald')
    return record
  }

  async function clearSavedCv(): Promise<void> {
    const authStore = useAuthStore()
    const targetId = savedCv.value?.id
    if (authStore.isCandidate && targetId) {
      try {
        await apiRequest<void>(`/api/v1/candidate/documents/${targetId}`, { method: 'DELETE' })
      } catch {
        showToast('Could not remove CV on server', 'indigo')
        return
      }
    }
    if (savedCv.value && sessionCvUrls.value[savedCv.value.id] && typeof URL !== 'undefined') {
      URL.revokeObjectURL(sessionCvUrls.value[savedCv.value.id])
      const rest = { ...sessionCvUrls.value }
      delete rest[savedCv.value.id]
      sessionCvUrls.value = rest
    }
    savedCv.value = null
    persistSavedCv(null)
    showToast('Removed CV from My CV', 'indigo')
  }

  function getSavedCvSessionUrl(id: string): string | undefined {
    return sessionCvUrls.value[id]
  }

  async function withdrawApplication(applicationId: string): Promise<void> {
    const target = applications.value.find((item) => item.id === applicationId)
    if (!target || target.status === 'withdrawn') return

    const authStore = useAuthStore()
    if (authStore.isCandidate) {
      try {
        const updated = await apiRequest<BackendApplicationDto>(
          `/api/v1/candidate/applications/${applicationId}/withdraw`,
          { method: 'POST' },
        )
        const mapped = mapBackendApplication(updated)
        applications.value = applications.value.map((item) =>
          item.id === applicationId ? mapped : item,
        )
        showToast('Application withdrawn', 'indigo')
        return
      } catch {
        showToast('Could not withdraw application on server', 'indigo')
        return
      }
    }

    applications.value = applications.value.map((item) =>
      item.id === applicationId
        ? transitionApplicationStatus(
            item,
            'withdrawn',
            'Application withdrawn by candidate in preview workspace.',
          )
        : item,
    )
    showToast('Preview application withdrawn', 'indigo')
  }

  function openDemoModal(): void {
    demoModalOpen.value = true
  }

  function closeDemoModal(): void {
    demoModalOpen.value = false
  }

  function setFilters(next: Partial<OpportunityFilterState>): void {
    filters.value = {
      ...filters.value,
      ...next,
    }
  }

  function resetFilters(): void {
    filters.value = {
      query: '',
      location: 'All locations',
      type: 'All',
      level: 'All',
      onlySaved: false,
      onlyFeatured: false,
      sortBy: 'featured',
    }
  }

  function applyQuickFilter(options: {
    query?: string
    location?: string
    type?: 'All' | OpportunityType
    level?: 'All' | ExperienceLevel
  }): void {
    resetFilters()
    setFilters(options)
  }

  let loadingTimer: ReturnType<typeof setTimeout> | null = null

  function triggerPreviewRefresh(): void {
    if (loadingTimer) {
      clearTimeout(loadingTimer)
    }
    isLoading.value = true
    loadingTimer = setTimeout(() => {
      isLoading.value = false
      loadingTimer = null
    }, 220)
  }

  return {
    opportunities,
    companies,
    savedIds,
    savedCount,
    savedCv,
    applications,
    activeApplicationCount,
    selectedOpportunityId,
    selectedOpportunity,
    selectedCompany,
    applyTargetOpportunityId,
    applyTargetOpportunity,
    applyTargetCompany,
    backendConnected,
    isLoading,
    demoModalOpen,
    completedMilestones,
    toast,
    filters,
    filteredOpportunities,
    featuredOpportunities,
    bootstrapBackendData,
    isSaved,
    toggleSaved,
    isMilestoneCompleted,
    toggleMilestone,
    openOpportunity,
    closeOpportunity,
    openApplyModal,
    closeApplyModal,
    getActiveApplication,
    hasApplied,
    submitApplication,
    advancePreviewStage,
    withdrawApplication,
    setSavedCv,
    uploadCvFile,
    clearSavedCv,
    getSavedCvSessionUrl,
    openDemoModal,
    closeDemoModal,
    showToast,
    dismissToast,
    setFilters,
    resetFilters,
    applyQuickFilter,
    triggerPreviewRefresh,
  }
})
