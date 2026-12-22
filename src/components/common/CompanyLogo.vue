<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { getCompanyMonogram } from '@/utils/companyImage'

interface Props {
  name: string
  logoUrl?: string | null
  sizeClass?: string
  fallbackClass?: string
}

const props = withDefaults(defineProps<Props>(), {
  logoUrl: null,
  sizeClass: 'size-11 rounded-xl',
  fallbackClass: 'border-violet-400/30 bg-[#734bff] text-white',
})

const imageFailed = ref(false)

watch(
  () => props.logoUrl,
  () => {
    imageFailed.value = false
  },
)

const monogram = computed(() => getCompanyMonogram(props.name))
const showImage = computed(() => Boolean(props.logoUrl) && !imageFailed.value)
</script>

<template>
  <div
    class="relative grid shrink-0 place-items-center overflow-hidden border font-bold tracking-tight"
    :class="[props.sizeClass, showImage ? 'border-white/15 bg-white/95' : props.fallbackClass]"
  >
    <img
      v-if="showImage"
      :src="props.logoUrl!"
      :alt="`${props.name} logo`"
      class="size-full object-cover"
      loading="lazy"
      @error="imageFailed = true"
    />
    <span v-else aria-hidden="true">{{ monogram }}</span>
  </div>
</template>
