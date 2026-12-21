<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ArrowRight, CheckCircle2, FolderGit2, GraduationCap } from 'lucide-vue-next'
import BaseBadge from '@/components/common/BaseBadge.vue'
import SpotlightCard from '@/components/aceternity/SpotlightCard.vue'
import { STUDENT_PATHWAYS } from '@/data/opportunities'
import type { StudentPathway } from '@/types/opportunity'

const router = useRouter()

function openPathway(pathway: StudentPathway): void {
  const query: Record<string, string> = {}
  if (pathway.filterType !== 'All') {
    query.type = pathway.filterType
  }
  if (pathway.filterLevel !== 'All') {
    query.level = pathway.filterLevel
  }
  router.push({ path: '/jobs', query })
}
</script>

<template>
  <section id="students" class="scroll-mt-20 border-b border-white/10 bg-[#07070d] py-16 lg:py-20">
    <div class="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
      <div class="grid gap-8 lg:grid-cols-[1fr_1.1fr] lg:items-end">
        <div>
          <div class="flex items-center gap-2.5">
            <span class="h-5 w-1 rounded-full bg-[#734bff]" aria-hidden="true"></span>
            <p class="text-[11px] font-bold tracking-[0.16em] text-violet-400 uppercase">
              Students &amp; fresh graduates
            </p>
          </div>
          <h2 class="mt-2.5 text-3xl font-extrabold tracking-[-0.045em] text-white sm:text-4xl">
            Designed for your first career step—not years of prior titles
          </h2>
        </div>
        <p class="text-sm leading-6 text-slate-400 sm:text-base sm:leading-7">
          Many Cambodian graduates hit a wall where entry-level roles ask for years of experience.
          NextStep highlights practical coursework, personal projects, and structured internships.
        </p>
      </div>

      <div class="mt-10 grid gap-5 lg:grid-cols-6">
        <SpotlightCard
          v-for="(pathway, index) in STUDENT_PATHWAYS"
          :key="pathway.id"
          as="article"
          class="card card--default group relative overflow-hidden border border-white/10 bg-[#10101b] p-6 shadow-[0_12px_32px_rgba(0,0,0,0.4)] transition duration-200 hover:-translate-y-1 hover:border-violet-400/40 hover:bg-[#141424]"
          :class="index < 2 ? 'lg:col-span-3' : 'lg:col-span-2'"
        >
          <div>
            <BaseBadge tone="indigo">{{ pathway.audience }}</BaseBadge>
            <h3 class="mt-4 text-lg font-bold tracking-tight text-white">
              {{ pathway.title }}
            </h3>
            <p class="mt-2 text-sm leading-6 text-slate-300">
              {{ pathway.description }}
            </p>
            <ul class="mt-5 space-y-2.5 border-t border-white/10 pt-4">
              <li
                v-for="item in pathway.checklist"
                :key="item"
                class="flex items-start gap-2 text-xs leading-5 text-slate-300"
              >
                <CheckCircle2 class="mt-0.5 size-3.5 shrink-0 text-emerald-400" />
                <span>{{ item }}</span>
              </li>
            </ul>
          </div>

          <button
            type="button"
            class="button button--ghost button--sm mt-6 self-start px-0 text-xs font-semibold text-violet-400 hover:bg-transparent hover:text-violet-300"
            @click="openPathway(pathway)"
          >
            <span>Explore matching sample roles</span>
            <ArrowRight class="size-3.5" />
          </button>
        </SpotlightCard>

        <SpotlightCard
          as="article"
          class="card card--default border border-white/10 bg-[#10101b] p-6 lg:col-span-4 lg:p-7"
        >
          <div class="flex flex-col justify-between gap-6">
            <div class="flex items-start gap-4">
              <div
                class="grid size-11 shrink-0 place-items-center rounded-xl border border-violet-500/30 bg-violet-500/15 text-violet-300"
              >
                <GraduationCap class="size-5" />
              </div>
              <div>
                <h3 class="text-base font-bold text-white">
                  Proof of readiness without formal work history
                </h3>
                <p class="mt-1.5 text-sm leading-6 text-slate-300">
                  Each sample internship and graduate role states concrete evidence employers look
                  for—like a university capstone, a Figma prototype, or a Git repository—so students
                  know exactly how to prepare.
                </p>
              </div>
            </div>

            <div class="rounded-xl border border-white/10 bg-[#0a0a13] p-4">
              <div class="flex items-center gap-2 text-xs font-semibold text-white">
                <FolderGit2 class="size-4 text-violet-400" />
                <span>Example evidence accepted in graduate roles</span>
              </div>
              <div class="mt-3 flex flex-wrap gap-2">
                <span class="chip chip--default chip--md border border-white/10 bg-white/5 text-slate-200">
                  <span class="chip__label">Capstone project</span>
                </span>
                <span class="chip chip--default chip--md border border-white/10 bg-white/5 text-slate-200">
                  <span class="chip__label">GitHub / Code sample</span>
                </span>
                <span class="chip chip--default chip--md border border-white/10 bg-white/5 text-slate-200">
                  <span class="chip__label">Figma case study</span>
                </span>
                <span class="chip chip--default chip--md border border-white/10 bg-white/5 text-slate-200">
                  <span class="chip__label">Spreadsheet modeling task</span>
                </span>
              </div>
            </div>
          </div>
        </SpotlightCard>
      </div>
    </div>
  </section>
</template>
