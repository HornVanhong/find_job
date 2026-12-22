<script setup lang="ts">
import { computed } from 'vue'
import {
  Bookmark,
  Briefcase,
  Compass,
  FileText,
  Globe,
  GraduationCap,
  Home,
  Send,
  ShieldCheck,
  Sparkles,
  Users,
  X,
} from 'lucide-vue-next'
import { useOpportunityStore } from '@/stores/opportunities'

export type SidebarPreset =
  | 'all'
  | 'featured'
  | 'internships'
  | 'entry-level'
  | 'remote-hybrid'
  | 'saved'

interface Props {
  mobileOpen?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  mobileOpen: false,
})

const emit = defineEmits<{
  (e: 'select-preset', preset: SidebarPreset): void
  (e: 'close-mobile'): void
}>()

const store = useOpportunityStore()

const counts = computed(() => {
  const all = store.opportunities.length
  const featured = store.opportunities.filter((item) => item.featured).length
  const internships = store.opportunities.filter((item) => item.type === 'Internship').length
  const entryLevel = store.opportunities.filter(
    (item) => item.experienceLevel === 'Entry-level',
  ).length
  const remoteOrHybrid = store.opportunities.filter(
    (item) => item.workMode === 'Remote' || item.workMode === 'Hybrid',
  ).length

  return {
    all,
    featured,
    internships,
    entryLevel,
    remoteOrHybrid,
    saved: store.savedCount,
  }
})

const activePreset = computed<SidebarPreset | null>(() => {
  const f = store.filters
  if (f.onlySaved) return 'saved'
  if (f.onlyFeatured) return 'featured'
  if (f.type === 'Internship' && !f.query && f.location === 'All locations') return 'internships'
  if (f.level === 'Entry-level' && f.type === 'All' && !f.query && f.location === 'All locations')
    return 'entry-level'
  if (f.location === 'Hybrid' || f.location === 'Remote') return 'remote-hybrid'
  if (
    !f.query &&
    f.location === 'All locations' &&
    f.type === 'All' &&
    f.level === 'All' &&
    !f.onlySaved &&
    !f.onlyFeatured
  ) {
    return 'all'
  }
  return null
})

function handlePreset(preset: SidebarPreset): void {
  emit('select-preset', preset)
  emit('close-mobile')
}
</script>

<template>
  <aside
    aria-label="Opportunity workspace navigation"
    class="flex h-full w-full flex-col justify-between bg-[#090913] p-4 lg:w-60 lg:border-r lg:border-white/10"
  >
    <div class="space-y-5">
      <div class="flex items-center justify-between px-1.5 pt-0.5">
        <RouterLink
          to="/"
          class="group inline-flex items-center gap-2 rounded-md focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#734bff]"
        >
          <span
            class="grid size-7 place-items-center rounded-lg bg-gradient-to-br from-[#8b5cf6] to-[#6035F5] text-xs font-bold text-white shadow-[0_0_16px_rgba(115,75,255,0.45)] transition group-hover:-translate-y-0.5"
            aria-hidden="true"
          >
            N
          </span>
          <span class="text-sm font-bold tracking-tight text-white">
            NextStep<span class="text-violet-400">.</span>
          </span>
        </RouterLink>

        <button
          type="button"
          class="button button--outline button--icon-only button--sm size-7 border-white/15 bg-white/5 text-slate-200 hover:bg-white/10 lg:hidden"
          aria-label="Close sidebar navigation"
          @click="emit('close-mobile')"
        >
          <X class="size-3.5" />
        </button>
      </div>

      <div>
        <p class="px-2 text-[10px] font-semibold tracking-wider text-slate-500 uppercase">
          Views
        </p>
        <nav class="mt-1.5 space-y-0.5" aria-label="Discovery views">
          <button
            type="button"
            class="flex w-full items-center justify-between rounded-lg px-2 py-1.5 text-[13px] font-medium transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#734bff]"
            :class="
              activePreset === 'all'
                ? 'border border-violet-500/30 bg-violet-500/15 font-semibold text-violet-200'
                : 'text-slate-300 hover:bg-white/5 hover:text-white'
            "
            @click="handlePreset('all')"
          >
            <span class="flex items-center gap-2">
              <Briefcase class="size-3.5 shrink-0" />
              <span>All Opportunities</span>
            </span>
            <span class="text-[11px] font-semibold text-slate-400 tabular-nums">
              {{ counts.all }}
            </span>
          </button>

          <button
            type="button"
            class="flex w-full items-center justify-between rounded-lg px-2 py-1.5 text-[13px] font-medium transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#734bff]"
            :class="
              activePreset === 'featured'
                ? 'border border-violet-500/30 bg-violet-500/15 font-semibold text-violet-200'
                : 'text-slate-300 hover:bg-white/5 hover:text-white'
            "
            @click="handlePreset('featured')"
          >
            <span class="flex items-center gap-2">
              <Sparkles class="size-3.5 shrink-0" />
              <span>Featured</span>
            </span>
            <span class="text-[11px] font-semibold text-slate-400 tabular-nums">
              {{ counts.featured }}
            </span>
          </button>

          <button
            type="button"
            class="flex w-full items-center justify-between rounded-lg px-2 py-1.5 text-[13px] font-medium transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#734bff]"
            :class="
              activePreset === 'internships'
                ? 'border border-violet-500/30 bg-violet-500/15 font-semibold text-violet-200'
                : 'text-slate-300 hover:bg-white/5 hover:text-white'
            "
            @click="handlePreset('internships')"
          >
            <span class="flex items-center gap-2">
              <GraduationCap class="size-3.5 shrink-0" />
              <span>Internships</span>
            </span>
            <span class="text-[11px] font-semibold text-slate-400 tabular-nums">
              {{ counts.internships }}
            </span>
          </button>

          <button
            type="button"
            class="flex w-full items-center justify-between rounded-lg px-2 py-1.5 text-[13px] font-medium transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#734bff]"
            :class="
              activePreset === 'entry-level'
                ? 'border border-violet-500/30 bg-violet-500/15 font-semibold text-violet-200'
                : 'text-slate-300 hover:bg-white/5 hover:text-white'
            "
            @click="handlePreset('entry-level')"
          >
            <span class="flex items-center gap-2">
              <Users class="size-3.5 shrink-0" />
              <span>Entry-level</span>
            </span>
            <span class="text-[11px] font-semibold text-slate-400 tabular-nums">
              {{ counts.entryLevel }}
            </span>
          </button>

          <button
            type="button"
            class="flex w-full items-center justify-between rounded-lg px-2 py-1.5 text-[13px] font-medium transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#734bff]"
            :class="
              activePreset === 'remote-hybrid'
                ? 'border border-violet-500/30 bg-violet-500/15 font-semibold text-violet-200'
                : 'text-slate-300 hover:bg-white/5 hover:text-white'
            "
            @click="handlePreset('remote-hybrid')"
          >
            <span class="flex items-center gap-2">
              <Globe class="size-3.5 shrink-0" />
              <span>Hybrid &amp; Remote</span>
            </span>
            <span class="text-[11px] font-semibold text-slate-400 tabular-nums">
              {{ counts.remoteOrHybrid }}
            </span>
          </button>
        </nav>
      </div>

      <div>
        <p class="px-2 text-[10px] font-semibold tracking-wider text-slate-500 uppercase">
          Workspace
        </p>
        <nav class="mt-1.5 space-y-0.5" aria-label="Workspace shortcuts">
          <button
            type="button"
            class="flex w-full items-center justify-between rounded-lg px-2 py-1.5 text-[13px] font-medium transition focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#734bff]"
            :class="
              activePreset === 'saved'
                ? 'border border-violet-500/30 bg-violet-500/15 font-semibold text-violet-200'
                : 'text-slate-300 hover:bg-white/5 hover:text-white'
            "
            @click="handlePreset('saved')"
          >
            <span class="flex items-center gap-2">
              <Bookmark
                class="size-3.5 shrink-0"
                :class="{ 'fill-current text-violet-400': counts.saved > 0 }"
              />
              <span>Saved Shortlist</span>
            </span>
            <span
              class="chip chip--sm tabular-nums"
              :class="activePreset === 'saved' ? 'chip--accent chip--soft' : 'border border-white/10 bg-white/5 text-slate-300'"
            >
              <span class="chip__label">{{ counts.saved }}</span>
            </span>
          </button>

          <RouterLink
            to="/applications"
            class="flex items-center justify-between rounded-lg px-2 py-1.5 text-[13px] font-medium text-slate-300 transition hover:bg-white/5 hover:text-white"
            @click="emit('close-mobile')"
          >
            <span class="flex items-center gap-2">
              <Send class="size-3.5 shrink-0 text-emerald-400" />
              <span>My Applications</span>
            </span>
            <span class="chip chip--sm border border-white/10 bg-white/5 text-slate-300 tabular-nums">
              <span class="chip__label">{{ store.activeApplicationCount }}</span>
            </span>
          </RouterLink>

          <RouterLink
            to="/cv"
            class="flex items-center justify-between rounded-lg px-2 py-1.5 text-[13px] font-medium text-slate-300 transition hover:bg-white/5 hover:text-white"
            @click="emit('close-mobile')"
          >
            <span class="flex items-center gap-2">
              <FileText class="size-3.5 shrink-0 text-violet-400" />
              <span>My CV</span>
            </span>
            <span
              class="chip chip--sm tabular-nums"
              :class="
                store.savedCv
                  ? 'border border-emerald-500/30 bg-emerald-500/15 text-emerald-300'
                  : 'border border-white/10 bg-white/5 text-slate-400'
              "
            >
              <span class="chip__label">{{ store.savedCv ? 'Ready' : 'Add' }}</span>
            </span>
          </RouterLink>
        </nav>
      </div>

      <div>
        <p class="px-2 text-[10px] font-semibold tracking-wider text-slate-500 uppercase">
          Platform
        </p>
        <nav class="mt-1.5 space-y-0.5" aria-label="Platform links">
          <RouterLink
            to="/"
            class="flex items-center gap-2 rounded-lg px-2 py-1.5 text-[13px] font-medium text-slate-300 transition hover:bg-white/5 hover:text-white"
            @click="emit('close-mobile')"
          >
            <Home class="size-3.5 shrink-0 text-slate-400" />
            <span>Overview</span>
          </RouterLink>
          <RouterLink
            to="/journey"
            class="flex items-center gap-2 rounded-lg px-2 py-1.5 text-[13px] font-medium text-slate-300 transition hover:bg-white/5 hover:text-white"
            @click="emit('close-mobile')"
          >
            <Compass class="size-3.5 shrink-0 text-slate-400" />
            <span>Career Journey</span>
          </RouterLink>
          <RouterLink
            to="/#students"
            class="flex items-center gap-2 rounded-lg px-2 py-1.5 text-[13px] font-medium text-slate-300 transition hover:bg-white/5 hover:text-white"
            @click="emit('close-mobile')"
          >
            <GraduationCap class="size-3.5 shrink-0 text-slate-400" />
            <span>Students</span>
          </RouterLink>
          <RouterLink
            to="/#trust"
            class="flex items-center gap-2 rounded-lg px-2 py-1.5 text-[13px] font-medium text-slate-300 transition hover:bg-white/5 hover:text-white"
            @click="emit('close-mobile')"
          >
            <ShieldCheck class="size-3.5 shrink-0 text-emerald-400" />
            <span>Employer Trust</span>
          </RouterLink>
        </nav>
      </div>
    </div>

    <div class="mt-4 border-t border-white/10 pt-3">
      <div class="card card--default border border-white/10 bg-[#11111d] px-2.5 py-2">
        <div class="flex items-center justify-between gap-2">
          <span class="text-[11px] font-semibold text-white">Guest Explorer</span>
          <span class="chip chip--default chip--soft chip--sm border border-violet-500/30 bg-violet-500/15 text-violet-300">
            <span class="chip__label">Phase 1</span>
          </span>
        </div>
        <p class="mt-1 text-[11px] leading-4 text-slate-400">
          Sample preview data · Accounts in Phase 2
        </p>
      </div>
    </div>

    <span v-if="props.mobileOpen" class="sr-only">Sidebar navigation open</span>
  </aside>
</template>
