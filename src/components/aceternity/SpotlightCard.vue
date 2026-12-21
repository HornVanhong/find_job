<script setup lang="ts">
import { computed, ref } from 'vue'

interface Props {
  as?: string
  spotlightColor?: string
}

const props = withDefaults(defineProps<Props>(), {
  as: 'div',
  spotlightColor: 'rgba(139, 92, 246, 0.16)',
})

const mouseX = ref(0)
const mouseY = ref(0)
const isHovered = ref(false)

function handleMouseMove(event: MouseEvent): void {
  const target = event.currentTarget as HTMLElement | null
  if (!target) return
  const rect = target.getBoundingClientRect()
  mouseX.value = event.clientX - rect.left
  mouseY.value = event.clientY - rect.top
}

const spotlightStyle = computed(() => ({
  background: `radial-gradient(380px circle at ${mouseX.value}px ${mouseY.value}px, ${props.spotlightColor}, transparent 75%)`,
}))
</script>

<template>
  <component
    :is="props.as"
    class="group/spotlight relative overflow-hidden"
    @mouseenter="isHovered = true"
    @mouseleave="isHovered = false"
    @mousemove="handleMouseMove"
  >
    <div
      class="pointer-events-none absolute inset-0 z-0 transition-opacity duration-300"
      :class="isHovered ? 'opacity-100' : 'opacity-0'"
      :style="spotlightStyle"
      aria-hidden="true"
    ></div>

    <div class="relative z-10 flex h-full flex-col justify-between">
      <slot />
    </div>
  </component>
</template>
