<script setup lang="ts">
import {
  Briefcase,
  Compass,
  GraduationCap,
  MapPin,
  ShieldCheck,
  Sparkles,
} from 'lucide-vue-next'
</script>

<template>
  <footer class="relative overflow-hidden border-t border-white/10 bg-[#07070d]">
    <svg
      class="pointer-events-none absolute right-2 bottom-20 h-44 w-72 text-violet-500/10"
      viewBox="0 0 320 200"
      fill="none"
      aria-hidden="true"
    >
      <path
        d="M80 200V165H104V142L118 115L132 142V156H156V116L172 82L188 116V156H212V138L226 112L240 138V165H268V200H80Z"
        fill="currentColor"
      />
    </svg>

    <div class="relative mx-auto max-w-7xl px-4 py-12 sm:px-6 lg:px-8 lg:py-14">
      <div class="grid gap-10 md:grid-cols-2 lg:grid-cols-[1.45fr_1fr_1fr_1fr]">
        <div>
          <RouterLink to="/" class="inline-flex items-center gap-2.5">
            <span
              class="grid size-8 place-items-center rounded-xl bg-gradient-to-br from-[#734bff] to-indigo-600 text-sm font-bold text-white shadow-md shadow-[#734bff]/25"
              aria-hidden="true"
            >
              N
            </span>
            <span class="text-base font-bold tracking-tight text-white">
              NextStep<span class="text-violet-400">.</span>
            </span>
          </RouterLink>
          <p class="mt-4 max-w-sm text-sm leading-6 text-slate-400">
            A Cambodia-first career discovery and readiness platform helping students, fresh
            graduates, and professionals move from preparation to verified employment.
          </p>
          <div
            class="chip chip--success chip--soft chip--md mt-5 gap-2 border border-emerald-500/25 py-1.5"
          >
            <ShieldCheck class="size-4 shrink-0" />
            <span class="chip__label">Zero-fee candidate policy · Verified employer standards</span>
          </div>
        </div>

        <div>
          <h2 class="text-xs font-semibold tracking-wider text-slate-200 uppercase">Platform</h2>
          <ul class="mt-4 space-y-2.5 text-sm text-slate-400">
            <li>
              <RouterLink
                to="/jobs"
                class="inline-flex items-center gap-2 transition hover:text-violet-300"
              >
                <Briefcase class="size-3.5 text-slate-500" />
                <span>Explore opportunities</span>
              </RouterLink>
            </li>
            <li>
              <RouterLink
                to="/applications"
                class="inline-flex items-center gap-2 transition hover:text-violet-300"
              >
                <Briefcase class="size-3.5 text-slate-500" />
                <span>Job applications</span>
              </RouterLink>
            </li>
            <li>
              <RouterLink
                to="/journey"
                class="inline-flex items-center gap-2 transition hover:text-violet-300"
              >
                <Compass class="size-3.5 text-slate-500" />
                <span>Career journey</span>
              </RouterLink>
            </li>
            <li>
              <RouterLink
                to="/#featured"
                class="inline-flex items-center gap-2 transition hover:text-violet-300"
              >
                <Sparkles class="size-3.5 text-slate-500" />
                <span>Featured sample roles</span>
              </RouterLink>
            </li>
          </ul>
        </div>

        <div>
          <h2 class="text-xs font-semibold tracking-wider text-slate-200 uppercase">
            Candidates
          </h2>
          <ul class="mt-4 space-y-2.5 text-sm text-slate-400">
            <li>
              <RouterLink
                to="/cv"
                class="inline-flex items-center gap-2 transition hover:text-violet-300"
              >
                <Briefcase class="size-3.5 text-slate-500" />
                <span>My CV upload &amp; preview</span>
              </RouterLink>
            </li>
            <li>
              <RouterLink
                to="/#students"
                class="inline-flex items-center gap-2 transition hover:text-violet-300"
              >
                <GraduationCap class="size-3.5 text-slate-500" />
                <span>Students &amp; graduates</span>
              </RouterLink>
            </li>
            <li>
              <RouterLink
                to="/jobs?type=Internship"
                class="inline-flex items-center gap-2 transition hover:text-violet-300"
              >
                <Sparkles class="size-3.5 text-slate-500" />
                <span>Internship discovery</span>
              </RouterLink>
            </li>
            <li>
              <RouterLink
                to="/jobs?level=Entry-level"
                class="inline-flex items-center gap-2 transition hover:text-violet-300"
              >
                <Briefcase class="size-3.5 text-slate-500" />
                <span>Entry-level pathways</span>
              </RouterLink>
            </li>
          </ul>
        </div>

        <div>
          <h2 class="text-xs font-semibold tracking-wider text-slate-200 uppercase">
            Employers &amp; Trust
          </h2>
          <ul class="mt-4 space-y-2.5 text-sm text-slate-400">
            <li>
              <RouterLink
                to="/#trust"
                class="inline-flex items-center gap-2 transition hover:text-violet-300"
              >
                <ShieldCheck class="size-3.5 text-emerald-400" />
                <span>Employer verification</span>
              </RouterLink>
            </li>
            <li>
              <RouterLink
                to="/#trust"
                class="inline-flex items-center gap-2 transition hover:text-violet-300"
              >
                <ShieldCheck class="size-3.5 text-slate-500" />
                <span>Candidate safety standards</span>
              </RouterLink>
            </li>
            <li class="inline-flex items-start gap-2 pt-1 text-xs leading-5 text-slate-500">
              <MapPin class="mt-0.5 size-3.5 shrink-0 text-slate-500" />
              <span>Phnom Penh · Siem Reap · Battambang &amp; Remote</span>
            </li>
          </ul>
        </div>
      </div>

      <div
        class="card card--secondary relative z-10 mt-10 flex-col gap-3 border border-white/10 bg-[#0d0d17]/90 px-4 py-3.5 text-xs text-slate-400 backdrop-blur-sm sm:flex-row sm:items-center sm:justify-between"
      >
        <p>
          Preview release (Phase 1): Displayed companies and listings are illustrative sample data
          and not live job vacancies.
        </p>
        <p class="shrink-0 font-semibold text-slate-200">© 2026 NextStep · Cambodia</p>
      </div>
    </div>
  </footer>
</template>
