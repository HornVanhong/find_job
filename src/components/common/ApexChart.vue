<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import ApexCharts, { type ApexOptions } from 'apexcharts'

interface Props {
  options: ApexOptions
  series: NonNullable<ApexOptions['series']>
}

const props = defineProps<Props>()

const containerRef = ref<HTMLElement | null>(null)
let chart: ApexCharts | null = null

function buildMergedOptions(): ApexOptions {
  return {
    ...props.options,
    series: props.series,
    chart: {
      background: 'transparent',
      toolbar: { show: false },
      fontFamily: 'Inter, ui-sans-serif, system-ui, sans-serif',
      ...props.options.chart,
    },
    theme: {
      mode: 'dark',
      ...props.options.theme,
    },
  }
}

onMounted(async () => {
  if (!containerRef.value) return
  chart = new ApexCharts(containerRef.value, buildMergedOptions())
  await chart.render()
})

watch(
  () => props.options,
  (next) => {
    if (!chart) return
    void chart.updateOptions(
      {
        ...next,
        chart: {
          background: 'transparent',
          toolbar: { show: false },
          fontFamily: 'Inter, ui-sans-serif, system-ui, sans-serif',
          ...next.chart,
        },
        theme: {
          mode: 'dark',
          ...next.theme,
        },
      },
      false,
      true,
    )
  },
  { deep: true },
)

watch(
  () => props.series,
  (next) => {
    if (!chart) return
    void chart.updateSeries(next, true)
  },
  { deep: true },
)

onBeforeUnmount(() => {
  if (chart) {
    chart.destroy()
    chart = null
  }
})
</script>

<template>
  <div ref="containerRef" class="w-full min-w-0"></div>
</template>
