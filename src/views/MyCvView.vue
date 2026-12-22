<script setup lang="ts">
import { computed, ref } from 'vue'
import {
  ArrowLeft,
  ArrowRight,
  Briefcase,
  CheckCircle2,
  FileText,
  Info,
  ShieldCheck,
  Sparkles,
  Trash2,
  Upload,
  X,
} from 'lucide-vue-next'
import BackgroundBeams from '@/components/aceternity/BackgroundBeams.vue'
import AppFooter from '@/components/common/AppFooter.vue'
import AppNavbar from '@/components/common/AppNavbar.vue'
import BaseBadge from '@/components/common/BaseBadge.vue'
import CvDocumentPreview from '@/components/common/CvDocumentPreview.vue'
import { useAuthStore } from '@/stores/auth'
import { useOpportunityStore } from '@/stores/opportunities'
import { formatFileSize, isValidCvDocument } from '@/utils/applicationValidation'
import {
  buildSampleCvPdfBytes,
  createSamplePdfDataUrl,
  isPdfDocument,
} from '@/utils/cvDocument'

const authStore = useAuthStore()
const store = useOpportunityStore()

const isDragging = ref(false)
const uploadError = ref('')
const isProcessing = ref(false)
const fileInputRef = ref<HTMLInputElement | null>(null)
const uploadedPopupDoc = ref<{
  originalName: string
  sizeBytes: number
  isSample?: boolean
} | null>(null)

const savedSessionUrl = computed(() =>
  store.savedCv ? store.getSavedCvSessionUrl(store.savedCv.id) : undefined,
)

function formattedUploadDate(iso: string): string {
  try {
    return new Intl.DateTimeFormat('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    }).format(new Date(iso))
  } catch {
    return iso
  }
}

async function processSelectedFile(file: File | undefined): Promise<void> {
  if (!file) return
  uploadError.value = ''

  const meta = {
    originalName: file.name,
    mimeType: file.type || 'application/octet-stream',
    sizeBytes: file.size,
  }

  if (!isValidCvDocument(meta)) {
    uploadError.value = 'Unsupported or oversized file. Please upload a PDF, DOC, or DOCX (max 5 MB).'
    return
  }

  isProcessing.value = true
  try {
    const saved = await store.uploadCvFile(file, true)
    uploadedPopupDoc.value = {
      originalName: saved.originalName,
      sizeBytes: saved.sizeBytes,
      isSample: saved.isSample,
    }
  } catch (err) {
    uploadError.value = err instanceof Error ? err.message : 'Unable to upload CV file.'
  } finally {
    isProcessing.value = false
    if (fileInputRef.value) {
      fileInputRef.value.value = ''
    }
  }
}

function handleFileInputChange(event: Event): void {
  const input = event.target as HTMLInputElement
  void processSelectedFile(input.files?.[0])
}

function handleDrop(event: DragEvent): void {
  isDragging.value = false
  void processSelectedFile(event.dataTransfer?.files?.[0])
}

async function loadSampleCvTemplate(): Promise<void> {
  uploadError.value = ''
  if (authStore.isCandidate) {
    isProcessing.value = true
    try {
      const pdfBytes = buildSampleCvPdfBytes()
      const file = new File([pdfBytes.slice().buffer], 'nextstep-sample-cv-template.pdf', {
        type: 'application/pdf',
      })
      const saved = await store.uploadCvFile(file, true)
      uploadedPopupDoc.value = {
        originalName: saved.originalName,
        sizeBytes: saved.sizeBytes,
        isSample: true,
      }
    } catch (err) {
      uploadError.value = err instanceof Error ? err.message : 'Unable to upload sample CV.'
    } finally {
      isProcessing.value = false
    }
    return
  }

  const dataUrl = createSamplePdfDataUrl()
  const approxBytes = Math.round((dataUrl.length * 3) / 4)
  const saved = store.setSavedCv({
    originalName: 'nextstep-sample-cv-template.pdf',
    mimeType: 'application/pdf',
    sizeBytes: approxBytes,
    dataUrl,
    isSample: true,
  })
  uploadedPopupDoc.value = {
    originalName: saved.originalName,
    sizeBytes: saved.sizeBytes,
    isSample: true,
  }
}
</script>

<template>
  <div class="flex min-h-screen flex-col bg-[#07070d] text-slate-100">
    <AppNavbar />

    <main class="flex-1">
      <!-- Header -->
      <section class="bg-hero-lavender relative overflow-hidden border-b border-white/10 py-12 sm:py-16">
        <BackgroundBeams />
        <div class="relative mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <RouterLink
            to="/jobs"
            class="inline-flex items-center gap-1.5 text-xs font-semibold text-violet-400 transition hover:text-violet-300"
          >
            <ArrowLeft class="size-3.5" />
            <span>Back to opportunities</span>
          </RouterLink>

          <div class="mt-4 flex flex-col gap-6 lg:flex-row lg:items-end lg:justify-between">
            <div class="max-w-2xl">
              <div
                class="inline-flex items-center gap-2 rounded-full border border-violet-500/30 bg-[#121222]/90 px-3 py-1 text-xs font-semibold text-violet-300"
              >
                <FileText class="size-3.5" />
                <span>My CV Workspace</span>
              </div>
              <h1 class="mt-4 text-4xl font-extrabold tracking-[-0.05em] text-white sm:text-5xl">
                Upload &amp; preview your CV
              </h1>
              <p class="mt-2.5 text-sm leading-6 text-slate-300 sm:text-base">
                Keep one primary CV ready in your browser workspace, inspect PDF pages before
                applying, and attach it in one click across any NextStep role.
              </p>
            </div>

            <div class="flex flex-wrap items-center gap-3">
              <RouterLink
                to="/applications"
                class="button button--outline button--sm border-white/15 bg-[#121220] text-slate-200 hover:bg-white/10"
              >
                <Briefcase class="size-3.5 text-violet-400" />
                <span>My Applications ({{ store.activeApplicationCount }})</span>
              </RouterLink>
              <RouterLink
                to="/jobs"
                class="button button--primary button--sm shadow-[0_6px_20px_rgba(115,75,255,0.4)]"
              >
                <span>Browse &amp; Apply</span>
                <ArrowRight class="size-3.5" />
              </RouterLink>
            </div>
          </div>
        </div>
      </section>

      <!-- Main Workspace Grid -->
      <section class="bg-[#080810] py-10 sm:py-14">
        <div class="mx-auto max-w-7xl space-y-6 px-4 sm:px-6 lg:px-8">
          <div class="alert alert--accent border border-violet-500/25 bg-violet-500/10 py-3">
            <span class="alert__indicator text-violet-300">
              <Info class="size-4" />
            </span>
            <p class="alert__description text-xs leading-5 text-slate-200">
              <strong class="text-white">Private Local Preview:</strong> Uploaded CV files are
              processed and previewed strictly inside your browser session and are never sent to any
              external server in Phase 1.
            </p>
          </div>

          <div class="grid gap-6 lg:grid-cols-[0.95fr_1.35fr] lg:items-start">
            <!-- Left Panel: Upload & Controls -->
            <div class="space-y-5">
              <div class="card card--default border border-white/12 bg-[#10101b] p-6">
                <div class="flex items-center justify-between gap-2">
                  <h2 class="text-base font-bold text-white">
                    {{ store.savedCv ? 'Replace or manage CV' : 'Upload CV document' }}
                  </h2>
                  <BaseBadge v-if="store.savedCv" tone="emerald">
                    <CheckCircle2 class="size-3" />
                    Ready to apply
                  </BaseBadge>
                </div>
                <p class="mt-1 text-xs leading-5 text-slate-400">
                  Accepted formats: PDF, DOC, DOCX up to 5 MB. PDF files render an interactive live
                  preview on the right.
                </p>

                <div
                  v-if="uploadError"
                  role="alert"
                  class="mt-4 rounded-xl border border-rose-500/30 bg-rose-500/10 px-3.5 py-2.5 text-xs text-rose-200"
                >
                  {{ uploadError }}
                </div>

                <!-- Dropzone -->
                <div
                  class="mt-4 rounded-2xl border border-dashed p-6 text-center transition"
                  :class="
                    isDragging
                      ? 'border-violet-400 bg-violet-500/15'
                      : 'border-white/15 bg-[#0a0a13] hover:border-violet-400/50'
                  "
                  @dragover.prevent="isDragging = true"
                  @dragleave.prevent="isDragging = false"
                  @drop.prevent="handleDrop"
                >
                  <input
                    id="my-cv-upload-input"
                    ref="fileInputRef"
                    type="file"
                    accept=".pdf,.doc,.docx,application/pdf,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                    class="sr-only"
                    @change="handleFileInputChange"
                  />
                  <label
                    for="my-cv-upload-input"
                    class="flex cursor-pointer flex-col items-center gap-2.5"
                  >
                    <span
                      class="grid size-12 place-items-center rounded-2xl border border-violet-500/30 bg-violet-500/15 text-violet-300"
                    >
                      <Upload class="size-5" />
                    </span>
                    <span class="text-sm font-semibold text-white">
                      {{ isProcessing ? 'Reading CV preview...' : 'Choose CV file or drag & drop' }}
                    </span>
                    <span class="text-xs text-slate-400">
                      PDF (recommended for live visual preview), DOC, or DOCX · Max 5 MB
                    </span>
                  </label>
                </div>

                <div class="mt-4 flex flex-wrap items-center justify-between gap-2.5">
                  <button
                    v-ripple
                    type="button"
                    class="button button--outline button--sm border-white/15 bg-white/5 text-xs text-slate-200 hover:bg-white/10"
                    @click="loadSampleCvTemplate"
                  >
                    <Sparkles class="size-3.5 text-violet-400" />
                    <span>Load sample PDF template</span>
                  </button>

                  <button
                    v-if="store.savedCv"
                    type="button"
                    class="button button--outline button--sm border-white/15 bg-white/5 text-xs text-rose-300 hover:border-rose-500/40"
                    @click="store.clearSavedCv()"
                  >
                    <Trash2 class="size-3.5" />
                    <span>Remove CV</span>
                  </button>
                </div>
              </div>

              <!-- Current CV Details Card -->
              <div
                v-if="store.savedCv"
                class="card card--default border border-white/12 bg-[#10101b] p-5"
              >
                <p class="text-xs font-semibold tracking-wider text-slate-400 uppercase">
                  Active CV details
                </p>
                <dl class="mt-3 space-y-2.5 text-xs">
                  <div class="flex items-center justify-between gap-3">
                    <dt class="text-slate-400">File name</dt>
                    <dd class="truncate font-semibold text-white">
                      {{ store.savedCv.originalName }}
                    </dd>
                  </div>
                  <div class="flex items-center justify-between gap-3">
                    <dt class="text-slate-400">Format &amp; size</dt>
                    <dd class="font-semibold text-slate-200 tabular-nums">
                      {{ isPdfDocument(store.savedCv) ? 'PDF' : 'Word' }} ·
                      {{ formatFileSize(store.savedCv.sizeBytes) }}
                    </dd>
                  </div>
                  <div class="flex items-center justify-between gap-3">
                    <dt class="text-slate-400">Updated</dt>
                    <dd class="text-slate-300">{{ formattedUploadDate(store.savedCv.uploadedAt) }}</dd>
                  </div>
                </dl>

                <div class="mt-4 flex items-center gap-2 border-t border-white/10 pt-3.5 text-xs text-emerald-300">
                  <ShieldCheck class="size-4 shrink-0" />
                  <span>Available for 1-click attachment in Apply Now forms</span>
                </div>
              </div>
            </div>

            <!-- Right Panel: Live Document Preview -->
            <div>
              <CvDocumentPreview
                v-if="store.savedCv"
                :document="store.savedCv"
                :session-url="savedSessionUrl"
              />

              <div
                v-else
                class="flex min-h-[420px] flex-col items-center justify-center rounded-2xl border border-dashed border-white/15 bg-[#10101b] p-8 text-center"
              >
                <div
                  class="grid size-14 place-items-center rounded-2xl border border-violet-500/30 bg-violet-500/15 text-violet-300"
                >
                  <FileText class="size-7" />
                </div>
                <h2 class="mt-4 text-lg font-bold text-white">No CV uploaded yet</h2>
                <p class="mx-auto mt-2 max-w-md text-xs leading-5 text-slate-400">
                  Upload your own PDF/DOCX CV on the left, or load our sample PDF template to test
                  the interactive preview pane and 1-click job application attachment.
                </p>
                <button
                  v-ripple
                  type="button"
                  class="button button--primary button--sm mt-5 shadow-md shadow-[#734bff]/30"
                  @click="loadSampleCvTemplate"
                >
                  <Sparkles class="size-3.5" />
                  <span>Load sample PDF for preview</span>
                </button>
              </div>
            </div>
          </div>
        </div>
      </section>
    </main>

    <AppFooter />

    <!-- CV Upload Success Pop-up Modal -->
    <Teleport to="body">
      <div
        v-if="uploadedPopupDoc"
        class="modal__backdrop modal__backdrop--blur p-4 sm:p-6"
        role="dialog"
        aria-modal="true"
        aria-labelledby="cv-upload-popup-title"
        @click.self="uploadedPopupDoc = null"
      >
        <div
          class="modal__dialog relative w-full max-w-md rounded-2xl border border-emerald-500/35 bg-[#11111d] p-6 text-center shadow-[0_24px_80px_rgba(0,0,0,0.85)]"
        >
          <button
            type="button"
            class="button button--outline button--icon-only button--sm absolute top-4 right-4 border-white/15 bg-white/5 text-slate-300 hover:bg-white/10"
            aria-label="Close confirmation pop-up"
            @click="uploadedPopupDoc = null"
          >
            <X class="size-4" />
          </button>

          <div
            class="mx-auto grid size-14 place-items-center rounded-2xl border border-emerald-400/40 bg-emerald-500/20 text-emerald-300 shadow-md shadow-emerald-500/20"
          >
            <CheckCircle2 class="size-7" />
          </div>

          <h2 id="cv-upload-popup-title" class="mt-4 text-lg font-extrabold text-white">
            CV Submitted Successfully!
          </h2>
          <p class="mt-1.5 text-xs leading-5 text-slate-300">
            {{
              authStore.isCandidate
                ? 'Your CV has been securely uploaded to your NextStep profile and is ready for 1-click job applications.'
                : 'Your CV is saved in your workspace preview and ready to attach when applying.'
            }}
          </p>

          <div class="mt-4 rounded-xl border border-white/10 bg-[#0a0a13] p-3.5 text-left text-xs">
            <div class="flex items-center justify-between gap-2">
              <span class="text-slate-400">File name</span>
              <span class="truncate font-semibold text-violet-300">{{ uploadedPopupDoc.originalName }}</span>
            </div>
            <div class="mt-2 flex items-center justify-between gap-2">
              <span class="text-slate-400">Size</span>
              <span class="font-semibold text-white tabular-nums">{{ formatFileSize(uploadedPopupDoc.sizeBytes) }}</span>
            </div>
          </div>

          <div class="mt-5 flex flex-wrap items-center justify-center gap-2.5">
            <RouterLink
              to="/jobs"
              class="button button--primary button--sm shadow-md shadow-[#734bff]/35"
              @click="uploadedPopupDoc = null"
            >
              <span>Browse Jobs &amp; Apply</span>
              <ArrowRight class="size-3.5" />
            </RouterLink>
            <button
              type="button"
              class="button button--outline button--sm border-white/15 bg-white/5 text-slate-200 hover:bg-white/10"
              @click="uploadedPopupDoc = null"
            >
              View CV Preview
            </button>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>
