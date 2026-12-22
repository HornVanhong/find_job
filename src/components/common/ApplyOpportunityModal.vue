<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import {
  ArrowLeft,
  ArrowRight,
  Briefcase,
  Check,
  CheckCircle2,
  Eye,
  FileText,
  Info,
  Link2,
  MapPin,
  MessageCircle,
  Send,
  ShieldCheck,
  Sparkles,
  Trash2,
  Upload,
  X,
} from 'lucide-vue-next'
import { ApiClientError } from '@/api/client'
import BaseBadge from '@/components/common/BaseBadge.vue'
import CvDocumentPreview from '@/components/common/CvDocumentPreview.vue'
import { CAMBODIA_LOCATIONS } from '@/data/opportunities'
import { useAuthStore } from '@/stores/auth'
import { useOpportunityStore } from '@/stores/opportunities'
import type {
  ApplicationDocumentMeta,
  JobApplication,
  SavedCvDocument,
} from '@/types/opportunity'
import {
  MAX_COVER_LETTER_LENGTH,
  formatFileSize,
  isValidCvDocument,
  validateApplicationForm,
} from '@/utils/applicationValidation'
import {
  MAX_PERSISTED_CV_DATA_URL_BYTES,
  buildSavedCvRecord,
  createSamplePdfDataUrl,
  readFileAsDataUrl,
} from '@/utils/cvDocument'

const router = useRouter()
const authStore = useAuthStore()
const store = useOpportunityStore()

const opportunity = computed(() => store.applyTargetOpportunity)
const company = computed(() => store.applyTargetCompany)
const existingActiveApp = computed(() =>
  opportunity.value ? store.getActiveApplication(opportunity.value.id) : null,
)

const locationOptions = computed<string[]>(() => [
  ...CAMBODIA_LOCATIONS.filter(
    (loc) => loc !== 'All locations' && loc !== 'Remote' && loc !== 'Hybrid',
  ),
  'Kampot',
  'Kandal',
  'Sihanoukville',
  'Other / Outside listed cities',
])

const isPreviewMode = computed(() => !authStore.isCandidate)
const bodyScrollRef = ref<HTMLElement | null>(null)
const fullName = ref('')
const email = ref('')
const phone = ref('')
const location = ref('Phnom Penh')
const portfolioUrl = ref('')
const coverLetter = ref('')
const cvDocument = ref<ApplicationDocumentMeta | null>(null)
const attachedFile = ref<File | null>(null)
const cvPreviewDoc = ref<SavedCvDocument | null>(null)
const cvSessionPreviewUrl = ref<string | undefined>(undefined)
const showInlineCvPreview = ref(false)
const saveUploadedToMyCv = ref(true)
const confirmedChecklistItems = ref<string[]>([])
const fieldErrors = ref<Record<string, string>>({})
const submitError = ref('')
const isSubmitting = ref(false)
const isDraggingFile = ref(false)
const submittedRecord = ref<JobApplication | null>(null)
const fileInputRef = ref<HTMLInputElement | null>(null)

function clearLocalSessionUrl(): void {
  if (
    cvSessionPreviewUrl.value &&
    cvSessionPreviewUrl.value !==
      (store.savedCv ? store.getSavedCvSessionUrl(store.savedCv.id) : undefined) &&
    typeof URL !== 'undefined'
  ) {
    URL.revokeObjectURL(cvSessionPreviewUrl.value)
  }
  cvSessionPreviewUrl.value = undefined
}

function attachFromSavedCv(): void {
  if (!store.savedCv) return
  clearLocalSessionUrl()
  attachedFile.value = null
  cvDocument.value = {
    id: store.savedCv.id,
    originalName: store.savedCv.originalName,
    mimeType: store.savedCv.mimeType,
    sizeBytes: store.savedCv.sizeBytes,
    contentUrl: store.savedCv.contentUrl,
  }
  cvPreviewDoc.value = store.savedCv
  cvSessionPreviewUrl.value = store.getSavedCvSessionUrl(store.savedCv.id)
  const nextErrors = { ...fieldErrors.value }
  delete nextErrors.cvDocument
  fieldErrors.value = nextErrors
}

function resetFormState(): void {
  fieldErrors.value = {}
  submitError.value = ''
  submittedRecord.value = null
  showInlineCvPreview.value = false
  saveUploadedToMyCv.value = true
  attachedFile.value = null
  clearLocalSessionUrl()
  if (authStore.user) {
    if (!fullName.value) fullName.value = authStore.user.fullName
    if (!email.value) email.value = authStore.user.email
  }
  if (store.savedCv) {
    attachFromSavedCv()
  } else {
    cvDocument.value = null
    cvPreviewDoc.value = null
  }
  coverLetter.value = ''
  portfolioUrl.value = ''
  confirmedChecklistItems.value = []
  if (fileInputRef.value) {
    fileInputRef.value.value = ''
  }
}

watch(
  () => opportunity.value?.id,
  (nextId) => {
    if (nextId) {
      resetFormState()
    }
  },
)

function toggleChecklistItem(item: string): void {
  if (confirmedChecklistItems.value.includes(item)) {
    confirmedChecklistItems.value = confirmedChecklistItems.value.filter((entry) => entry !== item)
    return
  }
  confirmedChecklistItems.value = [...confirmedChecklistItems.value, item]
}

async function attachFile(file: File | undefined): Promise<void> {
  if (!file) return
  const meta: ApplicationDocumentMeta = {
    originalName: file.name,
    mimeType: file.type || 'application/octet-stream',
    sizeBytes: file.size,
  }
  if (!isValidCvDocument(meta)) {
    cvDocument.value = null
    cvPreviewDoc.value = null
    clearLocalSessionUrl()
    fieldErrors.value = {
      ...fieldErrors.value,
      cvDocument: 'Unsupported or oversized file. Attach PDF, DOC, or DOCX up to 5 MB.',
    }
    return
  }

  clearLocalSessionUrl()
  attachedFile.value = file
  const sessionUrl = typeof URL !== 'undefined' ? URL.createObjectURL(file) : undefined
  let dataUrl: string | undefined
  if (file.size <= MAX_PERSISTED_CV_DATA_URL_BYTES) {
    try {
      dataUrl = await readFileAsDataUrl(file)
    } catch {
      // Fallback to session ObjectURL when FileReader fails
    }
  }

  cvDocument.value = meta
  cvPreviewDoc.value = buildSavedCvRecord(meta, { dataUrl, isSample: false })
  cvSessionPreviewUrl.value = sessionUrl
  if (saveUploadedToMyCv.value) {
    try {
      const saved = await store.uploadCvFile(file, true)
      cvDocument.value = {
        id: saved.id,
        originalName: saved.originalName,
        mimeType: saved.mimeType,
        sizeBytes: saved.sizeBytes,
        contentUrl: saved.contentUrl,
      }
      cvPreviewDoc.value = saved
    } catch (err) {
      fieldErrors.value = {
        ...fieldErrors.value,
        cvDocument: err instanceof ApiClientError ? err.message : 'Unable to upload CV.',
      }
    }
  }
  const nextErrors = { ...fieldErrors.value }
  delete nextErrors.cvDocument
  fieldErrors.value = nextErrors
}

function handleFileChange(event: Event): void {
  const target = event.target as HTMLInputElement
  void attachFile(target.files?.[0])
}

function handleDrop(event: DragEvent): void {
  isDraggingFile.value = false
  void attachFile(event.dataTransfer?.files?.[0])
}

function attachSampleCv(): void {
  clearLocalSessionUrl()
  const dataUrl = createSamplePdfDataUrl()
  const approxBytes = Math.round((dataUrl.length * 3) / 4)
  const meta: ApplicationDocumentMeta = {
    originalName: 'nextstep-sample-cv-template.pdf',
    mimeType: 'application/pdf',
    sizeBytes: approxBytes,
  }
  cvDocument.value = meta
  cvPreviewDoc.value = buildSavedCvRecord(meta, { dataUrl, isSample: true })
  const nextErrors = { ...fieldErrors.value }
  delete nextErrors.cvDocument
  fieldErrors.value = nextErrors
}

function removeCv(): void {
  cvDocument.value = null
  attachedFile.value = null
  cvPreviewDoc.value = null
  showInlineCvPreview.value = false
  clearLocalSessionUrl()
  if (fileInputRef.value) {
    fileInputRef.value.value = ''
  }
}

async function handleSubmit(): Promise<void> {
  if (!opportunity.value || isSubmitting.value) return
  submitError.value = ''

  const errors = validateApplicationForm({
    fullName: fullName.value,
    email: email.value,
    phone: phone.value,
    location: location.value,
    portfolioUrl: portfolioUrl.value,
    coverLetter: coverLetter.value,
    cvDocument: cvDocument.value ?? undefined,
  })

  fieldErrors.value = errors
  if (Object.keys(errors).length > 0) {
    return
  }

  isSubmitting.value = true
  try {
    const record = await store.submitApplication({
      opportunityId: opportunity.value.id,
      fullName: fullName.value,
      email: email.value,
      phone: phone.value,
      location: location.value,
      portfolioUrl: portfolioUrl.value,
      coverLetter: coverLetter.value,
      cvDocument: cvDocument.value!,
      cvFile: attachedFile.value ?? undefined,
      confirmedChecklistItems: confirmedChecklistItems.value,
    })
    submittedRecord.value = record
    bodyScrollRef.value?.scrollTo({ top: 0, behavior: 'smooth' })
  } catch (err) {
    submitError.value =
      err instanceof ApiClientError || err instanceof Error
        ? err.message
        : 'Unable to submit application.'
  } finally {
    isSubmitting.value = false
  }
}

function goToApplications(): void {
  store.closeApplyModal()
  router.push('/applications')
}

function handleKeydown(event: KeyboardEvent): void {
  if (event.key === 'Escape' && opportunity.value) {
    store.closeApplyModal()
  }
}

onMounted(() => {
  window.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeydown)
  clearLocalSessionUrl()
})
</script>

<template>
  <Teleport to="body">
    <div
      v-if="opportunity"
      class="modal__backdrop modal__backdrop--blur p-4 sm:p-6"
      data-entering="true"
      role="dialog"
      aria-modal="true"
      :aria-labelledby="`apply-modal-title-${opportunity.id}`"
      @click.self="store.closeApplyModal()"
    >
      <div
        class="modal__dialog flex max-h-[calc(100dvh-2rem)] w-full max-w-2xl flex-col overflow-hidden rounded-2xl border border-white/15 bg-[#11111d] p-0 shadow-[0_24px_80px_rgba(0,0,0,0.8)] [--mui-field-outer:#11111d] sm:max-h-[calc(100dvh-4rem)]"
      >
        <!-- Fixed Header -->
        <div
          class="flex shrink-0 items-start justify-between gap-4 border-b border-white/10 bg-[#11111d] px-6 py-4 sm:py-5"
        >
          <div>
            <div class="flex flex-wrap items-center gap-2">
              <BaseBadge :tone="isPreviewMode ? 'indigo' : 'emerald'">
                {{ isPreviewMode ? 'Apply · Local Preview' : 'Direct Application' }}
              </BaseBadge>
              <BaseBadge v-if="opportunity.companyVerified" tone="emerald">
                <ShieldCheck class="size-3" />
                {{ opportunity.isSample ? 'Verified sample' : 'Verified employer' }}
              </BaseBadge>
            </div>
            <h2
              :id="`apply-modal-title-${opportunity.id}`"
              class="modal__heading mt-2 text-xl font-bold tracking-tight text-white"
            >
              {{ opportunity.title }}
            </h2>
            <p class="mt-1 flex flex-wrap items-center gap-2 text-xs text-slate-400">
              <span class="font-semibold text-slate-200">{{ opportunity.companyName }}</span>
              <span>·</span>
              <span class="inline-flex items-center gap-1">
                <MapPin class="size-3 text-violet-400" />
                {{ opportunity.location }} ({{ opportunity.workMode }})
              </span>
              <span>·</span>
              <span class="font-semibold text-emerald-300 tabular-nums">{{
                opportunity.salaryRange
              }}</span>
            </p>
          </div>

          <button
            type="button"
            class="button button--outline button--icon-only button--sm shrink-0 border-white/15 bg-white/5 text-slate-300 hover:bg-white/10"
            aria-label="Close application form"
            @click="store.closeApplyModal()"
          >
            <X class="size-4" />
          </button>
        </div>

        <!-- Scrollable Body -->
        <div ref="bodyScrollRef" class="min-h-0 flex-1 space-y-5 overflow-y-auto px-6 pt-5 pb-6">
          <!-- Success Confirmation Pop-up View -->
          <div
            v-if="submittedRecord"
            role="status"
            aria-live="polite"
            class="rounded-2xl border border-emerald-500/35 bg-gradient-to-b from-emerald-500/15 via-emerald-500/8 to-[#0a0a13] p-6 text-center shadow-lg shadow-emerald-500/10 sm:p-7"
          >
            <div
              class="mx-auto grid size-14 place-items-center rounded-2xl border border-emerald-400/40 bg-emerald-500/20 text-emerald-300 shadow-md shadow-emerald-500/20"
            >
              <CheckCircle2 class="size-7" />
            </div>
            <h3 class="mt-4 text-xl font-extrabold tracking-tight text-white">
              {{ isPreviewMode ? 'CV & Preview Application Submitted!' : 'CV & Application Submitted Successfully!' }}
            </h3>
            <p class="mx-auto mt-1.5 max-w-md text-xs leading-5 text-slate-300">
              Your CV and application for <strong class="text-white">{{ opportunity.title }}</strong> at
              <strong class="text-white">{{ company?.name ?? opportunity.companyName }}</strong> have been saved and submitted.
            </p>

            <div
              class="mx-auto mt-5 max-w-md rounded-xl border border-white/10 bg-[#0a0a13]/90 p-4 text-left text-xs"
            >
              <div class="flex items-center justify-between gap-2">
                <span class="text-slate-400">Applicant</span>
                <span class="font-semibold text-white">{{ submittedRecord.fullName }}</span>
              </div>
              <div class="mt-2.5 flex items-center justify-between gap-2">
                <span class="text-slate-400">Submitted CV</span>
                <span class="truncate font-semibold text-violet-300">
                  {{ submittedRecord.cvDocument.originalName }} ({{
                    formatFileSize(submittedRecord.cvDocument.sizeBytes)
                  }})
                </span>
              </div>
              <div class="mt-2.5 flex items-center justify-between gap-2">
                <span class="text-slate-400">Current Stage</span>
                <BaseBadge tone="emerald">Submitted</BaseBadge>
              </div>
            </div>

            <div class="mt-6 flex flex-wrap items-center justify-center gap-3">
              <button
                v-ripple
                type="button"
                class="button button--primary button--sm shadow-md shadow-[#734bff]/35"
                @click="goToApplications"
              >
                <span>Track in My Applications</span>
                <ArrowRight class="size-3.5" />
              </button>
              <a
                v-if="opportunity.telegramUrl"
                :href="opportunity.telegramUrl"
                target="_blank"
                rel="noopener noreferrer"
                class="button button--outline button--sm border-sky-500/35 bg-sky-500/12 text-sky-200 hover:bg-sky-500/20"
              >
                <MessageCircle class="size-3.5 text-sky-400" />
                <span>Message on Telegram</span>
              </a>
              <a
                v-if="opportunity.mapUrl"
                :href="opportunity.mapUrl"
                target="_blank"
                rel="noopener noreferrer"
                class="button button--outline button--sm border-emerald-500/35 bg-emerald-500/12 text-emerald-200 hover:bg-emerald-500/20"
              >
                <MapPin class="size-3.5 text-emerald-400" />
                <span>Interview Map</span>
              </a>
              <button
                v-ripple
                type="button"
                class="button button--outline button--sm border-white/15 bg-white/5 text-slate-200 hover:bg-white/10"
                @click="store.closeApplyModal()"
              >
                Done
              </button>
            </div>
          </div>

          <!-- Already Applied View -->
          <div
            v-else-if="existingActiveApp"
            class="rounded-2xl border border-violet-500/30 bg-violet-500/10 p-6"
          >
            <div class="flex items-start gap-3">
              <div
                class="grid size-10 shrink-0 place-items-center rounded-xl border border-violet-400/30 bg-violet-500/20 text-violet-300"
              >
                <Briefcase class="size-5" />
              </div>
              <div>
                <h3 class="text-base font-bold text-white">
                  You already have an active application
                </h3>
                <p class="mt-1 text-xs leading-5 text-slate-300">
                  NextStep prevents duplicate active applications for the same opportunity. You can
                  view timeline updates or withdraw your submission on the Applications page.
                </p>
                <div class="mt-4 flex flex-wrap items-center gap-3 text-xs">
                  <span class="rounded-lg border border-white/10 bg-[#0a0a13] px-3 py-1.5 text-slate-200">
                    CV: <strong>{{ existingActiveApp.cvDocument.originalName }}</strong>
                  </span>
                  <BaseBadge tone="indigo">Status: {{ existingActiveApp.status }}</BaseBadge>
                </div>
                <div class="mt-5 flex flex-wrap gap-2.5">
                  <button
                    v-ripple
                    type="button"
                    class="button button--primary button--sm"
                    @click="goToApplications"
                  >
                    <span>Open My Applications</span>
                    <ArrowRight class="size-3.5" />
                  </button>
                  <button
                    type="button"
                    class="button button--outline button--sm border-white/15 bg-white/5 text-slate-200"
                    @click="store.closeApplyModal()"
                  >
                    Close
                  </button>
                </div>
              </div>
            </div>
          </div>

          <!-- Dedicated Modal CV Preview Pane (preserves form inputs) -->
          <div v-else-if="showInlineCvPreview && cvPreviewDoc" class="space-y-4">
            <div class="flex flex-wrap items-center justify-between gap-2">
              <button
                type="button"
                class="inline-flex items-center gap-1.5 text-xs font-semibold text-violet-300 transition hover:text-violet-200"
                @click="showInlineCvPreview = false"
              >
                <ArrowLeft class="size-3.5" />
                <span>Back to application form</span>
              </button>
              <span class="text-[11px] text-slate-400">Your form entries are preserved</span>
            </div>

            <CvDocumentPreview
              :document="cvPreviewDoc"
              :session-url="cvSessionPreviewUrl"
              compact
            />
          </div>

          <!-- Application Form -->
          <form
            v-else
            id="nextstep-apply-form"
            class="space-y-5"
            novalidate
            @submit.prevent="handleSubmit"
          >
            <div
              v-if="isPreviewMode"
              class="alert alert--warning border border-amber-500/25 bg-amber-500/10 py-2.5"
            >
              <span class="alert__indicator text-amber-300">
                <Info class="size-4" />
              </span>
              <p class="alert__description text-xs leading-5 text-amber-100">
                <strong>Local Preview Mode:</strong> Sign in with a Candidate account to submit directly
                to employers. Currently, submissions validate your CV and save locally in your browser workspace.
              </p>
            </div>
            <div
              v-if="submitError"
              role="alert"
              class="rounded-xl border border-rose-500/30 bg-rose-500/10 px-4 py-3 text-xs text-rose-200"
            >
              {{ submitError }}
            </div>

            <div class="grid gap-4 sm:grid-cols-2">
              <div>
                <label class="mui-field h-12 px-3.5">
                  <span class="mui-field-label">Full name *</span>
                  <input
                    v-model="fullName"
                    type="text"
                    required
                    autocomplete="name"
                    placeholder="e.g., Sokha Dara"
                    class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-500"
                    :aria-invalid="Boolean(fieldErrors.fullName)"
                  />
                </label>
                <p v-if="fieldErrors.fullName" class="mt-1 text-[11px] text-rose-400">
                  {{ fieldErrors.fullName }}
                </p>
              </div>

              <div>
                <label class="mui-field h-12 px-3.5">
                  <span class="mui-field-label">Email address *</span>
                  <input
                    v-model="email"
                    type="email"
                    required
                    autocomplete="email"
                    placeholder="e.g., you@example.com"
                    class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-500"
                    :aria-invalid="Boolean(fieldErrors.email)"
                  />
                </label>
                <p v-if="fieldErrors.email" class="mt-1 text-[11px] text-rose-400">
                  {{ fieldErrors.email }}
                </p>
              </div>

              <div>
                <label class="mui-field h-12 px-3.5">
                  <span class="mui-field-label">Phone number *</span>
                  <input
                    v-model="phone"
                    type="tel"
                    required
                    autocomplete="tel"
                    placeholder="+855 12 345 678"
                    class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-500"
                    :aria-invalid="Boolean(fieldErrors.phone)"
                  />
                </label>
                <p v-if="fieldErrors.phone" class="mt-1 text-[11px] text-rose-400">
                  {{ fieldErrors.phone }}
                </p>
              </div>

              <div>
                <label class="mui-field h-12 px-3.5">
                  <span class="mui-field-label">Current city / province *</span>
                  <select
                    v-model="location"
                    class="w-full bg-transparent text-sm font-medium text-white outline-none [&>option]:bg-[#121220] [&>option]:text-slate-100"
                    :aria-invalid="Boolean(fieldErrors.location)"
                  >
                    <option v-for="loc in locationOptions" :key="loc" :value="loc">
                      {{ loc }}
                    </option>
                  </select>
                </label>
                <p v-if="fieldErrors.location" class="mt-1 text-[11px] text-rose-400">
                  {{ fieldErrors.location }}
                </p>
              </div>
            </div>

            <!-- CV Upload & Preview -->
            <div>
              <div class="flex flex-wrap items-center justify-between gap-2">
                <span class="text-xs font-semibold text-slate-200">
                  CV / Resume (PDF, DOC, or DOCX · max 5 MB) *
                </span>
                <div v-if="!cvDocument" class="flex flex-wrap items-center gap-3">
                  <button
                    v-if="store.savedCv"
                    type="button"
                    class="text-[11px] font-semibold text-emerald-400 transition hover:text-emerald-300"
                    @click="attachFromSavedCv"
                  >
                    Use My CV ({{ store.savedCv.originalName }})
                  </button>
                  <button
                    type="button"
                    class="text-[11px] font-semibold text-violet-400 transition hover:text-violet-300"
                    @click="attachSampleCv"
                  >
                    Use sample CV (preview)
                  </button>
                </div>
              </div>

              <div
                v-if="!cvDocument"
                class="mt-2 rounded-xl border border-dashed p-4 text-center transition"
                :class="
                  isDraggingFile
                    ? 'border-violet-400 bg-violet-500/15'
                    : 'border-white/15 bg-[#0a0a13] hover:border-violet-400/50'
                "
                @dragover.prevent="isDraggingFile = true"
                @dragleave.prevent="isDraggingFile = false"
                @drop.prevent="handleDrop"
              >
                <input
                  ref="fileInputRef"
                  type="file"
                  accept=".pdf,.doc,.docx,application/pdf,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                  class="sr-only"
                  id="apply-cv-file-input"
                  @change="handleFileChange"
                />
                <label
                  for="apply-cv-file-input"
                  class="flex cursor-pointer flex-col items-center gap-2 py-2"
                >
                  <span
                    class="grid size-10 place-items-center rounded-xl border border-violet-500/30 bg-violet-500/15 text-violet-300"
                  >
                    <Upload class="size-4" />
                  </span>
                  <span class="text-xs font-semibold text-white">
                    Click to choose CV file or drag &amp; drop here
                  </span>
                  <span class="text-[11px] text-slate-400">
                    Or manage your reusable PDF/DOCX CV anytime in My CV
                  </span>
                </label>

                <label class="mt-2 inline-flex cursor-pointer items-center gap-2 text-[11px] text-slate-300">
                  <input
                    v-model="saveUploadedToMyCv"
                    type="checkbox"
                    class="size-3.5 accent-[#734bff]"
                  />
                  <span>Also save uploaded file to My CV for future roles</span>
                </label>
              </div>

              <div v-else class="mt-2">
                <div
                  class="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-emerald-500/30 bg-emerald-500/10 px-4 py-3"
                >
                  <div class="flex min-w-0 items-center gap-3">
                    <span
                      class="grid size-9 shrink-0 place-items-center rounded-lg border border-emerald-400/30 bg-emerald-500/20 text-emerald-300"
                    >
                      <FileText class="size-4" />
                    </span>
                    <div class="min-w-0">
                      <p class="truncate text-xs font-semibold text-white">
                        {{ cvDocument.originalName }}
                      </p>
                      <p class="text-[11px] text-emerald-300">
                        {{ formatFileSize(cvDocument.sizeBytes) }} · Ready to attach
                      </p>
                    </div>
                  </div>
                  <div class="flex shrink-0 items-center gap-2">
                    <button
                      v-if="cvPreviewDoc"
                      type="button"
                      class="button button--outline button--sm border-white/15 bg-white/5 text-xs text-slate-200 hover:bg-white/10"
                      @click="showInlineCvPreview = true"
                    >
                      <Eye class="size-3.5 text-violet-300" />
                      <span>Preview CV</span>
                    </button>
                    <button
                      type="button"
                      class="button button--outline button--icon-only button--sm border-white/15 bg-white/5 text-slate-300 hover:text-rose-300"
                      aria-label="Remove attached CV"
                      @click="removeCv"
                    >
                      <Trash2 class="size-3.5" />
                    </button>
                  </div>
                </div>
              </div>

              <p v-if="fieldErrors.cvDocument" class="mt-1.5 text-[11px] text-rose-400">
                {{ fieldErrors.cvDocument }}
              </p>
            </div>

            <!-- Portfolio / GitHub Link -->
            <div>
              <label class="mui-field h-12 gap-2 px-3.5">
                <span class="mui-field-label">GitHub / Portfolio / LinkedIn (optional)</span>
                <Link2 class="size-4 shrink-0 text-slate-400" />
                <input
                  v-model="portfolioUrl"
                  type="url"
                  placeholder="https://github.com/username or Figma link"
                  class="w-full bg-transparent text-sm text-white outline-none placeholder:text-slate-500"
                  :aria-invalid="Boolean(fieldErrors.portfolioUrl)"
                />
              </label>
              <p v-if="fieldErrors.portfolioUrl" class="mt-1 text-[11px] text-rose-400">
                {{ fieldErrors.portfolioUrl }}
              </p>
            </div>

            <!-- Readiness Checklist Verification -->
            <div
              v-if="opportunity.readinessChecklist.length > 0"
              class="rounded-xl border border-white/10 bg-[#0a0a13] p-4"
            >
              <div class="flex items-center justify-between gap-2">
                <p class="inline-flex items-center gap-1.5 text-xs font-semibold text-white">
                  <Sparkles class="size-3.5 text-violet-400" />
                  Confirm your readiness criteria (optional)
                </p>
                <span class="text-[11px] font-semibold text-violet-300 tabular-nums">
                  {{ confirmedChecklistItems.length }} / {{ opportunity.readinessChecklist.length }}
                  checked
                </span>
              </div>
              <ul class="mt-3 space-y-2">
                <li v-for="item in opportunity.readinessChecklist" :key="item">
                  <button
                    type="button"
                    class="flex w-full items-start gap-2.5 rounded-lg border px-3 py-2 text-left text-xs transition"
                    :class="
                      confirmedChecklistItems.includes(item)
                        ? 'border-emerald-500/35 bg-emerald-500/10 text-emerald-100'
                        : 'border-white/10 bg-[#121220] text-slate-300 hover:border-violet-400/40'
                    "
                    :aria-pressed="confirmedChecklistItems.includes(item)"
                    @click="toggleChecklistItem(item)"
                  >
                    <span
                      class="mt-0.5 grid size-4 shrink-0 place-items-center rounded border transition"
                      :class="
                        confirmedChecklistItems.includes(item)
                          ? 'border-emerald-500 bg-emerald-500 text-white'
                          : 'border-white/20 bg-white/5'
                      "
                    >
                      <Check v-if="confirmedChecklistItems.includes(item)" class="size-3" />
                    </span>
                    <span>{{ item }}</span>
                  </button>
                </li>
              </ul>
            </div>

            <!-- Cover Note -->
            <div>
              <div class="mui-field min-h-24 flex-col items-stretch px-3.5 py-3">
                <span class="mui-field-label">Short cover note (optional)</span>
                <textarea
                  v-model="coverLetter"
                  rows="3"
                  :maxlength="MAX_COVER_LETTER_LENGTH"
                  placeholder="Share why you are interested in this role or highlight a university capstone / project..."
                  class="w-full resize-y bg-transparent text-sm leading-5 text-white outline-none placeholder:text-slate-500"
                ></textarea>
              </div>
              <div class="mt-1 flex items-center justify-between text-[11px]">
                <span class="text-rose-400">{{ fieldErrors.coverLetter || '' }}</span>
                <span class="text-slate-400 tabular-nums">
                  {{ coverLetter.length }} / {{ MAX_COVER_LETTER_LENGTH }}
                </span>
              </div>
            </div>
          </form>
        </div>

        <!-- Fixed Footer -->
        <div
          v-if="!submittedRecord && !existingActiveApp && !showInlineCvPreview"
          class="flex shrink-0 flex-wrap items-center justify-between gap-3 border-t border-white/10 bg-[#11111d] px-6 py-4"
        >
          <button
            type="button"
            class="button button--outline button--sm border-white/15 bg-white/5 text-slate-200 hover:bg-white/10"
            @click="store.closeApplyModal()"
          >
            Cancel
          </button>

          <button
            v-ripple
            type="submit"
            form="nextstep-apply-form"
            :disabled="isSubmitting"
            class="button button--primary button--sm shadow-[0_6px_20px_rgba(115,75,255,0.4)] disabled:opacity-60"
          >
            <Send class="size-3.5" />
            <span>
              {{
                isSubmitting
                  ? 'Submitting...'
                  : isPreviewMode
                    ? 'Submit Preview Application'
                    : 'Submit Application'
              }}
            </span>
          </button>
        </div>

        <div
          v-else-if="showInlineCvPreview"
          class="flex shrink-0 items-center justify-end border-t border-white/10 bg-[#11111d] px-6 py-4"
        >
          <button
            type="button"
            class="button button--primary button--sm"
            @click="showInlineCvPreview = false"
          >
            <ArrowLeft class="size-3.5" />
            <span>Back to application form</span>
          </button>
        </div>
      </div>
    </div>
  </Teleport>
</template>
