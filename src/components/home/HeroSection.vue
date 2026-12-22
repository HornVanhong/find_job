<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  ArrowRight,
  Bookmark,
  Briefcase,
  CheckCircle2,
  ChevronDown,
  ChevronRight,
  Layers,
  MapPin,
  Play,
  Search,
  ShieldCheck,
  SlidersHorizontal,
  TrendingUp,
  Zap,
} from 'lucide-vue-next'
import heroStudentDarkUrl from '@/assets/hero-student-dark.jpg'
import BackgroundBeams from '@/components/aceternity/BackgroundBeams.vue'
import MovingBorder from '@/components/aceternity/MovingBorder.vue'
import BaseBadge from '@/components/common/BaseBadge.vue'
import CompanyLogo from '@/components/common/CompanyLogo.vue'
import {
  CAMBODIA_LOCATIONS,
  CAREER_JOURNEY_STAGES,
  POPULAR_SEARCH_TERMS,
} from '@/data/opportunities'
import { useOpportunityStore } from '@/stores/opportunities'
import type { ExperienceLevel, OpportunityType } from '@/types/opportunity'

const router = useRouter()
const store = useOpportunityStore()

const searchQuery = ref('')
const selectedLocation = ref<string>('All locations')
const selectedType = ref<'All' | OpportunityType>('All')
const selectedLevel = ref<'All' | ExperienceLevel>('All')
const onlySaved = ref(false)

const activePreviewStageIndex = ref(0)
const checklistExpanded = ref(true)

const activePreviewStage = computed(
  () => CAREER_JOURNEY_STAGES[activePreviewStageIndex.value] ?? CAREER_JOURNEY_STAGES[0],
)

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

function handleSearch(): void {
  const queryParams: Record<string, string> = {}
  if (searchQuery.value.trim()) {
    queryParams.q = searchQuery.value.trim()
  }
  if (selectedLocation.value && selectedLocation.value !== 'All locations') {
    queryParams.location = selectedLocation.value
  }
  if (selectedType.value !== 'All') {
    queryParams.type = selectedType.value
  }
  if (selectedLevel.value !== 'All') {
    queryParams.level = selectedLevel.value
  }
  if (onlySaved.value) {
    queryParams.saved = '1'
  }

  router.push({ path: '/jobs', query: queryParams })
}

function searchByTerm(term: string): void {
  router.push({ path: '/jobs', query: { q: term } })
}
</script>

<template>
  <section class="bg-hero-lavender relative isolate overflow-hidden border-b border-white/10">
    <BackgroundBeams />

    <!-- Subtle Angkor-inspired skyline silhouette watermark -->
    <svg
      class="pointer-events-none absolute right-0 bottom-0 hidden h-72 w-[30rem] text-violet-500/12 lg:block"
      viewBox="0 0 380 240"
      fill="none"
      aria-hidden="true"
    >
      <path
        d="M60 240V182H90V148L108 112L126 148V166H156V118L178 72L200 118V166H230V145L248 108L266 145V182H296V240H60Z"
        fill="currentColor"
      />
    </svg>

    <div class="relative mx-auto max-w-7xl px-4 pt-12 pb-12 sm:px-6 lg:px-8 lg:pt-16 lg:pb-14">
      <div
        class="grid gap-8 lg:grid-cols-[1fr_0.92fr] lg:items-center xl:grid-cols-[1.05fr_0.66fr_1.05fr] xl:gap-5"
      >
        <!-- Left Headline & CTAs -->
        <div class="min-w-0">
          <div class="chip chip--accent chip--soft chip--md border border-violet-500/30 shadow-sm">
            <Zap class="size-3.5 fill-violet-400/20 text-violet-300" />
            <span class="chip__label text-violet-200">Built for Cambodia · Phase 1 public discovery</span>
          </div>

          <h1
            class="mt-5 max-w-2xl text-[2.65rem] font-extrabold leading-[1.04] tracking-[-0.05em] text-white sm:text-6xl xl:text-[4rem]"
          >
            Move from learning to
            <span class="text-brand-gradient">verified career</span>
            opportunities.
          </h1>

          <p class="mt-5 max-w-xl text-base leading-7 text-slate-300 sm:text-[17px] sm:leading-8">
            NextStep helps university students, fresh graduates, and professionals across Cambodia
            <strong class="font-semibold text-white"
              >discover roles, prepare skills, apply directly, and track progress</strong
            >
            in one transparent workflow.
          </p>

          <div class="mt-8 flex flex-wrap items-center gap-3">
            <RouterLink
              v-ripple
              to="/jobs"
              class="button button--primary button--lg shadow-lg shadow-[#734bff]/35"
            >
              <Search class="size-4" />
              <span>Explore Opportunities</span>
              <ArrowRight class="size-4" />
            </RouterLink>

            <button
              v-ripple
              type="button"
              class="button button--outline button--lg border-white/15 bg-white/5 text-white hover:bg-white/10"
              @click="store.openDemoModal"
            >
              <Play class="size-4 fill-violet-400/25 text-violet-300" />
              <span>Watch Demo</span>
            </button>
          </div>
        </div>

        <!-- Center Editorial Student Visual (xl+) -->
        <div class="relative hidden min-w-0 items-end justify-center xl:flex">
          <div class="relative w-full max-w-[300px]">
            <img
              :src="heroStudentDarkUrl"
              alt="Cambodian university graduate carrying a laptop"
              class="h-auto w-full rounded-2xl object-cover [mask-image:radial-gradient(ellipse_82%_85%_at_50%_48%,#000_62%,transparent_100%)]"
            />
            <div
              class="absolute bottom-5 -left-6 flex items-center gap-2.5 rounded-xl border border-white/15 bg-[#121220]/90 px-3 py-2 shadow-2xl backdrop-blur-md"
            >
              <span
                class="grid size-8 place-items-center rounded-lg bg-violet-500/20 text-violet-300"
                aria-hidden="true"
              >
                <TrendingUp class="size-4" />
              </span>
              <div>
                <p class="text-xs font-bold text-white">Build Skills</p>
                <p class="text-[10px] font-medium text-slate-400">Grow Your Career</p>
              </div>
            </div>
          </div>
        </div>

        <!-- Right Career Workspace Preview Card -->
        <div class="mx-auto w-full min-w-0 max-w-xl">
          <MovingBorder radius-class="rounded-[1.65rem]" class="shadow-[0_28px_80px_rgba(0,0,0,0.65)]">
            <div
              class="card card--default relative min-w-0 rounded-[1.6rem] border border-white/12 bg-[#10101c]/95 p-5 shadow-none backdrop-blur-md sm:p-6"
            >
              <div class="-mx-5 -mt-5 flex items-start justify-between gap-3 rounded-t-[1.6rem] border-b border-white/10 bg-gradient-to-r from-[#1c1638] to-[#121220] px-5 py-4 sm:-mx-6 sm:-mt-6 sm:px-6">
                <div class="flex items-center gap-2.5">
                  <span
                    class="grid size-8 shrink-0 place-items-center rounded-lg bg-violet-500/20 text-violet-300"
                    aria-hidden="true"
                  >
                    <Briefcase class="size-4" />
                  </span>
                  <div>
                    <p class="text-[10px] font-bold tracking-wider text-violet-300 uppercase">
                      Career Workspace Preview
                    </p>
                    <h2 class="text-sm font-bold text-white">
                      From preparation to shortlist
                    </h2>
                  </div>
                </div>
                <BaseBadge tone="indigo">Sample UI data</BaseBadge>
              </div>

              <!-- Interactive 5-Stage Numbered Stepper -->
              <div class="mt-4">
                <p class="text-[11px] font-medium text-slate-400">End-to-end candidate workflow</p>
                <div class="relative mt-3 grid grid-cols-5 gap-1.5 before:absolute before:top-3.5 before:right-[9%] before:left-[9%] before:h-px before:bg-white/12 before:content-['']">
                  <button
                    v-for="(stage, index) in CAREER_JOURNEY_STAGES"
                    :key="stage.id"
                    type="button"
                    class="group flex flex-col items-center gap-1 rounded-lg py-1.5 text-center transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-violet-400"
                    @click="activePreviewStageIndex = index"
                  >
                    <span
                      class="grid size-7 place-items-center rounded-full border text-xs font-bold tabular-nums transition"
                      :class="
                        activePreviewStageIndex === index
                          ? 'border-violet-400 bg-[#734bff] text-white shadow-md shadow-[#734bff]/40'
                          : index < activePreviewStageIndex
                            ? 'border-violet-400/40 bg-violet-500/20 text-violet-300'
                            : 'border-white/15 bg-white/5 text-slate-400 group-hover:border-violet-400/40'
                      "
                    >
                      {{ index + 1 }}
                    </span>
                    <span
                      class="text-[11px] font-semibold"
                      :class="
                        activePreviewStageIndex === index ? 'text-violet-300' : 'text-slate-400'
                      "
                    >
                      {{ stage.shortLabel }}
                    </span>
                  </button>
                </div>
              </div>

              <!-- Transparent Readiness Checklist -->
              <div class="mt-4 rounded-xl border border-violet-500/20 bg-violet-950/25 p-3.5">
                <button
                  type="button"
                  class="flex w-full items-center justify-between gap-2 text-left"
                  :aria-expanded="checklistExpanded"
                  @click="checklistExpanded = !checklistExpanded"
                >
                  <span class="text-xs font-bold text-white">
                    {{ activePreviewStage.previewTitle }}
                  </span>
                  <span class="inline-flex items-center gap-1 text-[11px] font-semibold text-emerald-300">
                    <span>{{ activePreviewStage.previewMetricValue }}</span>
                    <ChevronDown
                      class="size-3.5 transition-transform"
                      :class="{ 'rotate-180': !checklistExpanded }"
                    />
                  </span>
                </button>

                <ul v-if="checklistExpanded" class="mt-2.5 space-y-2 text-xs text-slate-300">
                  <li
                    v-for="item in activePreviewStage.highlights"
                    :key="item"
                    class="flex items-start gap-2"
                  >
                    <CheckCircle2 class="mt-0.5 size-3.5 shrink-0 text-violet-400" />
                    <span>{{ item }}</span>
                  </li>
                </ul>
              </div>

              <!-- Sample Opportunity Previews -->
              <div class="mt-4 space-y-2">
                <button
                  v-for="job in store.featuredOpportunities.slice(0, 2)"
                  :key="job.id"
                  type="button"
                  class="flex w-full min-w-0 items-center gap-3 rounded-xl border border-white/10 bg-white/[0.03] px-3 py-2.5 text-left transition hover:border-violet-400/40 hover:bg-violet-500/10 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-violet-400"
                  @click="store.openOpportunity(job.id)"
                >
                  <CompanyLogo
                    :name="job.companyName"
                    :logo-url="job.companyLogoUrl"
                    size-class="size-8 rounded-lg text-xs"
                    fallback-class="border-violet-500/30 bg-violet-500/20 text-violet-300"
                  />
                  <div class="min-w-0 flex-1">
                    <p class="truncate text-xs font-bold text-white">{{ job.title }}</p>
                    <p class="truncate text-[11px] text-slate-400">
                      {{ job.companyName }} · {{ job.location }} · {{ job.salaryRange }}
                    </p>
                  </div>
                  <ChevronRight class="size-4 shrink-0 text-slate-500" />
                </button>
              </div>

              <div
                class="mt-3.5 flex items-center gap-2 rounded-lg border border-emerald-500/25 bg-emerald-500/10 px-3 py-2 text-[11px] font-medium text-emerald-300"
              >
                <ShieldCheck class="size-3.5 shrink-0 text-emerald-400" />
                <span>Every employer undergoes verification checks before publishing.</span>
              </div>
            </div>
          </MovingBorder>
        </div>
      </div>

      <!-- Full-Width MUI Outlined Search & Filter Bar -->
      <form
        class="mui-paper mt-10 rounded-2xl border border-white/12 bg-[#11111d]/95 p-3.5 backdrop-blur-md"
        role="search"
        aria-label="Search opportunities"
        @submit.prevent="handleSearch"
      >
        <div
          class="grid gap-3 md:grid-cols-2 lg:grid-cols-4 xl:grid-cols-[minmax(220px,1.5fr)_172px_145px_165px_auto_auto] xl:items-center"
        >
          <label class="mui-field h-11 min-w-0 gap-2.5 px-3 md:col-span-2 lg:col-span-4 xl:col-span-1">
            <span class="mui-field-label">Role, skill, or keyword</span>
            <Search class="size-4 shrink-0 text-slate-400" />
            <input
              v-model="searchQuery"
              type="search"
              class="w-full min-w-0 bg-transparent text-sm text-white outline-none placeholder:text-slate-500"
              placeholder="e.g. Vue, Java, Intern"
            />
          </label>

          <label class="mui-field h-11 min-w-0 gap-2 px-3">
            <span class="mui-field-label">Location</span>
            <MapPin class="size-4 shrink-0 text-slate-400" />
            <select
              v-model="selectedLocation"
              class="w-full min-w-0 cursor-pointer bg-transparent text-xs font-semibold whitespace-nowrap text-slate-200 outline-none sm:text-sm"
            >
              <option v-for="loc in CAMBODIA_LOCATIONS" :key="loc" :value="loc" class="bg-[#11111d] text-white">
                {{ loc }}
              </option>
            </select>
          </label>

          <label class="mui-field h-11 min-w-0 gap-2 px-3">
            <span class="mui-field-label">Role type</span>
            <Layers class="size-4 shrink-0 text-slate-400" />
            <select
              v-model="selectedType"
              class="w-full min-w-0 cursor-pointer bg-transparent text-xs font-semibold whitespace-nowrap text-slate-200 outline-none sm:text-sm"
            >
              <option v-for="option in typeOptions" :key="option" :value="option" class="bg-[#11111d] text-white">
                {{ option === 'All' ? 'All types' : option }}
              </option>
            </select>
          </label>

          <label class="mui-field h-11 min-w-0 gap-2 px-3">
            <span class="mui-field-label">Experience</span>
            <SlidersHorizontal class="size-4 shrink-0 text-slate-400" />
            <select
              v-model="selectedLevel"
              class="w-full min-w-0 cursor-pointer bg-transparent text-xs font-semibold whitespace-nowrap text-slate-200 outline-none sm:text-sm"
            >
              <option v-for="level in levelOptions" :key="level" :value="level" class="bg-[#11111d] text-white">
                {{ level === 'All' ? 'All levels' : level }}
              </option>
            </select>
          </label>

          <button
            v-ripple
            type="button"
            class="button h-11 w-full !rounded-xl border border-white/15 px-3.5 text-xs font-semibold whitespace-nowrap lg:w-auto"
            :class="onlySaved ? 'button--secondary text-violet-300' : 'button--outline bg-white/5 text-slate-200'"
            :aria-pressed="onlySaved"
            @click="onlySaved = !onlySaved"
          >
            <Bookmark class="size-3.5" :class="{ 'fill-current text-violet-400': onlySaved }" />
            <span>Saved ({{ store.savedCount }})</span>
          </button>

          <button
            v-ripple
            type="submit"
            class="button button--primary h-11 w-full !rounded-xl px-6 shadow-md shadow-[#734bff]/30 lg:w-auto"
          >
            <span>Search</span>
            <ArrowRight class="size-4" />
          </button>
        </div>
      </form>

      <div class="mt-4 flex flex-wrap items-center gap-2 text-xs">
        <span class="font-semibold text-slate-400">Popular filters:</span>
        <button
          v-for="term in POPULAR_SEARCH_TERMS"
          :key="term"
          v-ripple
          type="button"
          class="chip chip--default chip--md cursor-pointer border border-white/12 bg-white/5 text-slate-300 transition hover:border-violet-400/50 hover:bg-violet-500/15 hover:text-violet-200"
          @click="searchByTerm(term)"
        >
          <span class="chip__label">{{ term }}</span>
        </button>
      </div>
    </div>
  </section>
</template>
