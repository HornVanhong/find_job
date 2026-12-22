<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  ArrowLeft,
  ArrowUpDown,
  Bookmark,
  Building2,
  ChevronDown,
  Compass,
  FileText,
  Info,
  Layers,
  LayoutGrid,
  LogIn,
  LogOut,
  MapPin,
  PanelLeft,
  RotateCcw,
  Rows3,
  Search,
  Send,
  ShieldCheck,
  SlidersHorizontal,
  Sparkles,
  UserRound,
  X,
} from 'lucide-vue-next'
import AppFooter from '@/components/common/AppFooter.vue'
import AppNavbar from '@/components/common/AppNavbar.vue'
import BackgroundBeams from '@/components/aceternity/BackgroundBeams.vue'
import OpportunityCard from '@/components/common/OpportunityCard.vue'
import OpportunityCardSkeleton from '@/components/common/OpportunityCardSkeleton.vue'
import OpportunityDetailModal from '@/components/common/OpportunityDetailModal.vue'
import OpportunitiesSidebar, {
  type SidebarPreset,
} from '@/components/opportunities/OpportunitiesSidebar.vue'
import OpportunityInspector from '@/components/opportunities/OpportunityInspector.vue'
import OpportunityListRow from '@/components/opportunities/OpportunityListRow.vue'
import { CAMBODIA_LOCATIONS } from '@/data/opportunities'
import { useAuthStore } from '@/stores/auth'
import { useOpportunityStore } from '@/stores/opportunities'
import type {
  CompanySummary,
  ExperienceLevel,
  Opportunity,
  OpportunitySort,
  OpportunityType,
} from '@/types/opportunity'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const store = useOpportunityStore()

const liveCount = computed(() => store.opportunities.filter((item) => !item.isSample).length)
const sampleCount = computed(() => store.opportunities.filter((item) => item.isSample).length)
const hasLiveRoles = computed(() => liveCount.value > 0)

const catalogBadgeLabel = computed(() => {
  if (liveCount.value > 0 && sampleCount.value > 0) {
    return `${liveCount.value} live · ${sampleCount.value} sample`
  }
  if (liveCount.value > 0) {
    return `${liveCount.value} live opportunities`
  }
  return 'Sample preview data'
})

async function handleSignOut(): Promise<void> {
  await authStore.logout()
  workspaceMenuOpen.value = false
  await router.push('/auth')
}

const mobileSidebarOpen = ref(false)
const workspaceMenuOpen = ref(false)
const workspaceMenuRef = ref<HTMLElement | null>(null)
const searchInputRef = ref<HTMLInputElement | null>(null)
const inspectedId = ref<string | null>(null)
const viewMode = ref<'grid' | 'split'>('grid')
let pendingSlashFocus = false

const typeOptions: readonly ('All' | OpportunityType)[] = [
  'All',
  'Full-time',
  'Internship',
  'Part-time',
  'Contract',
]

const levelOptions: readonly ('All' | ExperienceLevel)[] = [
  'All',
  'Student / Intern',
  'Entry-level',
  'Mid-level',
]

const sortOptions: { value: OpportunitySort; label: string }[] = [
  { value: 'featured', label: 'Featured first' },
  { value: 'salary-desc', label: 'Highest salary' },
  { value: 'company-asc', label: 'Company (A–Z)' },
]

const hasActiveFilters = computed(
  () =>
    Boolean(store.filters.query.trim()) ||
    store.filters.location !== 'All locations' ||
    store.filters.type !== 'All' ||
    store.filters.level !== 'All' ||
    store.filters.onlySaved ||
    store.filters.onlyFeatured,
)

const inspectedOpportunity = computed<Opportunity | null>(() => {
  const list = store.filteredOpportunities
  if (list.length === 0) return null
  if (inspectedId.value) {
    const match = list.find((item) => item.id === inspectedId.value)
    if (match) return match
  }
  return list[0]
})

const inspectedCompany = computed<CompanySummary | null>(() => {
  if (!inspectedOpportunity.value) return null
  return (
    store.companies.find((company) => company.id === inspectedOpportunity.value?.companyId) ?? null
  )
})

function isValidType(value: unknown): value is OpportunityType {
  return (
    typeof value === 'string' &&
    ['Full-time', 'Internship', 'Part-time', 'Contract'].includes(value)
  )
}

function isValidLevel(value: unknown): value is ExperienceLevel {
  return (
    typeof value === 'string' &&
    ['Student / Intern', 'Entry-level', 'Mid-level'].includes(value)
  )
}

function syncFromRouteQuery(): void {
  const q = typeof route.query.q === 'string' ? route.query.q : ''
  const location =
    typeof route.query.location === 'string' && route.query.location.length > 0
      ? route.query.location
      : 'All locations'
  const type = isValidType(route.query.type) ? route.query.type : 'All'
  const level = isValidLevel(route.query.level) ? route.query.level : 'All'
  const onlySaved = route.query.saved === '1'
  const onlyFeatured = route.query.featured === '1'

  store.setFilters({ query: q, location, type, level, onlySaved, onlyFeatured })
}

function clearAllFilters(): void {
  store.resetFilters()
  router.replace({ path: '/jobs' })
  store.showToast('Filters reset', 'indigo')
}

function selectOpportunity(id: string): void {
  inspectedId.value = id
  if (viewMode.value === 'grid' || window.innerWidth < 1024) {
    store.openOpportunity(id)
  }
}

function applyPreset(preset: SidebarPreset): void {
  store.resetFilters()

  if (preset === 'featured') {
    store.setFilters({ onlyFeatured: true })
    router.replace({ path: '/jobs', query: { featured: '1' } })
    return
  }

  if (preset === 'internships') {
    store.setFilters({ type: 'Internship' })
    router.replace({ path: '/jobs', query: { type: 'Internship' } })
    return
  }

  if (preset === 'entry-level') {
    store.setFilters({ level: 'Entry-level' })
    router.replace({ path: '/jobs', query: { level: 'Entry-level' } })
    return
  }

  if (preset === 'remote-hybrid') {
    store.setFilters({ location: 'Hybrid' })
    router.replace({ path: '/jobs', query: { location: 'Hybrid' } })
    return
  }

  if (preset === 'saved') {
    store.setFilters({ onlySaved: true })
    router.replace({ path: '/jobs', query: { saved: '1' } })
    return
  }

  router.replace({ path: '/jobs' })
}

function handleKeydown(event: KeyboardEvent): void {
  if (event.key === 'Escape') {
    workspaceMenuOpen.value = false
    mobileSidebarOpen.value = false
    return
  }

  const target = event.target as HTMLElement | null
  const isTyping =
    target?.tagName === 'INPUT' || target?.tagName === 'SELECT' || target?.tagName === 'TEXTAREA'

  if (event.key === '/' && !isTyping) {
    event.preventDefault()
    pendingSlashFocus = true
    return
  }

  if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === 'k') {
    event.preventDefault()
    searchInputRef.value?.focus()
    return
  }

  if (
    viewMode.value === 'split' &&
    !isTyping &&
    (event.key === 'ArrowDown' || event.key === 'ArrowUp')
  ) {
    const list = store.filteredOpportunities
    if (list.length === 0) return
    event.preventDefault()
    const currentIndex = list.findIndex((item) => item.id === inspectedOpportunity.value?.id)
    const nextIndex =
      event.key === 'ArrowDown'
        ? (currentIndex + 1) % list.length
        : (currentIndex - 1 + list.length) % list.length
    inspectedId.value = list[nextIndex].id
  }
}

function handleKeyup(event: KeyboardEvent): void {
  if (event.key === '/' && pendingSlashFocus) {
    pendingSlashFocus = false
    searchInputRef.value?.focus()
  }
}

function handleOutsideClick(event: MouseEvent): void {
  if (
    workspaceMenuOpen.value &&
    workspaceMenuRef.value &&
    !workspaceMenuRef.value.contains(event.target as Node)
  ) {
    workspaceMenuOpen.value = false
  }
}

watch(
  () => route.query,
  () => {
    syncFromRouteQuery()
  },
  { immediate: true },
)

onMounted(() => {
  window.addEventListener('keydown', handleKeydown)
  window.addEventListener('keyup', handleKeyup)
  window.addEventListener('click', handleOutsideClick)
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeydown)
  window.removeEventListener('keyup', handleKeyup)
  window.removeEventListener('click', handleOutsideClick)
  store.closeOpportunity()
})
</script>

<template>
  <div class="flex min-h-screen flex-col bg-[#07070d] text-slate-100">
    <!-- Mobile & Tablet Navbar (< lg) -->
    <div class="lg:hidden">
      <AppNavbar />
    </div>

    <div class="flex flex-1 flex-col lg:flex-row">
      <!-- Desktop Left Workspace Rail -->
      <div class="hidden lg:block lg:shrink-0">
        <div class="sticky top-0 h-screen overflow-y-auto">
          <OpportunitiesSidebar @select-preset="applyPreset" />
        </div>
      </div>

      <!-- Main Column -->
      <div class="flex min-w-0 flex-1 flex-col">
        <!-- Desktop Top Workspace Bar -->
        <header
          class="sticky top-0 z-30 hidden h-14 items-center justify-between gap-4 border-b border-white/10 bg-[#0b0b16]/90 px-6 backdrop-blur-md lg:flex"
        >
          <div class="flex min-w-0 items-center gap-2.5">
            <span class="text-sm font-bold tracking-tight text-white">Opportunities</span>
            <span class="text-slate-600">/</span>
            <span class="text-xs font-medium text-slate-400">Cambodia</span>
            <span
              class="chip chip--soft chip--sm"
              :class="
                hasLiveRoles
                  ? 'chip--success border border-emerald-500/25 bg-emerald-500/10 text-emerald-300'
                  : 'chip--warning border border-amber-500/25 bg-amber-500/10 text-amber-300'
              "
            >
              <ShieldCheck v-if="hasLiveRoles" class="size-3" />
              <Info v-else class="size-3" />
              <span class="chip__label">{{ catalogBadgeLabel }}</span>
            </span>
          </div>

          <div class="flex shrink-0 items-center gap-2">
            <RouterLink
              v-if="authStore.isEmployer"
              to="/employer"
              class="inline-flex items-center gap-1.5 rounded-lg border border-emerald-500/30 bg-emerald-500/10 px-2.5 py-1 text-xs font-semibold whitespace-nowrap text-emerald-200 transition hover:bg-emerald-500/20"
            >
              <ArrowLeft class="size-3" />
              <span>Employer Portal</span>
            </RouterLink>
            <RouterLink
              v-else-if="authStore.isAdmin"
              to="/admin"
              class="inline-flex items-center gap-1.5 rounded-lg border border-violet-500/30 bg-violet-500/10 px-2.5 py-1 text-xs font-semibold whitespace-nowrap text-violet-200 transition hover:bg-violet-500/20"
            >
              <ArrowLeft class="size-3" />
              <span>Admin Console</span>
            </RouterLink>

            <RouterLink
              to="/applications"
              class="inline-flex items-center gap-1.5 rounded-lg px-2.5 py-1 text-xs font-medium whitespace-nowrap text-slate-300 transition hover:bg-white/10 hover:text-white"
            >
              <Send class="size-3 text-emerald-400" />
              <span>Applications ({{ store.activeApplicationCount }})</span>
            </RouterLink>
            <RouterLink
              to="/journey"
              class="rounded-lg px-2.5 py-1 text-xs font-medium whitespace-nowrap text-slate-300 transition hover:bg-white/10 hover:text-white"
            >
              Career Journey
            </RouterLink>

            <div class="mx-1 h-4 w-px bg-white/10"></div>

            <button
              type="button"
              class="button button--sm whitespace-nowrap"
              :class="
                store.filters.onlySaved
                  ? 'button--secondary border-[#734bff]/50 bg-[#734bff]/20 text-violet-200'
                  : 'button--outline border-white/15 bg-white/5 text-slate-200 hover:bg-white/10'
              "
              :aria-pressed="store.filters.onlySaved"
              @click="applyPreset(store.filters.onlySaved ? 'all' : 'saved')"
            >
              <Bookmark
                class="size-3.5"
                :class="store.savedCount > 0 ? 'fill-current text-violet-400' : 'text-slate-400'"
              />
              <span>Saved</span>
              <span class="font-bold tabular-nums">{{ store.savedCount }}</span>
            </button>

            <RouterLink
              v-if="!authStore.isAuthenticated"
              to="/auth"
              class="button button--primary button--sm whitespace-nowrap text-xs shadow-md shadow-[#734bff]/25"
            >
              <LogIn class="size-3.5" />
              <span>Sign In</span>
            </RouterLink>

            <div ref="workspaceMenuRef" class="relative">
              <button
                type="button"
                class="button button--tertiary button--sm border border-white/10 bg-white/5 whitespace-nowrap text-slate-200 hover:bg-white/10"
                :aria-expanded="workspaceMenuOpen"
                aria-haspopup="menu"
                @click="workspaceMenuOpen = !workspaceMenuOpen"
              >
                <UserRound class="size-3.5 text-violet-400" />
                <span class="max-w-36 truncate">
                  {{ authStore.user ? authStore.user.fullName : 'Guest Preview' }}
                </span>
                <ChevronDown class="size-3 text-slate-400" />
              </button>

              <div
                v-if="workspaceMenuOpen"
                role="menu"
                class="card card--default absolute right-0 mt-2 w-72 border border-white/15 bg-[#121220] p-3.5 shadow-[0_24px_60px_rgba(0,0,0,0.65)]"
              >
                <div class="border-b border-white/10 pb-2.5">
                  <div class="flex items-center justify-between gap-2">
                    <p class="truncate text-xs font-bold text-white">
                      {{ authStore.user ? authStore.user.fullName : 'Candidate Workspace' }}
                    </p>
                    <span
                      class="rounded border border-violet-500/30 bg-violet-500/15 px-1.5 py-0.5 text-[10px] font-semibold text-violet-300"
                    >
                      {{ authStore.user ? authStore.user.role : 'Guest' }}
                    </span>
                  </div>
                  <p class="mt-1 truncate text-[11px] leading-4 text-slate-400">
                    {{
                      authStore.user
                        ? authStore.user.email
                        : 'Sign in or create an account to save applications and CVs.'
                    }}
                  </p>
                </div>

                <div class="mt-2 space-y-1">
                  <RouterLink
                    v-if="authStore.isEmployer"
                    to="/employer"
                    role="menuitem"
                    class="flex items-center gap-2 rounded-lg px-2.5 py-1.5 text-xs font-semibold text-emerald-300 transition hover:bg-white/10"
                    @click="workspaceMenuOpen = false"
                  >
                    <Building2 class="size-3.5" />
                    Employer Portal
                  </RouterLink>
                  <RouterLink
                    v-if="authStore.isAdmin"
                    to="/admin"
                    role="menuitem"
                    class="flex items-center gap-2 rounded-lg px-2.5 py-1.5 text-xs font-semibold text-violet-300 transition hover:bg-white/10"
                    @click="workspaceMenuOpen = false"
                  >
                    <ShieldCheck class="size-3.5" />
                    Admin Console
                  </RouterLink>
                  <RouterLink
                    to="/cv"
                    role="menuitem"
                    class="flex items-center justify-between rounded-lg px-2.5 py-1.5 text-xs font-medium text-slate-200 transition hover:bg-white/10"
                    @click="workspaceMenuOpen = false"
                  >
                    <span class="flex items-center gap-2">
                      <FileText class="size-3.5 text-violet-400" />
                      My CV
                    </span>
                    <span
                      class="text-[11px] font-semibold"
                      :class="store.savedCv ? 'text-emerald-400' : 'text-slate-400'"
                    >
                      {{ store.savedCv ? 'Ready' : 'Upload' }}
                    </span>
                  </RouterLink>
                  <RouterLink
                    to="/applications"
                    role="menuitem"
                    class="flex items-center justify-between rounded-lg px-2.5 py-1.5 text-xs font-medium text-slate-200 transition hover:bg-white/10"
                    @click="workspaceMenuOpen = false"
                  >
                    <span class="flex items-center gap-2">
                      <Send class="size-3.5 text-emerald-400" />
                      My Applications
                    </span>
                    <span class="font-semibold tabular-nums">{{ store.activeApplicationCount }}</span>
                  </RouterLink>
                  <button
                    type="button"
                    role="menuitem"
                    class="flex w-full items-center justify-between rounded-lg px-2.5 py-1.5 text-left text-xs font-medium text-slate-200 transition hover:bg-violet-500/15 hover:text-violet-200"
                    @click="
                      () => {
                        applyPreset('saved')
                        workspaceMenuOpen = false
                      }
                    "
                  >
                    <span class="flex items-center gap-2">
                      <Bookmark class="size-3.5 text-violet-400" />
                      Saved Shortlist
                    </span>
                    <span class="font-semibold tabular-nums">{{ store.savedCount }}</span>
                  </button>
                  <RouterLink
                    to="/journey"
                    role="menuitem"
                    class="flex items-center gap-2 rounded-lg px-2.5 py-1.5 text-xs font-medium text-slate-200 transition hover:bg-white/10"
                    @click="workspaceMenuOpen = false"
                  >
                    <Compass class="size-3.5 text-slate-400" />
                    Career Readiness Guide
                  </RouterLink>
                  <RouterLink
                    to="/#trust"
                    role="menuitem"
                    class="flex items-center gap-2 rounded-lg px-2.5 py-1.5 text-xs font-medium text-slate-200 transition hover:bg-white/10"
                    @click="workspaceMenuOpen = false"
                  >
                    <ShieldCheck class="size-3.5 text-emerald-400" />
                    Employer Verification
                  </RouterLink>

                  <div class="mt-1.5 border-t border-white/10 pt-1.5">
                    <button
                      v-if="authStore.isAuthenticated"
                      type="button"
                      role="menuitem"
                      class="flex w-full items-center gap-2 rounded-lg px-2.5 py-1.5 text-left text-xs font-medium text-rose-300 transition hover:bg-white/10"
                      @click="handleSignOut"
                    >
                      <LogOut class="size-3.5" />
                      Sign Out
                    </button>
                    <RouterLink
                      v-else
                      to="/auth"
                      role="menuitem"
                      class="flex items-center gap-2 rounded-lg px-2.5 py-1.5 text-xs font-semibold text-violet-300 transition hover:bg-white/10"
                      @click="workspaceMenuOpen = false"
                    >
                      <LogIn class="size-3.5" />
                      Sign In / Register
                    </RouterLink>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </header>

        <!-- Discovery Page Heading + Search Banner -->
        <section class="bg-hero-lavender relative overflow-hidden border-b border-white/10 px-4 py-8 sm:px-6 sm:py-10">
          <BackgroundBeams />
          <div class="relative mx-auto max-w-6xl">
            <div class="flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
              <div>
                <div class="inline-flex items-center gap-1.5 text-[11px] font-bold tracking-wider text-violet-400 uppercase">
                  <Sparkles class="size-3.5" />
                  <span>Cambodia Career Discovery</span>
                </div>
                <h1 class="mt-2 text-3xl font-extrabold tracking-[-0.045em] text-white sm:text-[2.65rem]">
                  {{ hasLiveRoles ? 'Explore career opportunities' : 'Explore sample opportunities' }}
                </h1>
                <p class="mt-1 text-sm text-slate-300">
                  Filter transparent internships, entry-level roles, and full-time openings by
                  location and readiness criteria.
                </p>
              </div>

              <button
                type="button"
                class="button button--outline button--sm self-start border-white/15 bg-[#121220] text-slate-200 hover:bg-white/10 lg:hidden"
                :aria-expanded="mobileSidebarOpen"
                @click="mobileSidebarOpen = !mobileSidebarOpen"
              >
                <PanelLeft class="size-3.5 text-violet-400" />
                <span>{{ mobileSidebarOpen ? 'Hide views' : 'Views' }}</span>
              </button>
            </div>

            <div
              v-if="mobileSidebarOpen"
              class="mt-4 overflow-hidden rounded-2xl border border-white/12 bg-[#0d0d17] shadow-xl lg:hidden"
            >
              <OpportunitiesSidebar
                :mobile-open="mobileSidebarOpen"
                @select-preset="applyPreset"
                @close-mobile="mobileSidebarOpen = false"
              />
            </div>

            <!-- MUI Outlined Search & Filter Toolbar -->
            <div
              aria-label="Search and filter opportunities"
              class="mui-paper mt-7 rounded-2xl border border-white/12 bg-[#10101c]/95 p-3.5 backdrop-blur-md"
            >
              <div
                class="grid gap-3 md:grid-cols-2 lg:grid-cols-4 2xl:grid-cols-[minmax(220px,1.6fr)_165px_145px_165px_180px_auto] 2xl:items-center"
              >
                <label class="mui-field h-11 min-w-0 gap-2 px-3 md:col-span-2 lg:col-span-3 2xl:col-span-1">
                  <span class="mui-field-label">Search keyword</span>
                  <Search class="size-4 shrink-0 text-slate-400" />
                  <input
                    ref="searchInputRef"
                    :value="store.filters.query"
                    type="search"
                    class="w-full min-w-0 bg-transparent text-xs text-white outline-none placeholder:text-slate-500 sm:text-sm"
                    placeholder="Role, skill, or company..."
                    @input="store.setFilters({ query: ($event.target as HTMLInputElement).value })"
                  />
                  <button
                    v-if="store.filters.query"
                    type="button"
                    class="inline-flex size-5 shrink-0 items-center justify-center rounded text-slate-400 hover:bg-white/10 hover:text-white"
                    aria-label="Clear search query"
                    @click="store.setFilters({ query: '' })"
                  >
                    <X class="size-3.5" />
                  </button>
                  <kbd
                    v-else
                    class="hidden rounded border border-white/15 bg-white/5 px-1.5 py-0.5 text-[10px] font-medium text-slate-400 sm:inline-block"
                  >
                    /
                  </kbd>
                </label>

                <label class="mui-field h-11 min-w-0 gap-1.5 px-3">
                  <span class="mui-field-label">Location</span>
                  <MapPin class="size-3.5 shrink-0 text-slate-400" />
                  <select
                    :value="store.filters.location"
                    class="w-full min-w-0 cursor-pointer bg-transparent text-xs font-semibold whitespace-nowrap text-slate-100 outline-none [&>option]:bg-[#121220] [&>option]:text-slate-100"
                    @change="
                      store.setFilters({ location: ($event.target as HTMLSelectElement).value })
                    "
                  >
                    <option v-for="loc in CAMBODIA_LOCATIONS" :key="loc" :value="loc">
                      {{ loc }}
                    </option>
                  </select>
                </label>

                <label class="mui-field h-11 min-w-0 gap-1.5 px-3">
                  <span class="mui-field-label">Role type</span>
                  <Layers class="size-3.5 shrink-0 text-slate-400" />
                  <select
                    :value="store.filters.type"
                    class="w-full min-w-0 cursor-pointer bg-transparent text-xs font-semibold whitespace-nowrap text-slate-100 outline-none [&>option]:bg-[#121220] [&>option]:text-slate-100"
                    @change="
                      store.setFilters({
                        type: ($event.target as HTMLSelectElement).value as 'All' | OpportunityType,
                      })
                    "
                  >
                    <option v-for="option in typeOptions" :key="option" :value="option">
                      {{ option === 'All' ? 'All types' : option }}
                    </option>
                  </select>
                </label>

                <label class="mui-field h-11 min-w-0 gap-1.5 px-3">
                  <span class="mui-field-label">Experience</span>
                  <SlidersHorizontal class="size-3.5 shrink-0 text-slate-400" />
                  <select
                    :value="store.filters.level"
                    class="w-full min-w-0 cursor-pointer bg-transparent text-xs font-semibold whitespace-nowrap text-slate-100 outline-none [&>option]:bg-[#121220] [&>option]:text-slate-100"
                    @change="
                      store.setFilters({
                        level: ($event.target as HTMLSelectElement).value as
                          | 'All'
                          | ExperienceLevel,
                      })
                    "
                  >
                    <option v-for="level in levelOptions" :key="level" :value="level">
                      {{ level === 'All' ? 'All levels' : level }}
                    </option>
                  </select>
                </label>

                <label class="mui-field h-11 min-w-0 gap-1.5 px-3">
                  <span class="mui-field-label">Sort by</span>
                  <ArrowUpDown class="size-3.5 shrink-0 text-slate-400" />
                  <select
                    :value="store.filters.sortBy"
                    class="w-full min-w-0 cursor-pointer bg-transparent text-xs font-semibold whitespace-nowrap text-slate-100 outline-none [&>option]:bg-[#121220] [&>option]:text-slate-100"
                    @change="
                      store.setFilters({
                        sortBy: ($event.target as HTMLSelectElement).value as OpportunitySort,
                      })
                    "
                  >
                    <option v-for="option in sortOptions" :key="option.value" :value="option.value">
                      {{ option.label }}
                    </option>
                  </select>
                </label>

                <button
                  v-ripple
                  type="button"
                  class="button h-11 w-full !rounded-xl px-3.5 text-xs font-semibold whitespace-nowrap md:col-span-2 lg:col-span-4 2xl:col-span-1"
                  :class="
                    store.filters.onlySaved
                      ? 'button--primary shadow-[0_6px_18px_rgba(115,75,255,0.4)]'
                      : 'button--outline border-white/15 bg-white/5 text-slate-200 hover:bg-white/10'
                  "
                  :aria-pressed="store.filters.onlySaved"
                  @click="store.setFilters({ onlySaved: !store.filters.onlySaved })"
                >
                  <Bookmark
                    class="size-3.5"
                    :class="{ 'fill-current': store.filters.onlySaved }"
                  />
                  <span>Saved ({{ store.savedCount }})</span>
                </button>
              </div>
            </div>
          </div>
        </section>

        <!-- Results Area -->
        <main class="flex-1 bg-[#080810] px-4 py-8 sm:px-6">
          <div class="mx-auto max-w-6xl">
            <div class="mb-4 flex flex-wrap items-center justify-between gap-3">
              <div class="flex flex-wrap items-center gap-3">
                <div class="flex items-center gap-2">
                  <span class="h-4 w-1 rounded-full bg-[#734bff]" aria-hidden="true"></span>
                  <p class="text-sm font-semibold text-white">
                    Showing
                    <span class="tabular-nums">{{ store.filteredOpportunities.length }}</span>
                    {{ hasLiveRoles ? '' : 'sample ' }}{{ store.filteredOpportunities.length === 1 ? 'opportunity' : 'opportunities' }}
                  </p>
                </div>

                <button
                  v-if="hasActiveFilters"
                  v-ripple
                  type="button"
                  class="button button--secondary button--sm border border-violet-500/35 bg-violet-500/15 text-xs text-violet-300 hover:bg-violet-500/25"
                  @click="clearAllFilters"
                >
                  <RotateCcw class="size-3" />
                  <span>Reset filters</span>
                </button>
              </div>

              <!-- Desktop View Mode Switcher -->
              <div
                class="tabs__list-container hidden border border-white/10 bg-[#10101b] p-1 lg:inline-flex"
                role="group"
                aria-label="Layout view mode"
              >
                <div class="tabs__list gap-1 p-0" data-orientation="horizontal">
                  <button
                    v-ripple
                    type="button"
                    class="button button--sm text-xs"
                    :class="viewMode === 'grid' ? 'button--primary' : 'button--ghost text-slate-300 hover:bg-white/5 hover:text-white'"
                    :aria-pressed="viewMode === 'grid'"
                    @click="viewMode = 'grid'"
                  >
                    <LayoutGrid class="size-3.5" />
                    <span>Cards</span>
                  </button>
                  <button
                    v-ripple
                    type="button"
                    class="button button--sm text-xs"
                    :class="viewMode === 'split' ? 'button--primary' : 'button--ghost text-slate-300 hover:bg-white/5 hover:text-white'"
                    :aria-pressed="viewMode === 'split'"
                    @click="viewMode = 'split'"
                  >
                    <Rows3 class="size-3.5" />
                    <span>Split Inspector</span>
                  </button>
                </div>
              </div>
            </div>

            <!-- Loading Skeletons -->
            <div
              v-if="store.isLoading"
              class="grid gap-5 md:grid-cols-2 2xl:grid-cols-3"
            >
              <OpportunityCardSkeleton v-for="n in 6" :key="n" />
            </div>

            <!-- Empty State -->
            <div
              v-else-if="store.filteredOpportunities.length === 0"
              class="rounded-2xl border border-dashed border-white/15 bg-[#10101b] p-12 text-center"
            >
              <p class="text-base font-bold text-white">
                {{ hasLiveRoles ? 'No matching opportunities' : 'No matching sample opportunities' }}
              </p>
              <p class="mx-auto mt-2 max-w-md text-sm text-slate-400">
                Try another keyword, switch Cambodian locations, or reset active filters.
              </p>
              <button
                type="button"
                class="button button--primary button--sm mt-5"
                @click="clearAllFilters"
              >
                <RotateCcw class="size-3.5" />
                <span>Reset filters</span>
              </button>
            </div>

            <!-- Grid View -->
            <div
              v-else-if="viewMode === 'grid'"
              class="grid gap-5 md:grid-cols-2 2xl:grid-cols-3"
            >
              <OpportunityCard
                v-for="job in store.filteredOpportunities"
                :key="job.id"
                :opportunity="job"
                :saved="store.isSaved(job.id)"
                @select="selectOpportunity"
                @toggle-save="store.toggleSaved"
              />
            </div>

            <!-- Split Inspector View (Desktop lg+) -->
            <div v-else class="flex flex-col gap-5 lg:flex-row lg:items-start">
              <section
                aria-label="Opportunity list"
                class="min-w-0 flex-1 lg:w-[390px] lg:flex-none xl:w-[430px]"
              >
                <div class="space-y-2.5">
                  <OpportunityListRow
                    v-for="job in store.filteredOpportunities"
                    :key="job.id"
                    :opportunity="job"
                    :selected="inspectedOpportunity?.id === job.id"
                    :saved="store.isSaved(job.id)"
                    @select="selectOpportunity"
                    @toggle-save="store.toggleSaved"
                  />
                </div>
              </section>

              <div class="hidden min-w-0 flex-1 lg:block">
                <div class="lg:sticky lg:top-20 lg:max-h-[calc(100vh-6.5rem)] lg:overflow-y-auto">
                  <OpportunityInspector
                    :opportunity="inspectedOpportunity"
                    :company="inspectedCompany"
                    :saved="inspectedOpportunity ? store.isSaved(inspectedOpportunity.id) : false"
                    @toggle-save="store.toggleSaved"
                    @reset-filters="clearAllFilters"
                  />
                </div>
              </div>
            </div>
          </div>
        </main>

        <AppFooter />
      </div>
    </div>

    <OpportunityDetailModal
      :opportunity="store.selectedOpportunity"
      :company="store.selectedCompany"
      :saved="store.selectedOpportunity ? store.isSaved(store.selectedOpportunity.id) : false"
      @close="store.closeOpportunity"
      @toggle-save="store.toggleSaved"
    />
  </div>
</template>
