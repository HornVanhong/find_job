<script setup lang="ts">
import { computed, onUnmounted, ref, watch } from 'vue'
import { Download, ExternalLink, Eye, FileText, Info } from 'lucide-vue-next'
import BaseBadge from '@/components/common/BaseBadge.vue'
import type { SavedCvDocument } from '@/types/opportunity'
import { formatFileSize } from '@/utils/applicationValidation'
import { dataUrlToBlobUrl, isPdfDocument } from '@/utils/cvDocument'

interface Props {
  document: SavedCvDocument | null
  sessionUrl?: string
  compact?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  sessionUrl: undefined,
  compact: false,
})

const generatedObjectUrl = ref<string | null>(null)

function cleanupGeneratedUrl(): void {
  if (generatedObjectUrl.value && typeof URL !== 'undefined') {
    URL.revokeObjectURL(generatedObjectUrl.value)
    generatedObjectUrl.value = null
  }
}

watch(
  () => [props.document?.id, props.document?.dataUrl, props.sessionUrl] as const,
  ([, dataUrl, sessionUrl]) => {
    cleanupGeneratedUrl()
    if (!sessionUrl && dataUrl) {
      generatedObjectUrl.value = dataUrlToBlobUrl(dataUrl)
    }
  },
  { immediate: true },
)

onUnmounted(() => {
  cleanupGeneratedUrl()
})

const resolvedUrl = computed(
  () => props.sessionUrl ?? generatedObjectUrl.value ?? props.document?.contentUrl ?? null,
)
const canRenderPdfIframe = computed(
  () => Boolean(props.document && isPdfDocument(props.document) && resolvedUrl.value),
)
</script>

<template>
  <div
    v-if="props.document"
    class="overflow-hidden rounded-2xl border border-white/12 bg-[#0d0d17]"
  >
    <!-- Viewer Toolbar -->
    <div
      class="flex flex-wrap items-center justify-between gap-3 border-b border-white/10 bg-[#121222] px-4 py-3"
    >
      <div class="flex min-w-0 items-center gap-2.5">
        <span
          class="grid size-8 shrink-0 place-items-center rounded-lg border border-violet-500/30 bg-violet-500/15 text-violet-300"
        >
          <Eye class="size-4" />
        </span>
        <div class="min-w-0">
          <div class="flex flex-wrap items-center gap-2">
            <p class="truncate text-xs font-bold text-white">
              {{ props.document.originalName }}
            </p>
            <BaseBadge v-if="props.document.isSample" tone="amber">Sample PDF</BaseBadge>
          </div>
          <p class="text-[11px] text-slate-400">
            {{ formatFileSize(props.document.sizeBytes) }} ·
            {{ isPdfDocument(props.document) ? 'PDF Document' : 'Word Document' }}
          </p>
        </div>
      </div>

      <div v-if="resolvedUrl" class="flex shrink-0 items-center gap-2">
        <a
          :href="resolvedUrl"
          target="_blank"
          rel="noopener noreferrer"
          class="button button--outline button--sm border-white/15 bg-white/5 text-xs text-slate-200 hover:bg-white/10"
        >
          <ExternalLink class="size-3.5" />
          <span>Open</span>
        </a>
        <a
          :href="resolvedUrl"
          :download="props.document.originalName"
          class="button button--outline button--sm border-white/15 bg-white/5 text-xs text-slate-200 hover:bg-white/10"
        >
          <Download class="size-3.5" />
          <span>Download</span>
        </a>
      </div>
    </div>

    <!-- Embedded PDF Frame -->
    <div v-if="canRenderPdfIframe && resolvedUrl" class="bg-[#090912]">
      <iframe
        :src="`${resolvedUrl}#toolbar=1&navpanes=0`"
        :title="`CV Preview: ${props.document.originalName}`"
        class="block w-full border-0 bg-white"
        :class="props.compact ? 'h-80' : 'h-[520px] sm:h-[600px]'"
      ></iframe>
    </div>

    <!-- Non-PDF or Metadata-only Fallback -->
    <div v-else class="space-y-4 p-6 text-center">
      <div
        class="mx-auto grid size-12 place-items-center rounded-2xl border border-violet-500/30 bg-violet-500/15 text-violet-300"
      >
        <FileText class="size-6" />
      </div>
      <div>
        <p class="text-sm font-bold text-white">{{ props.document.originalName }}</p>
        <p class="mx-auto mt-1.5 max-w-md text-xs leading-5 text-slate-400">
          <template v-if="!isPdfDocument(props.document)">
            Word files (<code>.doc</code> / <code>.docx</code>) are validated and ready to attach,
            but browsers only render inline previews for PDF files. Download to inspect locally or
            upload a PDF version for visual preview.
          </template>
          <template v-else>
            This large PDF (&gt;2.5 MB) exceeded browser reload storage, so metadata is kept.
            Re-select the file above to inspect its visual pages in this tab.
          </template>
        </p>
      </div>
      <div
        class="mx-auto inline-flex items-center gap-2 rounded-xl border border-white/10 bg-white/[0.03] px-3.5 py-2 text-[11px] text-slate-300"
      >
        <Info class="size-3.5 text-violet-400" />
        <span>Ready to attach to NextStep applications</span>
      </div>
    </div>
  </div>
</template>
