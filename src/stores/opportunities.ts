import { computed, ref, watch } from 'vue'
import { defineStore } from 'pinia'
import { SAMPLE_COMPANIES, SAMPLE_OPPORTUNITIES } from '@/data/opportunities'
import {
  createJobApplicationRecord,
  hasActiveApplication,
  transitionApplicationStatus,
} from '@/utils/applicationValidation'
import {
  buildSavedCvRecord,
} from '@/utils/cvDocument'
import type {
  ApplicationSubmissionInput,
  CompanySummary,
  ExperienceLevel,
  JobApplication,
  Opportunity,
  OpportunityFilterState,
  OpportunityType,
  SavedCvDocument,
} from '@/types/opportunity'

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

  function toggleSaved(id: string): void {
    const role = opportunities.value.find((item) => item.id === id)
    if (savedIds.value.includes(id)) {
      savedIds.value = savedIds.value.filter((savedId) => savedId !== id)
      showToast(role ? `Removed "${role.title}" from shortlist` : 'Removed from shortlist', 'indigo')
      return
    }
    savedIds.value = [...savedIds.value, id]
    showToast(role ? `Saved "${role.title}" to shortlist` : 'Saved to shortlist', 'emerald')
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

  function submitApplication(input: ApplicationSubmissionInput): JobApplication {
    const record = createJobApplicationRecord(input, applications.value)
    applications.value = [record, ...applications.value]
    if (!completedMilestones.value.includes('apply-0')) {
      completedMilestones.value = [...completedMilestones.value, 'apply-0']
    }
    const role = opportunities.value.find((item) => item.id === input.opportunityId)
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

  function clearSavedCv(): void {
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

  function withdrawApplication(applicationId: string): void {
    const target = applications.value.find((item) => item.id === applicationId)
    if (!target || target.status === 'withdrawn') return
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
    isLoading,
    demoModalOpen,
    completedMilestones,
    toast,
    filters,
    filteredOpportunities,
    featuredOpportunities,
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
