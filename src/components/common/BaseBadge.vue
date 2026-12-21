<script setup lang="ts">
import { computed } from 'vue'
import type { BadgeTone } from '@/types/opportunity'

interface Props {
  tone?: BadgeTone
  size?: 'sm' | 'md'
}

const props = withDefaults(defineProps<Props>(), {
  tone: 'neutral',
  size: 'sm',
})

const chipClasses = computed(() => {
  const toneClass = (() => {
    switch (props.tone) {
      case 'indigo':
        return 'chip--accent chip--soft'
      case 'emerald':
        return 'chip--success chip--soft'
      case 'amber':
        return 'chip--warning chip--soft'
      default:
        return 'chip--default chip--soft'
    }
  })()

  const sizeClass = props.size === 'md' ? 'chip--md' : 'chip--sm'
  return ['chip', toneClass, sizeClass]
})
</script>

<template>
  <span class="gap-1 whitespace-nowrap" :class="chipClasses">
    <slot />
  </span>
</template>
