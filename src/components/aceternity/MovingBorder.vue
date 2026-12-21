<script setup lang="ts">
interface Props {
  radiusClass?: string
}

const props = withDefaults(defineProps<Props>(), {
  radiusClass: 'rounded-[1.65rem]',
})
</script>

<template>
  <div class="relative overflow-hidden p-[1.5px]" :class="props.radiusClass">
    <!-- Rotating Aceternity moving-border beam -->
    <div
      class="animate-aceternity-border pointer-events-none absolute -inset-[100%] opacity-75"
      style="
        background: conic-gradient(
          from 0deg at 50% 50%,
          transparent 0deg,
          transparent 265deg,
          rgba(96, 53, 245, 0.75) 315deg,
          rgba(167, 139, 250, 0.9) 340deg,
          transparent 360deg
        );
      "
      aria-hidden="true"
    ></div>

    <div class="relative h-full w-full" :class="props.radiusClass">
      <slot />
    </div>
  </div>
</template>
