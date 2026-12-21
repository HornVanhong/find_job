import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { SAMPLE_COMPANIES, SAMPLE_OPPORTUNITIES } from '@/data/opportunities'
import type {
  CompanySummary,
  ExperienceLevel,
  Opportunity,
  OpportunityFilterState,
  OpportunityType,
} from '@/types/opportunity'

export interface ToastNotice {
  id: number
  text: string
  tone: 'indigo' | 'emerald'
}

export const useOpportunityStore = defineStore('opportunities', () => {
  const opportunities = ref<Opportunity[]>(SAMPLE_OPPORTUNITIES)
  const companies = ref<CompanySummary[]>(SAMPLE_COMPANIES)
  const savedIds = ref<string[]>([])
  const selectedOpportunityId = ref<string | null>(null)
  const isLoading = ref(false)
  const demoModalOpen = ref(false)
  const completedMilestones = ref<string[]>(['discover-0', 'prepare-0'])
  const toast = ref<ToastNotice | null>(null)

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

  const savedCount = computed(() => savedIds.value.length)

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
    selectedOpportunityId,
    selectedOpportunity,
    selectedCompany,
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
