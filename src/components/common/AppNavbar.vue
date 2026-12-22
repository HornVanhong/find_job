<script setup lang="ts">
import { onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import {
  ArrowRight,
  Bookmark,
  Briefcase,
  ChevronDown,
  Compass,
  FileText,
  Menu,
  ShieldCheck,
  UserRound,
  X,
} from 'lucide-vue-next'
import { useOpportunityStore } from '@/stores/opportunities'

const route = useRoute()
const store = useOpportunityStore()
const mobileMenuOpen = ref(false)
const workspaceMenuOpen = ref(false)
const workspaceContainerRef = ref<HTMLElement | null>(null)

const navItems = [
  { label: 'Opportunities', to: '/jobs', matchPath: '/jobs' },
  { label: 'Applications', to: '/applications', matchPath: '/applications' },
  { label: 'My CV', to: '/cv', matchPath: '/cv' },
  { label: 'Career Journey', to: '/journey', matchPath: '/journey' },
  { label: 'Employer Trust', to: '/#trust', matchPath: '' },
] as const

function closeMenus(): void {
  mobileMenuOpen.value = false
  workspaceMenuOpen.value = false
}

function handleEscape(event: KeyboardEvent): void {
  if (event.key === 'Escape') {
    closeMenus()
  }
}

function handleOutsideClick(event: MouseEvent): void {
  if (
    workspaceMenuOpen.value &&
    workspaceContainerRef.value &&
    !workspaceContainerRef.value.contains(event.target as Node)
  ) {
    workspaceMenuOpen.value = false
  }
}

watch(
  () => route.fullPath,
  () => {
    closeMenus()
  },
)

onMounted(() => {
  window.addEventListener('keydown', handleEscape)
  window.addEventListener('click', handleOutsideClick)
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleEscape)
  window.removeEventListener('click', handleOutsideClick)
})
</script>

<template>
  <header class="sticky top-0 z-40 border-b border-white/10 bg-[#090912]/85 backdrop-blur-xl">
    <nav
      aria-label="Primary navigation"
      class="mx-auto flex h-16 max-w-7xl items-center justify-between gap-4 px-4 sm:px-6 lg:px-8"
    >
      <div class="flex min-w-0 items-center gap-5 lg:gap-7">
        <RouterLink
          to="/"
          class="group inline-flex shrink-0 items-center gap-2.5 rounded-lg whitespace-nowrap focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-violet-400"
        >
          <span
            class="grid size-8 place-items-center rounded-xl bg-gradient-to-br from-[#734bff] to-indigo-600 text-sm font-bold tracking-tight text-white shadow-md shadow-[#734bff]/30 transition group-hover:brightness-110"
            aria-hidden="true"
          >
            N
          </span>
          <span class="text-base font-bold tracking-tight text-white">
            NextStep<span class="text-violet-400">.</span>
          </span>
          <span class="chip chip--accent chip--soft chip--sm hidden border border-violet-500/30 uppercase xl:inline-flex">
            <span class="chip__label">Cambodia</span>
          </span>
        </RouterLink>

        <div class="hidden items-center gap-1 lg:flex">
          <RouterLink
            v-for="item in navItems"
            :key="item.label"
            :to="item.to"
            class="rounded-xl px-3 py-1.5 text-sm font-medium whitespace-nowrap text-slate-300 transition hover:bg-white/8 hover:text-white focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-violet-400"
            :class="{
              'bg-violet-500/15 font-semibold text-violet-300 hover:bg-violet-500/20 hover:text-violet-200':
                item.matchPath && route.path === item.matchPath,
            }"
          >
            {{ item.label }}
          </RouterLink>
        </div>
      </div>

      <div class="flex shrink-0 items-center gap-2">
        <RouterLink
          v-ripple
          to="/jobs?saved=1"
          class="button button--outline button--sm hidden border-white/15 bg-white/5 text-xs text-slate-200 hover:bg-white/10 sm:inline-flex"
        >
          <Bookmark
            class="size-3.5"
            :class="store.savedCount > 0 ? 'fill-violet-400 text-violet-400' : 'text-slate-400'"
          />
          <span>Saved ({{ store.savedCount }})</span>
        </RouterLink>

        <div ref="workspaceContainerRef" class="relative hidden sm:block">
          <button
            v-ripple
            type="button"
            class="button button--tertiary button--sm border border-white/12 bg-white/6 text-xs text-slate-200 hover:bg-white/12"
            :aria-expanded="workspaceMenuOpen"
            aria-haspopup="menu"
            @click="workspaceMenuOpen = !workspaceMenuOpen"
          >
            <span
              class="grid size-5 place-items-center rounded-full bg-violet-500/25 text-violet-300"
              aria-hidden="true"
            >
              <UserRound class="size-3" />
            </span>
            <span>Guest Preview</span>
            <ChevronDown class="size-3.5 text-slate-400" />
          </button>

          <div
            v-if="workspaceMenuOpen"
            role="menu"
            class="card card--default absolute right-0 mt-2 w-72 border border-white/15 bg-[#121220] p-3.5 shadow-2xl"
          >
            <div class="border-b border-white/10 pb-2.5">
              <div class="flex items-center justify-between gap-2">
                <p class="text-xs font-bold text-white">Candidate Workspace</p>
                <span class="chip chip--accent chip--soft chip--sm">
                  <span class="chip__label">Phase 1 Guest</span>
                </span>
              </div>
              <p class="mt-1 text-[11px] leading-4 text-slate-400">
                Preview mode active. Uploaded CVs and draft applications stay in your local browser.
              </p>
            </div>

            <div class="mt-2 space-y-1">
              <RouterLink
                to="/cv"
                role="menuitem"
                class="flex items-center justify-between rounded-lg px-2.5 py-2 text-xs font-medium text-slate-200 transition hover:bg-white/8 hover:text-violet-300"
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
                  {{ store.savedCv ? 'Uploaded' : 'Upload' }}
                </span>
              </RouterLink>

              <RouterLink
                to="/applications"
                role="menuitem"
                class="flex items-center justify-between rounded-lg px-2.5 py-2 text-xs font-medium text-slate-200 transition hover:bg-white/8 hover:text-violet-300"
                @click="workspaceMenuOpen = false"
              >
                <span class="flex items-center gap-2">
                  <Briefcase class="size-3.5 text-emerald-400" />
                  My Applications
                </span>
                <span class="font-semibold tabular-nums">{{ store.activeApplicationCount }}</span>
              </RouterLink>

              <RouterLink
                to="/jobs?saved=1"
                role="menuitem"
                class="flex items-center justify-between rounded-lg px-2.5 py-2 text-xs font-medium text-slate-200 transition hover:bg-white/8 hover:text-violet-300"
                @click="workspaceMenuOpen = false"
              >
                <span class="flex items-center gap-2">
                  <Bookmark class="size-3.5 text-violet-400" />
                  Saved Shortlist
                </span>
                <span class="font-semibold tabular-nums">{{ store.savedCount }}</span>
              </RouterLink>

              <RouterLink
                to="/journey"
                role="menuitem"
                class="flex items-center gap-2 rounded-lg px-2.5 py-2 text-xs font-medium text-slate-200 transition hover:bg-white/8 hover:text-white"
                @click="workspaceMenuOpen = false"
              >
                <Compass class="size-3.5 text-slate-400" />
                Career Readiness Guide
              </RouterLink>

              <RouterLink
                to="/#trust"
                role="menuitem"
                class="flex items-center gap-2 rounded-lg px-2.5 py-2 text-xs font-medium text-slate-200 transition hover:bg-white/8 hover:text-white"
                @click="workspaceMenuOpen = false"
              >
                <ShieldCheck class="size-3.5 text-emerald-400" />
                Employer Verification Standards
              </RouterLink>
            </div>
          </div>
        </div>

        <RouterLink
          v-if="route.path !== '/jobs'"
          v-ripple
          to="/jobs"
          class="button button--primary button--sm hidden text-xs shadow-md shadow-[#734bff]/30 sm:inline-flex"
        >
          <span>Explore roles</span>
          <ArrowRight class="size-3.5" />
        </RouterLink>

        <button
          type="button"
          class="button button--outline button--icon-only button--sm border-white/15 bg-white/5 text-slate-200 lg:hidden"
          :aria-expanded="mobileMenuOpen"
          aria-controls="mobile-nav-panel"
          aria-label="Toggle navigation menu"
          @click="mobileMenuOpen = !mobileMenuOpen"
        >
          <X v-if="mobileMenuOpen" class="size-5" />
          <Menu v-else class="size-5" />
        </button>
      </div>
    </nav>

    <div
      v-if="mobileMenuOpen"
      id="mobile-nav-panel"
      class="border-t border-white/10 bg-[#0b0b16] px-4 py-4 lg:hidden"
    >
      <div class="flex flex-col gap-1">
        <RouterLink
          v-for="item in navItems"
          :key="item.label"
          :to="item.to"
          class="rounded-xl px-3 py-2.5 text-sm font-medium text-slate-300 transition hover:bg-white/8 hover:text-white"
          @click="closeMenus"
        >
          {{ item.label }}
        </RouterLink>
      </div>

      <div class="mt-4 flex flex-col gap-2 border-t border-white/10 pt-4">
        <div
          class="flex items-center justify-between rounded-xl border border-violet-500/25 bg-violet-500/10 px-3 py-2 text-xs text-slate-200"
        >
          <span class="font-semibold text-white">Guest Explorer Mode</span>
          <span class="font-semibold text-violet-300">Phase 1 Preview</span>
        </div>

        <RouterLink
          to="/cv"
          class="button button--outline button--full-width border-white/15 bg-white/5 text-sm text-slate-200"
          @click="closeMenus"
        >
          <FileText class="size-4 text-violet-400" />
          My CV ({{ store.savedCv ? 'Ready' : 'Upload' }})
        </RouterLink>

        <RouterLink
          to="/applications"
          class="button button--outline button--full-width border-white/15 bg-white/5 text-sm text-slate-200"
          @click="closeMenus"
        >
          <Briefcase class="size-4 text-emerald-400" />
          My applications ({{ store.activeApplicationCount }})
        </RouterLink>

        <RouterLink
          to="/jobs?saved=1"
          class="button button--outline button--full-width border-white/15 bg-white/5 text-sm text-slate-200"
          @click="closeMenus"
        >
          <Bookmark class="size-4 text-violet-400" />
          Saved shortlist ({{ store.savedCount }})
        </RouterLink>

        <RouterLink
          to="/jobs"
          class="button button--primary button--full-width text-sm shadow-md shadow-[#734bff]/25"
          @click="closeMenus"
        >
          Explore roles
          <ArrowRight class="size-4" />
        </RouterLink>
      </div>
    </div>
  </header>
</template>
