<script setup lang="ts">
import { computed } from 'vue'
import { Bookmark, MapPin, ShieldCheck } from 'lucide-vue-next'
import type { Opportunity } from '@/types/opportunity'

interface Props {
  opportunity: Opportunity
  selected?: boolean
  saved?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  selected: false,
  saved: false,
})

const emit = defineEmits<{
  (e: 'select', id: string): void
  (e: 'toggle-save', id: string): void
}>()

const monogram = computed(() =>
  props.opportunity.companyName
    .split(' ')
    .filter(Boolean)
    .map((word) => word[0])
    .slice(0, 2)
    .join('')
    .toUpperCase(),
)
</script>

<template>
  <article
    class="card card--default group relative border p-0 transition-colors duration-150"
    :class="
      props.selected
        ? 'border-[#734bff]/70 bg-[#151228] ring-1 ring-[#734bff]/35'
        : 'border-white/10 bg-[#10101b] hover:border-white/20 hover:bg-[#131322]'
    "
  >
    <span
      v-if="props.selected"
      class="absolute top-3 bottom-3 left-0 w-0.5 rounded-r bg-[#734bff]"
      aria-hidden="true"
    ></span>

    <div class="flex items-start gap-3 p-4">
      <div class="avatar avatar--sm avatar--soft shrink-0" aria-hidden="true">
        <span
          class="avatar__fallback border font-bold"
          :class="
            props.selected
              ? 'border-violet-500/40 bg-violet-500/20 text-violet-200'
              : 'border-white/10 bg-white/5 text-slate-200'
          "
        >
          {{ monogram }}
        </span>
      </div>

      <div class="min-w-0 flex-1">
        <div class="flex items-start justify-between gap-2">
          <button
            type="button"
            class="min-w-0 flex-1 text-left focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#734bff]"
            @click="emit('select', props.opportunity.id)"
          >
            <div class="flex flex-wrap items-center gap-1.5 text-xs text-slate-400">
              <span class="truncate font-medium text-slate-300">
                {{ props.opportunity.companyName }}
              </span>
              <span
                v-if="props.opportunity.companyVerified"
                class="inline-flex items-center gap-0.5 text-[11px] font-medium text-emerald-400"
              >
                <ShieldCheck class="size-3 text-emerald-400" />
                Verified
              </span>
              <span class="text-slate-600">·</span>
              <span class="text-[11px] font-medium text-amber-300">Sample</span>
            </div>

            <h3
              class="mt-1 truncate text-sm font-semibold tracking-tight"
              :class="props.selected ? 'text-violet-200' : 'text-white group-hover:text-violet-300'"
            >
              {{ props.opportunity.title }}
            </h3>
          </button>

          <button
            type="button"
            class="button button--icon-only button--sm size-7 shrink-0"
            :class="
              props.saved
                ? 'button--secondary border-[#734bff]/40 bg-[#734bff]/20 text-violet-300'
                : 'button--ghost text-slate-400 hover:bg-white/10 hover:text-white'
            "
            :aria-pressed="props.saved"
            :aria-label="props.saved ? 'Remove from saved opportunities' : 'Save opportunity'"
            @click.stop="emit('toggle-save', props.opportunity.id)"
          >
            <Bookmark class="size-3.5" :class="{ 'fill-current': props.saved }" />
          </button>
        </div>

        <div class="mt-2 flex flex-wrap items-center gap-1.5">
          <span
            class="chip chip--sm chip--soft"
            :class="
              props.opportunity.type === 'Internship'
                ? 'border border-violet-500/30 bg-violet-500/15 text-violet-300'
                : 'border border-white/10 bg-white/5 text-slate-300'
            "
          >
            <span class="chip__label">{{ props.opportunity.type }}</span>
          </span>
          <span class="chip chip--sm border border-white/10 bg-white/5 text-slate-300">
            <span class="chip__label">{{ props.opportunity.experienceLevel }}</span>
          </span>
          <span
            v-for="skill in props.opportunity.requiredSkills.slice(0, 2)"
            :key="skill"
            class="chip chip--sm border border-white/10 bg-white/5 text-slate-300"
          >
            <span class="chip__label">{{ skill }}</span>
          </span>
        </div>

        <div class="mt-2.5 flex flex-wrap items-center justify-between gap-2 text-xs">
          <span class="inline-flex items-center gap-1 text-slate-400">
            <MapPin class="size-3 text-slate-500" />
            <span>{{ props.opportunity.location }} · {{ props.opportunity.workMode }}</span>
          </span>
          <span class="font-semibold text-emerald-300 tabular-nums">
            {{ props.opportunity.salaryRange }}
          </span>
        </div>
      </div>
    </div>
  </article>
</template>
